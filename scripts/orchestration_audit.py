#!/usr/bin/env python3
"""Orchestration audit: execution waves for an OpenSpec change's tasks.

Parses the `depends:`/`files:`/`kind:` suffix annotations on `tasks.md`
checkbox lines (design D2/D3 of change `hybrid-multi-agent-orchestration`),
validates them, and prints the execution waves the orchestrator may use:
a task starts only after its dependencies are verified complete, tasks
sharing a file never share a parallel wave, and anything unannotated is
sequential-only. A fully unannotated (legacy) change degenerates to the
plain sequential file order this repo used before orchestration existed.

Annotation suffix (trailing parenthesised group on the checkbox line):

    - [ ] 2.1 Do a thing; verify X passes (depends: 1.1; files: src/.../Foo.java, assets/.../bar.json; kind: impl)

- `depends:` comma-separated display numbers; omitted inside an annotation
  means no dependencies.
- `files:` comma-separated repo-relative paths/globs the task may touch;
  `files: none` marks a read-only task. Omitted means ownership unknown.
- `kind:` one of `impl` (default), `research`, `review`, `test`.

Exit codes: 0 = plan printed; 1 = validation/conflict errors (named on
stderr); 2 = usage / tasks.md not found.

Usage:
    python scripts/orchestration_audit.py <change-name | tasks.md path | change dir>
"""

from __future__ import annotations

import argparse
import fnmatch
import re
import sys
from pathlib import Path

TASK_RE = re.compile(r"^\s*-\s*\[([ xX])\]\s+(\d+\.\d+)\s+(.*\S)\s*$")
ANNOTATION_RE = re.compile(r"\(([^()]*)\)\s*$")
TASK_ID_RE = re.compile(r"^\d+\.\d+$")
KINDS = {"impl", "research", "review", "test"}


class AuditError(Exception):
    """Usage / IO problem locating or reading the tasks file (exit 2)."""


class Task:
    def __init__(self, tid, done, lineno, text):
        self.id = tid
        self.done = done
        self.lineno = lineno
        self.text = text
        self.annotated = False  # a trailing annotation group was present
        self.depends = None  # None: no annotation/segment; []: none declared
        self.files = None  # None: omitted/unknown; []: files: none (read-only)
        self.kind = "impl"

    @property
    def sequential_only(self):
        # No annotation group, or ownership not declared, => sequential-only.
        return not self.annotated or self.files is None

    def __repr__(self):
        return f"Task({self.id}, kind={self.kind}, done={self.done})"


def parse_tasks(text):
    """Parse checkbox tasks; returns (tasks, errors)."""
    tasks = []
    errors = []
    seen = {}
    for lineno, line in enumerate(text.splitlines(), 1):
        m = TASK_RE.match(line)
        if not m:
            continue
        done = m.group(1).lower() == "x"
        tid = m.group(2)
        body = m.group(3)
        task = Task(tid, done, lineno, body)
        if tid in seen:
            errors.append(f"duplicate task id {tid} (lines {seen[tid]} and {lineno})")
        seen[tid] = lineno
        ann = ANNOTATION_RE.search(body)
        if ann and any(k in ann.group(1) for k in ("depends:", "files:", "kind:")):
            task.annotated = True
            for segment in ann.group(1).split(";"):
                key, sep, value = segment.partition(":")
                if not sep:
                    continue
                key = key.strip().lower()
                value = value.strip()
                if key == "depends":
                    if value.lower() in ("", "none"):
                        task.depends = []
                    else:
                        deps = [d.strip() for d in value.split(",") if d.strip()]
                        bad = [d for d in deps if not TASK_ID_RE.match(d)]
                        if bad:
                            errors.append(
                                f"task {tid}: malformed depends id(s) {', '.join(bad)}"
                            )
                        task.depends = deps
                elif key == "files":
                    if value.lower() == "none":
                        task.files = []
                    else:
                        task.files = [f.strip() for f in value.split(",") if f.strip()]
                elif key == "kind":
                    if value.lower() in KINDS:
                        task.kind = value.lower()
                    else:
                        errors.append(
                            f"task {tid}: unknown kind {value!r} "
                            f"(expected one of {', '.join(sorted(KINDS))})"
                        )
        tasks.append(task)
    return tasks, errors


def find_cycle(tasks):
    """Return one dependency cycle as a path list, or None.

    Edges are declared `depends:` only (file-order edges added later for
    unannotated tasks always point backwards and cannot cycle).
    """
    by_id = {t.id: t for t in tasks}
    WHITE, GREY, BLACK = 0, 1, 2
    colour = {t.id: WHITE for t in tasks}
    stack = []

    def visit(tid):
        colour[tid] = GREY
        stack.append(tid)
        for dep in by_id[tid].depends or []:
            if dep not in by_id:
                continue
            if colour[dep] == GREY:
                return stack[stack.index(dep):] + [dep]
            if colour[dep] == WHITE:
                found = visit(dep)
                if found:
                    return found
        stack.pop()
        colour[tid] = BLACK
        return None

    for task in tasks:
        if colour[task.id] == WHITE:
            found = visit(task.id)
            if found:
                return found
    return None


def validate(tasks):
    """All annotation validation errors (unknown deps, cycles)."""
    errors = []
    ids = {t.id for t in tasks}
    for task in tasks:
        for dep in task.depends or []:
            if dep not in ids:
                errors.append(f"task {task.id} depends on unknown task {dep}")
    cycle = find_cycle(tasks)
    if cycle:
        errors.append("dependency cycle: " + " -> ".join(cycle))
    return errors


def effective_depends(task, prev_remaining_id):
    """Declared deps if annotated, else the previous remaining task."""
    if task.annotated:
        return list(task.depends or [])
    return [prev_remaining_id] if prev_remaining_id else []


def normalize_path(p):
    p = p.strip().replace("\\", "/")
    while p.startswith("./"):
        p = p[2:]
    return p.casefold()


def is_glob(p):
    return any(c in p for c in "*?[")


def files_conflict(a_files, b_files):
    """First overlapping declared file between two tasks, or None.

    Equal normalised paths conflict; a glob conflicts with a literal path
    it `fnmatch`es, and two equal globs conflict. Non-equal glob-vs-glob
    overlap is not detected here (residual risk accepted in design D3;
    the orchestrator's patch-time diff check is the backstop).
    """
    for a in a_files:
        na = normalize_path(a)
        for b in b_files:
            nb = normalize_path(b)
            if na == nb:
                return a
            if is_glob(na) and not is_glob(nb) and fnmatch.fnmatchcase(nb, na):
                return b
            if is_glob(nb) and not is_glob(na) and fnmatch.fnmatchcase(na, nb):
                return a
    return None


def plan_waves(tasks):
    """Execution waves over remaining (not-done) tasks, plus conflicts.

    Effective dependencies are the declared `depends:` for annotated
    tasks and the previous remaining task for unannotated ones (the
    legacy file-order chain). Waves layer by longest dependency path
    (done dependencies are already satisfied); sequential-only tasks
    always occupy a wave of one; remaining tasks in a layer form one
    parallel wave, checked pairwise for shared-file conflicts.
    """
    remaining = [t for t in tasks if not t.done]
    remaining_ids = {t.id for t in remaining}
    eff = {}
    prev = None
    for task in remaining:
        eff[task.id] = effective_depends(task, prev)
        prev = task.id

    memo = {}

    def layer(tid):
        if tid not in memo:
            deps = [d for d in eff[tid] if d in remaining_ids]
            memo[tid] = 0 if not deps else 1 + max(layer(d) for d in deps)
        return memo[tid]

    layers = {}
    for task in remaining:
        layers.setdefault(layer(task.id), []).append(task)

    waves = []
    errors = []
    for lvl in sorted(layers):
        members = layers[lvl]
        for task in members:
            if task.sequential_only:
                waves.append([task])
        parallel = [t for t in members if not t.sequential_only]
        if parallel:
            for i, a in enumerate(parallel):
                for b in parallel[i + 1:]:
                    overlap = files_conflict(a.files or [], b.files or [])
                    if overlap:
                        errors.append(
                            f"tasks {a.id} and {b.id} share file {overlap} in the same wave"
                        )
            waves.append(parallel)
    return waves, errors


def resolve_tasks_path(arg):
    p = Path(arg)
    if p.is_file():
        return p
    if p.is_dir() and (p / "tasks.md").is_file():
        return p / "tasks.md"
    for base in (Path("openspec/changes"), Path("openspec/changes/archive")):
        cand = base / arg / "tasks.md"
        if cand.is_file():
            return cand
    raise AuditError(
        f"cannot find tasks.md for {arg!r}: not a file, not a change "
        f"directory, and no openspec/changes/{arg}/tasks.md"
    )


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("target", help="change name, change dir, or tasks.md path")
    args = parser.parse_args(argv)

    try:
        path = resolve_tasks_path(args.target)
        text = path.read_text(encoding="utf-8")
    except (AuditError, OSError) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2

    tasks, errors = parse_tasks(text)
    errors += validate(tasks)
    if errors:
        for err in errors:
            print(f"ERROR: {err}", file=sys.stderr)
        return 1
    if not tasks:
        print(f"ERROR: no checkbox tasks found in {path}", file=sys.stderr)
        return 2

    waves, conflict_errors = plan_waves(tasks)
    if conflict_errors:
        for err in conflict_errors:
            print(f"ERROR: {err}", file=sys.stderr)
        return 1

    remaining = [t for t in tasks if not t.done]
    print(f"Tasks file: {path}")
    print(f"Tasks: {len(tasks)} total, {len(tasks) - len(remaining)} done, {len(remaining)} remaining")
    seq_only = [t.id for t in remaining if t.sequential_only]
    if seq_only:
        print(f"Sequential-only: {', '.join(seq_only)}")
    for i, wave in enumerate(waves, 1):
        label = ", ".join(f"{t.id} ({t.kind})" for t in wave)
        print(f"Wave {i}: {label}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
