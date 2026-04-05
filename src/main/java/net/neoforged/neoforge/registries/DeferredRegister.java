/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/// A helper class to aid in registering objects to modded and [vanilla registries][BuiltInRegistries] and
/// provide deferred suppliers to access those objects.
///
/// This class maintains a list of all suppliers for entries and registers them during the proper [RegisterEvent]
/// event, after being [registered][#register(IEventBus)] to an event bus.
///
/// Suppliers should return _new_ instances every time they are invoked.
///
/// To create an instance of this helper class, use any of the three factory methods: [#create(Registry, String)],
/// [#create(ResourceKey, String)], or [#create(Identifier, String)]. There are also specialized
/// subclasses of this helper for [Block]s and [Item]s, created through [#createBlocks(String)] and
/// [#createItems(String)] respectively. (Be sure to _store the concrete type_ of those subclasses, rather than
/// storing them generically as `DeferredRegister<Block>` or `DeferredRegister<Item>`.)
///
/// Here are some common examples for using this class:
///
/// ```
/// private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
/// private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
/// private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MODID);
/// // If you don't care about the actual Block class, use the simple variants
/// public static final DeferredBlock<Block> ROCK_BLOCK = BLOCKS.registerSimpleBlock("rock", Block.Properties.create(Material.ROCK));
/// public static final DeferredItem<BlockItem> ROCK_ITEM = ITEMS.registerSimpleBlockItem(ROCK_BLOCK, new Item.Properties());
/// // Otherwise, use the regular (non-'simple') variants
/// public static final DeferredBlock<SpecialRockBlock> SPECIAL_ROCK_BLOCK = BLOCKS.registerBlock("special_rock",
///         SpecialRockBlock::new, Block.Properties.create(Material.ROCK));
/// // (#registerSimpleBlockItem does not have a non-'simple' variant -- register an item in the usual way)
/// public static final DeferredItem<SpecialRockItem> SPECIAL_ROCK_ITEM = ITEMS.register("special_rock",
///         () -> new SpecialRockItem(SPECIAL_ROCK_BLOCK.get(), new Item.Properties()))
/// // (Can be DeferredHolder<BlockEntityType<?>, BlockEntityType<RockBlockEntity>> if you prefer)
/// public static final Supplier<BlockEntityType<RockBlockEntity>> ROCK_BLOCK_ENTITY = BLOCK_ENTITIES.register("rock",
///         () -> BlockEntityType.Builder.of(RockBlockEntity::new, ROCK_BLOCK.get()).build(null));
/// public ExampleMod(IEventBus modBus) {
///     ITEMS.register(modBus);
///     BLOCKS.register(modBus);
///     BLOCK_ENTITIES.register(modBus);
/// }
/// ```
///
/// @param <T> the base registry type
///
/// @see DeferredRegister.Blocks
/// @see DeferredRegister.Items
public class DeferredRegister<T> {
    /// DeferredRegister factory for modded registries or [vanilla registries][BuiltInRegistries].
    ///
    /// If the registry is never created, any [DeferredHolder]s made from this DeferredRegister will throw an exception.
    ///
    /// @param registry  the registry to register to
    /// @param namespace the namespace for all objects registered to this DeferredRegister
    /// @see #create(ResourceKey, String)
    /// @see #create(Identifier, String)
    /// @see #createItems(String)
    /// @see #createBlocks(String)
    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    /// DeferredRegister factory for modded registries or [vanilla registries][BuiltInRegistries] to lookup based on the provided registry key. Supports both registries that already exist or do not exist yet.
    ///
    /// If the registry is never created, any [DeferredHolder]s made from this DeferredRegister will throw an exception.
    ///
    /// @param key       the key of the registry to reference. May come from another DeferredRegister through [#getRegistryKey()].
    /// @param namespace the namespace for all objects registered to this DeferredRegister
    /// @see #create(Registry, String)
    /// @see #create(Identifier, String)
    /// @see #createItems(String)
    /// @see #createBlocks(String)
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    /// DeferredRegister factory for custom forge registries or [`vanilla registries`][BuiltInRegistries] to lookup based on the provided registry name. Supports both registries that already exist or do not exist yet.
    ///
    /// If the registry is never created, any [DeferredHolder]s made from this DeferredRegister will throw an exception.
    ///
    /// @param registryName The name of the registry, should include namespace. May come from another DeferredRegister through [#getRegistryName()].
    /// @param modid        The namespace for all objects registered to this DeferredRegister
    /// @see #create(Registry, String)
    /// @see #create(ResourceKey, String)
    /// @see #createItems(String)
    /// @see #createBlocks(String)
    public static <B> DeferredRegister<B> create(Identifier registryName, String modid) {
        return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), modid);
    }

    /// Factory for a specialized [DeferredRegister] for [`Items`][Item].
    ///
    /// @param modid The namespace for all objects registered to this [DeferredRegister]
    /// @see #create(Registry, String)
    /// @see #create(ResourceKey, String)
    /// @see #create(Identifier, String)
    /// @see #createBlocks(String)
    public static DeferredRegister.Items createItems(String modid) {
        return new Items(modid);
    }

    /// Factory for a specialized DeferredRegister for [`Blocks`][Block].
    ///
    /// @param modid The namespace for all objects registered to this DeferredRegister
    /// @see #create(Registry, String)
    /// @see #create(ResourceKey, String)
    /// @see #create(Identifier, String)
    /// @see #createItems(String)
    public static DeferredRegister.Blocks createBlocks(String modid) {
        return new Blocks(modid);
    }

    /// Factory for a specialized DeferredRegister for [`DataComponentTypes`][DataComponentType].
    ///
    /// @param registryKey The key for the data component type registry, like [Registries#DATA\_COMPONENT\_TYPE] for item data components
    /// @param modid       The namespace for all objects registered to this DeferredRegister
    /// @see #create(Registry, String)
    /// @see #create(ResourceKey, String)
    /// @see #create(Identifier, String)
    /// @see #createItems(String)
    public static DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String modid) {
        return new DataComponents(registryKey, modid);
    }

    /// Factory for a specialized DeferredRegister for [`EntityTypes`][EntityType].
    ///
    /// @param modid The namespace for all objects registered to this DeferredRegister
    /// @see #create(Registry, String)
    /// @see #create(ResourceKey, String)
    /// @see #create(Identifier, String)
    public static Entities createEntities(String modid) {
        return new Entities(modid);
    }

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
    private final Set<DeferredHolder<T, ? extends T>> entriesView = Collections.unmodifiableSet(entries.keySet());
    private final Map<Identifier, Identifier> aliases = new HashMap<>();

    @Nullable
    private Registry<T> customRegistry;
    @Nullable
    private RegistryHolder<T> registryHolder;
    private boolean seenRegisterEvent = false;
    private boolean seenNewRegistryEvent = false;
    private boolean registeredEventBus = false;

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = Objects.requireNonNull(registryKey);
        this.namespace = Objects.requireNonNull(namespace);
    }

    /// Adds a new entry to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created entry automatically.
    ///
    /// @param name The new entry's name. It will automatically have the [namespace][#getNamespace()] prefixed.
    /// @param sup  A factory for the new entry. The factory should not cache the created entry.
    /// @return A [DeferredHolder] that will track updates from the registry for this entry.
    public <I extends T> DeferredHolder<T, I> register(final String name, final Supplier<? extends I> sup) {
        return this.register(name, key -> sup.get());
    }

    /// Adds a new entry to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created entry automatically.
    ///
    /// @param name The new entry's name. It will automatically have the [namespace][#getNamespace()] prefixed.
    /// @param func A factory for the new entry. The factory should not cache the created entry.
    /// @return A [DeferredHolder] that will track updates from the registry for this entry.
    public <I extends T> DeferredHolder<T, I> register(final String name, final Function<Identifier, ? extends I> func) {
        if (seenRegisterEvent)
            throw new IllegalStateException("Cannot register new entries to DeferredRegister after RegisterEvent has been fired.");
        Objects.requireNonNull(name);
        Objects.requireNonNull(func);
        final Identifier key = Identifier.fromNamespaceAndPath(namespace, name);

        DeferredHolder<T, I> ret = createHolder(this.registryKey, key);

        if (entries.putIfAbsent(ret, () -> func.apply(key)) != null) {
            throw new IllegalArgumentException("Duplicate registration " + name);
        }

        return ret;
    }

    /// Create a [DeferredHolder] or an inheriting type to be stored.
    ///
    /// @param registryKey The key of the registry.
    /// @param key         The resource location of the entry.
    /// @return The new instance of [DeferredHolder] or an inheriting type.
    /// @param <I> The specific type of the entry.
    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, Identifier key) {
        return DeferredHolder.create(registryKey, key);
    }

    /// This method is used to configure a custom modded registry. It can only be invoked by a single DeferredRegister instance for a given registry key.
    ///
    /// @param consumer A consumer that configures the provided RegistryBuilder during [NewRegistryEvent]
    /// @return The [Registry] linked to [#getRegistryKey()].
    public Registry<T> makeRegistry(final Consumer<RegistryBuilder<T>> consumer) {
        return makeRegistry(this.registryKey.identifier(), consumer);
    }

    /// Returns a supplier for the [Registry] linked to this deferred register. For vanilla registries, this will always return a non-null registry. For modded registries, a non-null registry will only be returned after [NewRegistryEvent] fires, or if [#makeRegistry(Consumer)] is called on this same DeferredRegister instance.
    ///
    /// To register additional DeferredRegisters for custom modded registries, use [#create(ResourceKey, String)] which can take a registry key from [#getRegistryKey()].
    public Supplier<Registry<T>> getRegistry() {
        if (this.registryHolder == null)
            this.registryHolder = new RegistryHolder<>(this.registryKey);

        return this.registryHolder;
    }

    /// Creates a tag key based on the current namespace and provided path as the location and the registry name linked to this DeferredRegister. To control the namespace, use [#createTagKey(Identifier)].
    ///
    /// @see #createTagKey(Identifier)
    public TagKey<T> createTagKey(String path) {
        Objects.requireNonNull(path);
        return createTagKey(Identifier.fromNamespaceAndPath(this.namespace, path));
    }

    /// Creates a tag key based on the provided resource location and the registry name linked to this DeferredRegister. To use the [current namespace][#getNamespace()] as the tag key namespace automatically, use [#createTagKey(String)].
    ///
    /// @see #createTagKey(String)
    public TagKey<T> createTagKey(Identifier location) {
        Objects.requireNonNull(location);
        return TagKey.create(this.registryKey, location);
    }

    /// Adds an alias that maps from the name specified by `from` to the name specified by `to`.
    ///
    /// Any registry lookups that target the first name will resolve as the second name, if the first name is not present.
    ///
    /// @param from The source registry name to alias from.
    /// @param to   The target registry name to alias to.
    public void addAlias(Identifier from, Identifier to) {
        if (seenRegisterEvent)
            throw new IllegalStateException("Cannot add aliases to DeferredRegister after RegisterEvent has been fired.");

        this.aliases.put(from, to);
    }

    /// Adds our event handler to the specified event bus, this MUST be called in order for this class to function. See [`the example usage`][DeferredRegister].
    ///
    /// @param bus The Mod Specific event bus.
    public void register(IEventBus bus) {
        if (this.registeredEventBus)
            throw new IllegalStateException("Cannot register DeferredRegister to more than one event bus.");
        this.registeredEventBus = true;
        bus.addListener(this::addEntries);
        bus.addListener(this::addRegistry);
    }

    /// @return The unmodifiable view of registered entries. Useful for bulk operations on all values.
    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return entriesView;
    }

    /// @return The registry key stored in this deferred register. Useful for creating new deferred registers based on an existing one.
    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return this.registryKey;
    }

    /// @return The registry name stored in this deferred register. Useful for creating new deferred registers based on an existing one.
    public Identifier getRegistryName() {
        return this.registryKey.identifier();
    }

    /// {@return the modid/namespace associated with this deferred register}
    public String getNamespace() {
        return this.namespace;
    }

    private Registry<T> makeRegistry(final Identifier registryName, final Consumer<RegistryBuilder<T>> consumer) {
        if (registryName == null)
            throw new IllegalStateException("Cannot create a registry without specifying a registry name");
        if (BuiltInRegistries.REGISTRY.containsKey(registryName) || this.customRegistry != null)
            throw new IllegalStateException("Cannot create a registry that already exists - " + this.registryKey);
        if (this.seenNewRegistryEvent)
            throw new IllegalStateException("Cannot create a registry after NewRegistryEvent was fired");

        RegistryBuilder<T> registryBuilder = new RegistryBuilder<>(this.registryKey);
        consumer.accept(registryBuilder);
        this.customRegistry = registryBuilder.create();
        this.registryHolder = new RegistryHolder<>(this.registryKey);
        this.registryHolder.registry = this.customRegistry;
        return this.customRegistry;
    }

    private void addEntries(RegisterEvent event) {
        if (!event.getRegistryKey().equals(this.registryKey)) {
            return;
        }
        this.seenRegisterEvent = true;
        Registry<T> registry = event.getRegistry(this.registryKey);
        this.aliases.forEach(registry::addAlias);
        for (Entry<DeferredHolder<T, ? extends T>, Supplier<? extends T>> e : entries.entrySet()) {
            event.register(this.registryKey, e.getKey().getId(), () -> e.getValue().get());
            e.getKey().bind(false);
        }
    }

    private void addRegistry(NewRegistryEvent event) {
        this.seenNewRegistryEvent = true;
        if (this.customRegistry != null) {
            event.register(this.customRegistry);
        }
    }

    /// Specialized DeferredRegister for [`Blocks`][Block] that uses the specialized [DeferredBlock] as the return type for [#register].
    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Registries.BLOCK, namespace);
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func A factory for the new block. The factory should not cache the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        @SuppressWarnings("unchecked")
        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Function<Identifier, ? extends B> func) {
            return (DeferredBlock<B>) super.register(name, func);
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param sup  A factory for the new block. The factory should not cache the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
            return this.register(name, key -> sup.get());
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name  The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func  A factory for the new block. The factory should not cache the created block.
        /// @param props The properties for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, BlockBehaviour.Properties)
        /// @see #registerSimpleBlock(String)
        /// @deprecated Use [#registerBlock(String, Function, Supplier)] or [#registerBlock(String, Function, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties props) {
            return this.registerBlock(name, func, () -> props);
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name       The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func       A factory for the new block. The factory should not cache the created block.
        /// @param properties The supplied properties for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, UnaryOperator)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, Supplier)
        /// @see #registerSimpleBlock(String, UnaryOperator)
        /// @see #registerSimpleBlock(String)
        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, Supplier<BlockBehaviour.Properties> properties) {
            return this.register(name, key -> func.apply(properties.get().setId(ResourceKey.create(Registries.BLOCK, key))));
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name       The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func       A factory for the new block. The factory should not cache the created block.
        /// @param properties The unary operator, which is passed a new [BlockBehaviour.Properties] for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, Supplier)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, Supplier)
        /// @see #registerSimpleBlock(String, UnaryOperator)
        /// @see #registerSimpleBlock(String)
        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, UnaryOperator<BlockBehaviour.Properties> properties) {
            return this.registerBlock(name, func, () -> properties.apply(BlockBehaviour.Properties.of()));
        }

        /// Adds a new block to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        /// This method uses the default [BlockBehaviour.Properties].
        ///
        /// @param name The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func A factory for the new block. The factory should not cache the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, Supplier)
        /// @see #registerBlock(String, Function, UnaryOperator)
        /// @see #registerSimpleBlock(String, Supplier)
        /// @see #registerSimpleBlock(String, UnaryOperator)
        /// @see #registerSimpleBlock(String)
        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func) {
            return this.registerBlock(name, func, UnaryOperator.identity());
        }

        /// Adds a new simple [Block] with the given [`properties`][BlockBehaviour.Properties] to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name  The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param props The properties for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, BlockBehaviour.Properties)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String)
        /// @deprecated Use [#registerSimpleBlock(String, Supplier)] or [#registerSimpleBlock(String, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties props) {
            return this.registerBlock(name, Block::new, () -> props);
        }

        /// Adds a new simple [Block] with the given [`properties`][BlockBehaviour.Properties] to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name       The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param properties The supplied properties for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, Supplier)
        /// @see #registerBlock(String, Function, UnaryOperator)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, UnaryOperator)
        /// @see #registerSimpleBlock(String)
        public DeferredBlock<Block> registerSimpleBlock(String name, Supplier<BlockBehaviour.Properties> properties) {
            return this.registerBlock(name, Block::new, properties);
        }

        /// Adds a new simple [Block] with the given [`properties`][BlockBehaviour.Properties] to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name       The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param properties The unary operator, which is passed a new [BlockBehaviour.Properties] for the created block.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, Supplier)
        /// @see #registerBlock(String, Function, UnaryOperator)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, Supplier)
        /// @see #registerSimpleBlock(String)
        public DeferredBlock<Block> registerSimpleBlock(String name, UnaryOperator<BlockBehaviour.Properties> properties) {
            return this.registerBlock(name, Block::new, properties);
        }

        /// Adds a new simple [Block] with the default [`properties`][BlockBehaviour.Properties] to the list of entries to be registered and returns a [DeferredHolder] that will be populated with the created block automatically.
        ///
        /// @param name The new block's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @return A [DeferredHolder] that will track updates from the registry for this block.
        /// @see #registerBlock(String, Function, Supplier)
        /// @see #registerBlock(String, Function, UnaryOperator)
        /// @see #registerBlock(String, Function)
        /// @see #registerSimpleBlock(String, Supplier)
        /// @see #registerSimpleBlock(String, UnaryOperator)
        public DeferredBlock<Block> registerSimpleBlock(String name) {
            return this.registerSimpleBlock(name, UnaryOperator.identity());
        }

        @Override
        protected <I extends Block> DeferredBlock<I> createHolder(ResourceKey<? extends Registry<Block>> registryKey, Identifier key) {
            return DeferredBlock.createBlock(ResourceKey.create(registryKey, key));
        }
    }

    /// Specialized DeferredRegister for [`Items`][Item] that uses the specialized [DeferredItem] as the return type for [#register].
    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(Registries.ITEM, namespace);
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func A factory for the new item. The factory should not cache the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #register(String, Supplier)
        @SuppressWarnings("unchecked")
        @Override
        public <I extends Item> DeferredItem<I> register(String name, Function<Identifier, ? extends I> func) {
            return (DeferredItem<I>) super.register(name, func);
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param sup  A factory for the new item. The factory should not cache the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #register(String, Function)
        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
            return this.register(name, key -> sup.get());
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param block      The supplier for the block to create a [BlockItem] for.
        /// @param properties The properties for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, Item.Properties)
        /// @see #registerSimpleBlockItem(Holder)
        /// @deprecated Use [#registerSimpleBlockItem(String, Supplier, Supplier)] or [#registerSimpleBlockItem(String, Supplier, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties properties) {
            return this.registerSimpleBlockItem(name, block, () -> properties);
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param block      The supplier for the block to create a [BlockItem] for.
        /// @param properties The supplied properties for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, UnaryOperator)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, Supplier)
        /// @see #registerSimpleBlockItem(Holder, UnaryOperator)
        /// @see #registerSimpleBlockItem(Holder)
        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Supplier<Item.Properties> properties) {
            return this.registerItem(name, props -> new BlockItem(block.get(), props), () -> properties.get().useBlockDescriptionPrefix());
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param block      The supplier for the block to create a [BlockItem] for.
        /// @param properties The unary operator, which is passed a new [Item.Properties] for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Supplier)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, Supplier)
        /// @see #registerSimpleBlockItem(Holder, UnaryOperator)
        /// @see #registerSimpleBlockItem(Holder)
        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, UnaryOperator<Item.Properties> properties) {
            return this.registerSimpleBlockItem(name, block, () -> properties.apply(new Item.Properties()));
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        /// This method uses the default [Item.Properties].
        ///
        /// @param name  The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param block The supplier for the block to create a [BlockItem] for.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Supplier)
        /// @see #registerSimpleBlockItem(String, Supplier, UnaryOperator)
        /// @see #registerSimpleBlockItem(Holder, Supplier)
        /// @see #registerSimpleBlockItem(Holder, UnaryOperator)
        /// @see #registerSimpleBlockItem(Holder)
        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return this.registerSimpleBlockItem(name, block, UnaryOperator.identity());
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        /// Where the name is determined by the name of the given block.
        ///
        /// @param block      The [DeferredHolder] of the [Block] for the [BlockItem].
        /// @param properties The properties for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Item.Properties)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder)
        /// @deprecated Use [#registerSimpleBlockItem(Holder, Supplier)] or [#registerSimpleBlockItem(Holder, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, Item.Properties properties) {
            return this.registerSimpleBlockItem(block, () -> properties);
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        /// Where the name is determined by the name of the given block.
        ///
        /// @param block      The [DeferredHolder] of the [Block] for the [BlockItem].
        /// @param properties The supplied properties for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Supplier)
        /// @see #registerSimpleBlockItem(String, Supplier, UnaryOperator)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, UnaryOperator)
        /// @see #registerSimpleBlockItem(Holder)
        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, Supplier<Item.Properties> properties) {
            return this.registerSimpleBlockItem(block.unwrapKey().orElseThrow().identifier().getPath(), block::value, properties);
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        /// Where the name is determined by the name of the given block.
        ///
        /// @param block      The [DeferredHolder] of the [Block] for the [BlockItem].
        /// @param properties The unary operator, which is passed a new [Item.Properties] for the created [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Supplier)
        /// @see #registerSimpleBlockItem(String, Supplier, UnaryOperator)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, Supplier)
        /// @see #registerSimpleBlockItem(Holder)
        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, UnaryOperator<Item.Properties> properties) {
            return this.registerSimpleBlockItem(block, () -> properties.apply(new Item.Properties()));
        }

        /// Adds a new simple [BlockItem] for the given [Block] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        /// Where the name is determined by the name of the given block and uses the default [Item.Properties].
        ///
        /// @param block The [DeferredHolder] of the [Block] for the [BlockItem].
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerSimpleBlockItem(String, Supplier, Supplier)
        /// @see #registerSimpleBlockItem(String, Supplier, UnaryOperator)
        /// @see #registerSimpleBlockItem(String, Supplier)
        /// @see #registerSimpleBlockItem(Holder, Supplier)
        /// @see #registerSimpleBlockItem(Holder, UnaryOperator)
        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block) {
            return this.registerSimpleBlockItem(block, UnaryOperator.identity());
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name  The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func  A factory for the new item. The factory should not cache the created item.
        /// @param props The properties for the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, Item.Properties)
        /// @see #registerSimpleItem(String)
        /// @deprecated Use [#registerItem(String, Function, Supplier)] or [#registerItem(String, Function, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Item.Properties props) {
            return this.registerItem(name, func, () -> props);
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func       A factory for the new item. The factory should not cache the created item.
        /// @param properties The supplied properties for the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, UnaryOperator)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, Supplier)
        /// @see #registerSimpleItem(String, UnaryOperator)
        /// @see #registerSimpleItem(String)
        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Supplier<Item.Properties> properties) {
            return this.register(name, key -> func.apply(properties.get().setId(ResourceKey.create(Registries.ITEM, key))));
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func       A factory for the new item. The factory should not cache the created item.
        /// @param properties The unary operator, which is passed a new [Item.Properties] for the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Supplier)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, Supplier)
        /// @see #registerSimpleItem(String, UnaryOperator)
        /// @see #registerSimpleItem(String)
        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, UnaryOperator<Item.Properties> properties) {
            return this.registerItem(name, func, () -> properties.apply(new Item.Properties()));
        }

        /// Adds a new item to the list of entries to be registered and returns a [DeferredItem] that will be populated with the created item automatically.
        /// This method uses the default [Item.Properties].
        ///
        /// @param name The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param func A factory for the new item. The factory should not cache the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Supplier)
        /// @see #registerItem(String, Function, UnaryOperator)
        /// @see #registerSimpleItem(String, Supplier)
        /// @see #registerSimpleItem(String, UnaryOperator)
        /// @see #registerSimpleItem(String)
        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
            return this.registerItem(name, func, UnaryOperator.identity());
        }

        /// Adds a new simple [Item] with the given [`properties`][Item.Properties] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name  The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param props A factory for the new item. The factory should not cache the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Item.Properties)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String)
        /// @deprecated Use [#registerSimpleItem(String, Supplier)] or [#registerSimpleItem(String, UnaryOperator)] instead.
        @Deprecated(since = "1.21.10", forRemoval = true)
        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties props) {
            return this.registerItem(name, Item::new, props);
        }

        /// Adds a new simple [Item] with the given [`properties`][Item.Properties] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param properties The supplied properties for the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Supplier)
        /// @see #registerItem(String, Function, UnaryOperator)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, UnaryOperator)
        /// @see #registerSimpleItem(String)
        public DeferredItem<Item> registerSimpleItem(String name, Supplier<Item.Properties> properties) {
            return this.registerItem(name, Item::new, properties);
        }

        /// Adds a new simple [Item] with the given [`properties`][Item.Properties] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name       The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param properties The unary operator, which is passed a new [Item.Properties] for the created item.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Supplier)
        /// @see #registerItem(String, Function, UnaryOperator)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, Supplier)
        /// @see #registerSimpleItem(String)
        public DeferredItem<Item> registerSimpleItem(String name, UnaryOperator<Item.Properties> properties) {
            return this.registerItem(name, Item::new, properties);
        }

        /// Adds a new simple [Item] with the default [`properties`][Item.Properties] to the list of entries to be registered and
        /// returns a [DeferredItem] that will be populated with the created item automatically.
        ///
        /// @param name The new item's name. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @return A [DeferredItem] that will track updates from the registry for this item.
        /// @see #registerItem(String, Function, Supplier)
        /// @see #registerItem(String, Function, UnaryOperator)
        /// @see #registerItem(String, Function)
        /// @see #registerSimpleItem(String, Supplier)
        /// @see #registerSimpleItem(String, UnaryOperator)
        public DeferredItem<Item> registerSimpleItem(String name) {
            return this.registerItem(name, Item::new, UnaryOperator.identity());
        }

        @Override
        protected <I extends Item> DeferredItem<I> createHolder(ResourceKey<? extends Registry<Item>> registryKey, Identifier key) {
            return DeferredItem.createItem(ResourceKey.create(registryKey, key));
        }
    }

    /// Specialized DeferredRegister for [`DataComponentTypes`][DataComponentType].
    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
        protected DataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String namespace) {
            super(registryKey, namespace);
        }

        /// Convenience method that constructs a builder for use in the operator. Use this to avoid inference issues.
        ///
        /// @param name    The name for this data component type. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param builder The unary operator, which is passed a new builder for user operations, then builds it upon registration.
        /// @return A [DeferredHolder] which reflects the data that will be registered.
        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<D>> builder) {
            return this.register(name, () -> builder.apply(DataComponentType.builder()).build());
        }
    }

    /// Specialized DeferredRegister for [`EntityTypes`][EntityType].
    public static class Entities extends DeferredRegister<EntityType<?>> {
        protected Entities(String namespace) {
            super(Registries.ENTITY_TYPE, namespace);
        }

        /// Convenience method that constructs a builder. Use this to avoid inference issues.
        ///
        /// @param name     The name for this entity type. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param factory  The factory used to typically construct the entity when using an existing helper from the type.
        /// @param category The category of the entity, typically [MobCategory#MISC] for non-living entities, or one of the others for living entities.
        /// @return A [DeferredHolder] which reflects the data that will be registered.
        /// @param <E> the type of the entity
        public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory, MobCategory category) {
            return this.registerEntityType(name, factory, category, UnaryOperator.identity());
        }

        /// Convenience method that constructs a builder for use in the operator. Use this to avoid inference issues.
        ///
        /// @param name     The name for this entity type. It will automatically have the [namespace][#getNamespace()] prefixed.
        /// @param factory  The factory used to typically construct the entity when using an existing helper from the type.
        /// @param category The category of the entity, typically [MobCategory#MISC] for non-living entities, or one of the others for living entities.
        /// @param builder  The unary operator, which is passed a new builder for user operators, then builds it upon registration.
        /// @return A [DeferredHolder] which reflects the data that will be registered.
        /// @param <E> the type of the entity
        public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory, MobCategory category, UnaryOperator<EntityType.Builder<E>> builder) {
            return this.register(name, key -> builder.apply(EntityType.Builder.of(factory, category)).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
        }
    }

    private static class RegistryHolder<V> implements Supplier<Registry<V>> {
        private final ResourceKey<? extends Registry<V>> registryKey;
        private Registry<V> registry = null;

        private RegistryHolder(ResourceKey<? extends Registry<V>> registryKey) {
            this.registryKey = registryKey;
        }

        @SuppressWarnings({ "unchecked", "rawtypes" })
        @Override
        public @Nullable Registry<V> get() {
            // Keep looking up the registry until it's not null
            if (this.registry == null)
                this.registry = (Registry<V>) BuiltInRegistries.REGISTRY.getValueOrThrow((ResourceKey) this.registryKey);

            return this.registry;
        }
    }
}
