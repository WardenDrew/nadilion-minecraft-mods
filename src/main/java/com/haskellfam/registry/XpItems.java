package com.haskellfam.registry;

import com.haskellfam.item.XpGemItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;

public final class XpItems {
    private XpItems() {
    }

    public static void register() {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath("haskellfam", "xp_gem"));
        Item gem = Registry.register(BuiltInRegistries.ITEM, key, new XpGemItem(new Item.Properties().stacksTo(1).setId(key)));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(gem));
        AttackEntityCallback.EVENT.register((player, level, hand, target, hit) -> {
            var stack = player.getItemInHand(hand);
            if (!stack.is(gem) || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            if (XpGemItem.gift(player, target, stack)) {
                level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.65F, 1.3F);
            }
            return InteractionResult.FAIL;
        });
    }
}
