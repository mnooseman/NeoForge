/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.level;

import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AlterGroundDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/// This event is fired when [AlterGroundDecorator#placeBlockAt(TreeDecorator.Context, BlockPos)] attempts to alter a ground block when generating a feature.
///
/// An example of this would be large spruce trees converting grass blocks into podzol.
///
/// This event is not [cancellable][ICancellableEvent].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS] only on the [logical server][net.neoforged.fml.LogicalSide#SERVER].
///
/// This event is fired on worker threads, meaning it is unsafe to access external global state.
///
/// Doing so may induce [ConcurrentModificationException] or deadlocks.
public class AlterGroundEvent extends Event {
    private final TreeDecorator.Context ctx;
    private final List<BlockPos> positions;

    private StateProvider provider;

    /// @see [EventHooks#alterGround] as the API endpoint for firing this event.
    @ApiStatus.Internal
    public AlterGroundEvent(TreeDecorator.Context ctx, List<BlockPos> positions, StateProvider provider) {
        this.ctx = ctx;
        this.positions = Collections.unmodifiableList(positions);
        this.provider = provider;
    }

    /// Gets the tree decoration context for the current alteration.
    public TreeDecorator.Context getContext() {
        return this.ctx;
    }

    /// The list of positions that are considered roots is different depending on if the context has roots, logs, or both.
    ///
    /// If [roots][TreeDecorator.Context#roots()] are not present, this list is equivalent to the [logs][TreeDecorator.Context#logs()].
    ///
    /// If there are roots, and the roots have the same y-level as the lowest log, both this list is the union of both lists.
    ///
    /// Otherwise, this list is equal to only the roots.
    ///
    /// In either case, only positions which match the y-level of the zeroth element will be used during placement.
    ///
    /// This list is immutable.
    ///
    /// @return The list of positions that will be used for alteration placement.
    public List<BlockPos> getPositions() {
        return positions;
    }

    /// Gets the current [BlockStateProvider] that will be used by the [AlterGroundDecorator].
    ///
    /// @return The (possibly event-modified) state provider.
    public StateProvider getStateProvider() {
        return this.provider;
    }

    /// Sets the [BlockStateProvider] that will be used by the [AlterGroundDecorator].
    ///
    /// Because this may be modified by multiple mods, it is advisable to wrap [the current provider][#getStateProvider()].
    ///
    /// An example of wrapping the current provider is shown below: `
    /// `
    ///
    /// ```
    /// StateProvider old = event.getStateProvider();
    /// event.setStateProvider((rand, pos) -> {
    ///     BlockState state = old.getState(rand, pos);
    ///     return state.is(Blocks.PODZOL) ? Blocks.REDSTONE_BLOCK.defaultBlockState() : state;
    /// });
    /// ```
    /// `
    /// `
    ///
    /// @param provider The new state provider.
    public void setStateProvider(StateProvider provider) {
        this.provider = Objects.requireNonNull(provider);
    }

    @FunctionalInterface
    public interface StateProvider {
        /// Gets the BlockState that will be placed at the passed position.
        @Nullable
        BlockState getState(WorldGenLevel level, RandomSource random, BlockPos state);
    }
}
