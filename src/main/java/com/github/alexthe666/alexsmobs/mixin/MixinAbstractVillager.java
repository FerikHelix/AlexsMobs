package com.github.alexthe666.alexsmobs.mixin;

import com.github.alexthe666.alexsmobs.config.AMConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.VillagerTrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies the 1.20 trade config gates at offer-generation time: the
 * wanderingTraderOffers master gate and the cockroach/blobfish/crocodile
 * spawn-weight gates drop the matching alexsmobs: wandering-trader offers
 * from the sampled trade pool. The Fisherman ambergris trade is ungated.
 */
@Mixin(AbstractVillager.class)
public class MixinAbstractVillager {

    @ModifyVariable(method = "addOffersFromItemListings", at = @At("HEAD"), argsOnly = true, index = 2)
    private static HolderSet<VillagerTrade> alexsmobs$filterTradesWithDuplicates(HolderSet<VillagerTrade> potentialOffers) {
        return alexsmobs$filterGatedTrades(potentialOffers);
    }

    @ModifyVariable(method = "addOffersFromItemListingsWithoutDuplicates", at = @At("HEAD"), argsOnly = true, index = 2)
    private static HolderSet<VillagerTrade> alexsmobs$filterTradesWithoutDuplicates(HolderSet<VillagerTrade> potentialOffers) {
        return alexsmobs$filterGatedTrades(potentialOffers);
    }

    private static HolderSet<VillagerTrade> alexsmobs$filterGatedTrades(HolderSet<VillagerTrade> potentialOffers) {
        List<Holder<VillagerTrade>> kept = new ArrayList<>();
        boolean changed = false;
        for (Holder<VillagerTrade> holder : potentialOffers) {
            if (alexsmobs$isGated(holder)) {
                changed = true;
            } else {
                kept.add(holder);
            }
        }
        return changed ? HolderSet.direct(kept) : potentialOffers;
    }

    private static boolean alexsmobs$isGated(Holder<VillagerTrade> holder) {
        return holder.unwrapKey().map(key -> {
            Identifier id = key.identifier();
            if (!id.getNamespace().equals("alexsmobs")) {
                return false;
            }
            String path = id.getPath();
            if (!path.startsWith("wandering_trader/")) {
                return false;
            }
            if (!AMConfig.wanderingTraderOffers) {
                return true;
            }
            if (path.endsWith("cockroach_ootheca")) {
                return AMConfig.cockroachSpawnWeight <= 0;
            }
            if (path.endsWith("blobfish_bucket")) {
                return AMConfig.blobfishSpawnWeight <= 0;
            }
            if (path.endsWith("crocodile_egg")) {
                return AMConfig.crocodileSpawnWeight <= 0;
            }
            return false;
        }).orElse(false);
    }
}
