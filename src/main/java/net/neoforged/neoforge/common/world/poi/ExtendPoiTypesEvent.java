/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.world.poi;

import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/// Fired in order to add additional [BlockState]s to foreign [PoiType]s.
///
/// This event is fired on the mod-specific event bus.
public final class ExtendPoiTypesEvent extends Event implements IModBusEvent {
    private final BiConsumer<ResourceKey<PoiType>, Set<BlockState>> registrar;

    ExtendPoiTypesEvent(BiConsumer<ResourceKey<PoiType>, Set<BlockState>> registrar) {
        this.registrar = registrar;
    }

    /// Add the provided [Block]'s [BlockState]s to the [PoiType#matchingStates] of the provided [PoiType]
    ///
    /// @param typeKey The [ResourceKey] of the [PoiType] to append the states to
    /// @param block   The [Block] whose [BlockState]s to append to the PoI type
    public void addBlockToPoi(ResourceKey<PoiType> typeKey, Block block) {
        this.addStatesToPoi(typeKey, Set.copyOf(block.getStateDefinition().getPossibleStates()));
    }

    /// Add the provided [BlockState]s to the [PoiType#matchingStates] of the provided [PoiType]
    ///
    /// @param typeKey The [ResourceKey] of the [PoiType] to append the states to
    /// @param states  The [BlockState]s to append to the PoI type
    public void addStatesToPoi(ResourceKey<PoiType> typeKey, Set<BlockState> states) {
        this.registrar.accept(typeKey, states);
    }
}
