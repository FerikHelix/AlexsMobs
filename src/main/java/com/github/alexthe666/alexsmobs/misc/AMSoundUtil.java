package com.github.alexthe666.alexsmobs.misc;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.Optional;

/**
 * 26.4 turned the block sound constants into {@code BlockSoundCollection}s whose entries are
 * {@code Optional<Holder<SoundEvent>>}. Alex's Mobs still plays individual break/place/hit sounds.
 */
public final class AMSoundUtil {

    private AMSoundUtil() {
    }

    public static SoundEvent sound(Optional<Holder<SoundEvent>> sound) {
        return sound.map(Holder::value).orElseGet(() -> SoundEvents.ITEM_PICKUP.value());
    }
}
