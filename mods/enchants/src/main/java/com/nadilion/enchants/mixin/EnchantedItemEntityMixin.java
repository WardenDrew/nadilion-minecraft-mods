package com.nadilion.enchants.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
abstract class EnchantedItemEntityMixin extends Entity {
    protected EnchantedItemEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract ItemStack getItem();

    @Override
    public void lavaIgnite() {
        if (!EnchantmentHelper.hasAnyEnchantments(getItem())) {
            super.lavaIgnite();
        }
    }

    @WrapOperation(method = {"hurtClient", "hurtServer"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;canBeHurtBy(Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    private boolean ndln_enchants$canDamageDrop(ItemStack stack, DamageSource source, Operation<Boolean> canBeHurtBy) {
        if ((source.is(DamageTypes.LAVA) || source.is(DamageTypeTags.IS_EXPLOSION))
                && EnchantmentHelper.hasAnyEnchantments(stack)) {
            return false;
        }
        return canBeHurtBy.call(stack, source);
    }
}
