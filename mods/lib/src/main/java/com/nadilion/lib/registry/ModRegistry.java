package com.nadilion.lib.registry;

import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.api.event.registry.FabricRegistry;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers content in the caller's namespace. Nothing is registered on construction. */
public record ModRegistry(String namespace, String previousNamespace) {
    public ModRegistry(String namespace) {
        this(namespace, null);
    }

    public static ModRegistry fromHaskellFam(String namespace) {
        return new ModRegistry(namespace, LegacyIds.HASKELLFAM);
    }

    public Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    /** Register only the current ID. Fabric aliases resolve old saves to the same registry entry. */
    public <T, V extends T> V register(Registry<T> registry, Identifier key, V value) {
        Registry.register(registry, key, value);
        addAlias(registry, key);
        return value;
    }

    private void addAlias(Registry<?> registry, Identifier key) {
        if (previousNamespace != null && namespace.equals(key.getNamespace())) {
            Identifier old = Identifier.fromNamespaceAndPath(previousNamespace, key.getPath());
            ((FabricRegistry) registry).addAlias(old, key);
        }
    }

    /** Data-driven registries are rebuilt on reload, unlike the built-in registries. */
    public <T> void migrateDynamicRegistry(ResourceKey<Registry<T>> registryKey) {
        DynamicRegistrySetupCallback.EVENT.register(view -> view.getOptional(registryKey).ifPresent(registry ->
                RegistryEntryAddedCallback.event(registry).register((rawId, id, value) -> addAlias(registry, id))));
    }

    public Item item(String path) {
        return item(path, Item::new, new Item.Properties());
    }

    public <T extends Item> T item(String path, Function<Item.Properties, T> factory, Item.Properties properties) {
        var key = ResourceKey.create(Registries.ITEM, id(path));
        return register(BuiltInRegistries.ITEM, key.identifier(), factory.apply(properties.setId(key)));
    }

    public <T extends Block> T block(String path, Function<BlockBehaviour.Properties, T> factory,
            BlockBehaviour.Properties properties) {
        var key = ResourceKey.create(Registries.BLOCK, id(path));
        return register(BuiltInRegistries.BLOCK, key.identifier(), factory.apply(properties.setId(key)));
    }

    public BlockItem blockItem(String path, Block block, Item.Properties properties) {
        BlockItem item = item(path, props -> new BlockItem(block, props), properties);
        item.registerBlocks(Item.BY_BLOCK, item);
        return item;
    }

    public BlockItem blockItem(String path, Block block) {
        return blockItem(path, block, new Item.Properties().useBlockDescriptionPrefix());
    }

    public <T extends BlockEntity> BlockEntityType<T> blockEntity(String path,
            BlockEntityType.BlockEntitySupplier<T> factory, Block... blocks) {
        return register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(path),
                new BlockEntityType<>(factory, Set.of(blocks)));
    }

    public <M extends AbstractContainerMenu> MenuType<M> menu(String path, BiFunction<Integer, Inventory, M> factory) {
        return register(BuiltInRegistries.MENU, id(path), new MenuType<>(factory::apply, FeatureFlags.DEFAULT_FLAGS));
    }

    public <T extends Entity> EntityType<T> entity(String path, EntityType.Builder<T> builder) {
        var key = ResourceKey.create(Registries.ENTITY_TYPE, id(path));
        return register(BuiltInRegistries.ENTITY_TYPE, key.identifier(), builder.build(key));
    }

    public SpawnEggItem spawnEgg(EntityType<?> type) {
        return item(EntityType.getKey(type).getPath() + "_spawn_egg", SpawnEggItem::new,
                new Item.Properties().spawnEgg(type));
    }

    public SoundEvent sound(String path) {
        Identifier key = id(path);
        return register(BuiltInRegistries.SOUND_EVENT, key, SoundEvent.createVariableRangeEvent(key));
    }

    public void creativeTab(String tab, Item... items) {
        var key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.parse(tab));
        CreativeModeTabEvents.modifyOutputEvent(key).register(output -> {
            for (Item item : items) {
                output.accept(item);
            }
        });
    }
}
