package com.nadilion.echoitems;

import java.util.HashSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public final class EchoTunerItem extends Item {
    // The shared tag enables tuning, but only specific ore families expand a pulse's matches.
    private static final TagKey<Block> COMMON_ORES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath("c", "ores"));

    public EchoTunerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
        return enchantment.is(Enchantments.UNBREAKING);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.ndln_echoitems.echo_tuner.hint"));
    }

    // Called before block interaction, since redstone ore consumes a normal item use.
    public static InteractionResult tune(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof EchoTunerItem) || player.isSpectator()) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(COMMON_ORES) && !state.is(BlockTags.ORES) && !state.is(Blocks.ANCIENT_DEBRIS)
                && state.typeHolder().tags().noneMatch(EchoTunerItem::isOreFamily)) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        if (player instanceof ServerPlayer server) {
            ServerPlayNetworking.send(server, new Pulse(pos, state.getBlock()));
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.25F);
            level.playSound(null, pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.PLAYERS, 0.8F, 0.75F);
            level.gameEvent(player, GameEvent.INSTRUMENT_PLAY, pos);
            player.getCooldowns().addCooldown(stack, 40);
            stack.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isOreFamily(TagKey<Block> tag) {
        Identifier id = tag.location();
        return id.getNamespace().equals("minecraft") && id.getPath().endsWith("_ores")
                || id.getNamespace().equals("c") && id.getPath().startsWith("ores/");
    }

    public record Pulse(BlockPos origin, Block ore) implements CustomPacketPayload {
        public static final Type<Pulse> TYPE = new Type<>(Identifier.fromNamespaceAndPath("ndln_echoitems", "ore_pulse"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pulse> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Pulse::origin, ByteBufCodecs.registry(Registries.BLOCK), Pulse::ore, Pulse::new);

        @Override
        public Type<Pulse> type() {
            return TYPE;
        }

        public Predicate<BlockState> matches() {
            var blocks = new HashSet<Block>();
            blocks.add(ore);
            ore.builtInRegistryHolder().tags().filter(EchoTunerItem::isOreFamily).forEach(tag -> {
                for (var entry : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
                    blocks.add(entry.value());
                }
            });
            return state -> blocks.contains(state.getBlock());
        }
    }
}
