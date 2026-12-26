package com.haskellfam.registry;

import com.haskellfam.item.EchoCompass;
import com.haskellfam.item.EchoTunerItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;

public final class EchoItems {
    public static final int HEARING_RADIUS = 32;
    private static Item echoGlasses;

    private EchoItems() {
    }

    public static void register() {
        EchoCompass.register();
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("haskellfam", "echo_tuner"));
        Item tuner = Registry.register(BuiltInRegistries.ITEM, key,
                new EchoTunerItem(new Item.Properties().setId(key).durability(128).enchantable(12)));
        PayloadTypeRegistry.clientboundPlay().register(EchoTunerItem.Pulse.TYPE, EchoTunerItem.Pulse.CODEC);
        UseBlockCallback.EVENT.register(EchoTunerItem::tune);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> output.accept(tuner));

        Item echoLens = registerItem("echo_lens", new Item.Properties());
        echoGlasses = registerItem("echo_glasses", new Item.Properties().stacksTo(1)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                        .build()));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> output.accept(echoLens));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("combat"))).register(output -> output.accept(echoGlasses));
    }

    public static boolean isWearingEchoGlasses(Player player) {
        return echoGlasses != null && player.getItemBySlot(EquipmentSlot.HEAD).is(echoGlasses);
    }

    private static Item registerItem(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("haskellfam", name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }
}
