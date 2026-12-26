package com.haskellfam.recipe;

import com.haskellfam.registry.MagicInks;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public final class EnchantedBookCopyRecipe extends CustomRecipe {
    private static final EnchantedBookCopyRecipe INSTANCE = new EnchantedBookCopyRecipe();
    public static final RecipeSerializer<EnchantedBookCopyRecipe> SERIALIZER =
            new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.ingredientCount() == 3
                && findSourceSlot(input) >= 0
                && input.items().stream().anyMatch(stack -> stack.is(MagicInks.INK))
                && input.items().stream().anyMatch(stack -> stack.is(Items.BOOK));
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        int sourceSlot = findSourceSlot(input);
        return sourceSlot < 0 ? ItemStack.EMPTY : input.getItem(sourceSlot).copyWithCount(1);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainder = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int sourceSlot = findSourceSlot(input);
        if (sourceSlot >= 0) {
            remainder.set(sourceSlot, input.getItem(sourceSlot).copyWithCount(1));
        }
        return remainder;
    }

    @Override
    public boolean isSpecial() {
        return false;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(List.of(Ingredient.of(MagicInks.INK), Ingredient.of(Items.ENCHANTED_BOOK),
                Ingredient.of(Items.BOOK)));
    }

    @Override
    public List<RecipeDisplay> display() {
        SlotDisplay enchantedBook = new SlotDisplay.ItemSlotDisplay(Items.ENCHANTED_BOOK);
        return List.of(new ShapelessCraftingRecipeDisplay(
                List.of(new SlotDisplay.ItemSlotDisplay(MagicInks.INK),
                        new SlotDisplay.WithRemainder(enchantedBook, enchantedBook),
                        new SlotDisplay.ItemSlotDisplay(Items.BOOK)),
                enchantedBook, new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }

    @Override
    public RecipeSerializer<EnchantedBookCopyRecipe> getSerializer() {
        return SERIALIZER;
    }

    private static int findSourceSlot(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            if (input.getItem(slot).is(Items.ENCHANTED_BOOK)) {
                return slot;
            }
        }
        return -1;
    }
}
