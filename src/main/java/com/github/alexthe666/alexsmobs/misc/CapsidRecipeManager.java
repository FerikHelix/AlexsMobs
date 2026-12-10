package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CapsidRecipeManager extends SimplePreparableReloadListener<Map<Identifier, CapsidRecipe>> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(CapsidRecipe.class, new CapsidRecipe.Deserializer()).create();

    private final List<CapsidRecipe> capsidRecipes = new ArrayList<>();

    public CapsidRecipeManager() {
    }

    @Override
    protected Map<Identifier, CapsidRecipe> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<Identifier, CapsidRecipe> result = new HashMap<>();
        FileToIdConverter lister = FileToIdConverter.json("capsid_recipes");
        AlexsMobs.LOGGER.info("Loading in capsid_recipes jsons...");
        for (Map.Entry<Identifier, net.minecraft.server.packs.resources.Resource> entry : lister.listMatchingResources(resourceManager).entrySet()) {
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement jsonElement = StrictJsonParser.parse(reader);
                CapsidRecipe capsidRecipe = GSON.fromJson(jsonElement, CapsidRecipe.class);
                if (capsidRecipe != null) {
                    result.put(lister.fileToId(entry.getKey()), capsidRecipe);
                }
            } catch (Exception exception) {
                AlexsMobs.LOGGER.error("Couldn't parse capsid recipe {}", entry.getKey(), exception);
            }
        }
        return result;
    }

    @Override
    protected void apply(Map<Identifier, CapsidRecipe> preparations, ResourceManager resourceManager, ProfilerFiller profiler) {
        this.capsidRecipes.clear();
        this.capsidRecipes.addAll(preparations.values());
    }

    public CapsidRecipe getRecipeFor(ItemStack stack) {
        for (CapsidRecipe recipe : capsidRecipes) {
            if (recipe.matches(stack)) {
                return recipe;
            }
        }
        return null;
    }

    public List<CapsidRecipe> getCapsidRecipes() {
        return capsidRecipes;
    }

    @Override
    public String getName() {
        return "CapsidRecipeManager";
    }
}
