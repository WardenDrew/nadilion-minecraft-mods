package com.nadilion.echoitems;

import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;

public final class NadilionEchoItems implements ModInitializer {
    public static final int HEARING_RADIUS = 32;
    private static Item echoGlasses;

    @Override
    public void onInitialize() {
        var registry = ModRegistry.fromHaskellFam("ndln_echoitems");
        Item echoLens = registry.item("echo_lens");
        echoGlasses = registry.item("echo_glasses", Item::new, new Item.Properties().stacksTo(1)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                        .build()));
        registry.creativeTab("ingredients", echoLens);
        registry.creativeTab("combat", echoGlasses);

        Item tuner = registry.item("echo_tuner", EchoTunerItem::new, new Item.Properties().durability(128).enchantable(12));
        PayloadTypeRegistry.clientboundPlay().register(EchoTunerItem.Pulse.TYPE, EchoTunerItem.Pulse.CODEC);
        UseBlockCallback.EVENT.register(EchoTunerItem::tune);
        registry.creativeTab("tools_and_utilities", tuner);
        EchoCompass.register();
    }

    public static boolean isWearingEchoGlasses(Player player) {
        return echoGlasses != null && player.getItemBySlot(EquipmentSlot.HEAD).is(echoGlasses);
    }
}
