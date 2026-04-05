/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface IBlockCapabilityProvider<T, C extends @Nullable Object> {
    /// Returns the capability, or `null` if not available.
    ///
    /// **If a previously returned capability is not valid anymore, or if a new capability is available,
    /// [Level#invalidateCapabilities(BlockPos)] MUST be called to notify the caches (see below).**
    ///
    /// Capabilities are automatically invalidated by NeoForge in the following cases:
    ///
    ///   - Chunk loads and unloads.
    ///   - Block entity loads and unloads.
    ///   - Block entity placement and destruction.
    ///
    /// In ALL other cases, it is the **responsibility of the modder** to call [Level#invalidateCapabilities(BlockPos)].
    /// For example:
    ///
    ///   - If the configuration of a block entity changes.
    ///   - If a plain block is placed or changes state, by overriding [`onPlace`][BlockBehaviour#onPlace(BlockState, Level, BlockPos, BlockState, boolean)].
    ///     Be careful that if you don't invalidate for every state change, you should not capture the `state` parameter because the state might change!
    ///   - If a plain block is removed, by overriding [`affectNeighborsAfterRemoval`][BlockBehaviour#affectNeighborsAfterRemoval(BlockState, ServerLevel, BlockPos, boolean)].
    ///
    /// @param level       The level.
    /// @param pos         The position.
    /// @param state       The block state.
    /// @param blockEntity The block entity, if present. `null` means that there is no block entity at the target position.
    /// @param context     Extra context, capability-dependent.
    @Nullable
    T getCapability(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, C context);
}
