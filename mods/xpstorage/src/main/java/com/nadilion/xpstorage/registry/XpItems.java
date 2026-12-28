package com.nadilion.xpstorage.registry;

import static com.nadilion.xpstorage.NadilionXpStorage.REGISTRY;

import com.nadilion.xpstorage.item.XpGemItem;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;

public final class XpItems {
    private XpItems() {
    }

    public static void register() {
        Item gem = REGISTRY.item("xp_gem", XpGemItem::new, new Item.Properties().stacksTo(1));
        REGISTRY.creativeTab("tools_and_utilities", gem);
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
