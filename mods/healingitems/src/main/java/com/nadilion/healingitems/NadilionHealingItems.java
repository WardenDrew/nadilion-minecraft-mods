package com.nadilion.healingitems;

import com.nadilion.lib.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public final class NadilionHealingItems implements ModInitializer {
    private static final ModRegistry REGISTRY = ModRegistry.fromHaskellFam("ndln_healingitems");

    @Override
    public void onInitialize() {
        Item mortar = REGISTRY.item("mortar_and_pestle", MortarAndPestleItem::new,
                new Item.Properties().durability(256));
        Item powder = REGISTRY.item("herbal_powder");

        Consumable wrap = Consumable.builder()
                .consumeSeconds(2.0F)
                .animation(ItemUseAnimation.BRUSH)
                .sound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WOOL_PLACE))
                .hasConsumeParticles(false)
                .build();
        Item poultice = registerPoultice("poultice", 4.0F, wrap);
        Item honeyPoultice = registerPoultice("honey_poultice", 12.0F, wrap);
        Item disinfectingPoultice = registerPoultice("disinfecting_poultice", 20.0F, wrap);

        Consumable drink = Consumables.defaultDrink()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 60)))
                .build();
        Item alcohol = REGISTRY.item("rubbing_alcohol", RubbingAlcoholItem::new, new Item.Properties().stacksTo(16)
                .craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
                .component(DataComponents.CONSUMABLE, drink));

        REGISTRY.creativeTab("ingredients", powder);
        REGISTRY.creativeTab("tools_and_utilities", mortar, poultice, honeyPoultice, disinfectingPoultice);
        REGISTRY.creativeTab("food_and_drinks", alcohol);
    }

    private static Item registerPoultice(String name, float healing, Consumable wrap) {
        return REGISTRY.item(name, props -> new PoulticeItem(props, healing),
                new Item.Properties().component(DataComponents.CONSUMABLE, wrap));
    }
}
