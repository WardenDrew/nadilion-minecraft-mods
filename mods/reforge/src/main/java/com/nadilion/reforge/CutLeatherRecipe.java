package com.nadilion.reforge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

record CutLeatherRecipe(Ingredient equipment, Ingredient knife, int count) implements CraftingRecipe {
    static final RecipeSerializer<CutLeatherRecipe> SERIALIZER = new RecipeSerializer<>(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC.fieldOf("equipment").forGetter(CutLeatherRecipe::equipment),
                    Ingredient.CODEC.fieldOf("knife").forGetter(CutLeatherRecipe::knife),
                    Codec.intRange(1, 64).fieldOf("count").forGetter(CutLeatherRecipe::count)
            ).apply(instance, CutLeatherRecipe::new)),
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, CutLeatherRecipe::equipment,
                    Ingredient.CONTENTS_STREAM_CODEC, CutLeatherRecipe::knife,
                    ByteBufCodecs.VAR_INT, CutLeatherRecipe::count,
                    CutLeatherRecipe::new));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.ingredientCount() == 2 && knifeSlot(input) >= 0;
    }

    private int knifeSlot(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            if (knife.test(input.getItem(slot))) {
                for (int other = 0; other < input.size(); other++) {
                    if (slot != other && equipment.test(input.getItem(other))) {
                        return slot;
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return new ItemStack(Items.LEATHER, count);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int slot = knifeSlot(input);
        if (slot >= 0) {
            remaining.set(slot, input.getItem(slot).copyWithCount(1));
        }
        return remaining;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(List.of(equipment, knife));
    }

    @Override
    public List<RecipeDisplay> display() {
        SlotDisplay tool = knife.display();
        return List.of(new ShapelessCraftingRecipeDisplay(
                List.of(equipment.display(), new SlotDisplay.WithRemainder(tool, tool)),
                new SlotDisplay.ItemStackSlotDisplay(new ItemStackTemplate(Items.LEATHER, count)),
                new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }

    @Override
    public RecipeSerializer<CutLeatherRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "ndln_reforge:cut_leather";
    }
}
