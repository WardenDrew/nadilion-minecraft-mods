package com.haskellfam.registry;

import com.haskellfam.item.PoulticeItem;
import com.haskellfam.item.RubbingAlcoholItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public final class HerbalItems {
    private HerbalItems() {
    }

    public static void register() {
        ResourceKey<Item> powderKey = key("herbal_powder");
        Item powder = Registry.register(BuiltInRegistries.ITEM, powderKey,
                new Item(new Item.Properties().setId(powderKey)));

        Consumable wrap = Consumable.builder()
                .consumeSeconds(2.0F)
                .animation(ItemUseAnimation.BRUSH)
                .sound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WOOL_PLACE))
                .hasConsumeParticles(false)
                .build();
        Item poultice = registerPoultice("poultice", 4.0F, wrap);
        Item honeyPoultice = registerPoultice("honey_poultice", 12.0F, wrap);
        Item disinfectingPoultice = registerPoultice("disinfecting_poultice", 20.0F, wrap);

        ResourceKey<Item> alcoholKey = key("rubbing_alcohol");
        Consumable drink = Consumables.defaultDrink()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 60)))
                .build();
        Item alcohol = Registry.register(BuiltInRegistries.ITEM, alcoholKey,
                new RubbingAlcoholItem(new Item.Properties().setId(alcoholKey).stacksTo(16)
                        .craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
                        .component(DataComponents.CONSUMABLE, drink)));

        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("ingredients"))).register(output -> output.accept(powder));
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(output -> {
                    output.accept(poultice);
                    output.accept(honeyPoultice);
                    output.accept(disinfectingPoultice);
                });
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("food_and_drinks"))).register(output -> output.accept(alcohol));
    }

    private static Item registerPoultice(String name, float healing, Consumable wrap) {
        ResourceKey<Item> key = key(name);
        return Registry.register(BuiltInRegistries.ITEM, key,
                new PoulticeItem(new Item.Properties().setId(key).component(DataComponents.CONSUMABLE, wrap), healing));
    }

    private static ResourceKey<Item> key(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("haskellfam", name));
    }
}
