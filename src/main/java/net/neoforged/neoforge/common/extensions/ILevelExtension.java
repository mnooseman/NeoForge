/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.model.data.ModelDataManager;
import org.jspecify.annotations.Nullable;

public interface ILevelExtension {
    /// Prefix used for all dimension based translations
    ///
    /// All dimension translations must start with this prefix,
    /// followed by the registry namespace and path.
    ///
    /// `dimension.<namespace>.<path>`
    String TRANSLATION_PREFIX = "dimension";

    private Level self() {
        return (Level) this;
    }

    /// The maximum radius to scan for entities when trying to check bounding boxes. Vanilla's default is
    /// 2.0D But mods that add larger entities may increase this.
    public double getMaxEntityRadius();

    /// Increases the max entity radius, this is safe to call with any value.
    /// The setter will verify the input value is larger then the current setting.
    ///
    /// @param value New max radius to set.
    /// @return The new max radius
    public double increaseMaxEntityRadius(double value);

    /// Retrieves the model data manager for the given level. May be null on a server level.
    ///
    /// For model data retrieval, prefer calling [IBlockGetterExtension#getModelData(BlockPos)] rather than this method,
    /// as it works on more than just a level.
    @Nullable
    default ModelDataManager getModelDataManager() {
        return null;
    }

    /// Retrieve a block capability.
    ///
    /// If the block state and/or the block entity is known,
    /// pass them via [#getCapability(BlockCapability, BlockPos, BlockState, BlockEntity, Object)] instead.
    @Nullable
    default <T, C extends @Nullable Object> T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
        return cap.getCapability(self(), pos, null, null, context);
    }

    /// Retrieve a block capability.
    ///
    /// Use this override if the block state and/or the block entity is known,
    /// otherwise prefer the shorter [#getCapability(BlockCapability, BlockPos, Object)].
    ///
    /// If either the block state or the block entity is unknown, simply pass `null`.
    /// This function will fetch `null` parameters from the level,
    /// with some extra checks to attempt to skip unnecessary fetches.
    ///
    /// @param state       the block state, if known, or `null` if unknown
    /// @param blockEntity the block entity, if known, or `null` if unknown
    @Nullable
    default <T, C extends @Nullable Object> T getCapability(BlockCapability<T, C> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return cap.getCapability(self(), pos, state, blockEntity, context);
    }

    /// Retrieve a block capability with no context.
    ///
    /// If the block state and/or the block entity is known,
    /// pass them via [#getCapability(BlockCapability, BlockPos, BlockState, BlockEntity)] instead.
    @Nullable
    default <T> T getCapability(BlockCapability<T, @Nullable Void> cap, BlockPos pos) {
        return cap.getCapability(self(), pos, null, null, null);
    }

    /// Retrieve a block capability with no context.
    ///
    /// Use this override if the block state and/or the block entity is known,
    /// otherwise prefer the shorter [#getCapability(BlockCapability, BlockPos)].
    ///
    /// If either the block state or the block entity is unknown, simply pass `null`.
    /// This function will fetch `null` parameters from the level,
    /// with some extra checks to attempt to skip unnecessary fetches.
    ///
    /// @param state       the block state, if known, or `null` if unknown
    /// @param blockEntity the block entity, if known, or `null` if unknown
    @Nullable
    default <T> T getCapability(BlockCapability<T, @Nullable Void> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity) {
        return cap.getCapability(self(), pos, state, blockEntity, null);
    }

    /// Notify all listeners that the capabilities at a specific position might have changed.
    /// This includes new capabilities becoming available.
    ///
    /// This method will only do something on [ServerLevel]s,
    /// but it is safe to call on any [Level], without the need for an `instanceof` check.
    ///
    /// If you already have a block entity at that position, you can call [BlockEntity#invalidateCapabilities()] instead.
    default void invalidateCapabilities(BlockPos pos) {}

    /// Notify all listeners that the capabilities at all the positions in a chunk might have changed.
    /// This includes new capabilities becoming available.
    ///
    /// This method will only do something on [ServerLevel]s,
    /// but it is safe to call on any [Level], without the need for an `instanceof` check.
    default void invalidateCapabilities(ChunkPos pos) {}

    /// Returns the translation key for this dimension.
    ///
    /// Used when looking up the matching translation.
    ///
    /// @return Translation key used to lookup translation for this dimension.
    /// @see #TRANSLATION\_PREFIX
    default String getDescriptionKey() {
        return self().dimension().identifier().toLanguageKey(TRANSLATION_PREFIX);
    }

    /// Returns Component which looks up the matching value for [#getDescriptionKey()][#getDescriptionKey()],
    /// falling back to the registry name if no translation exists.
    ///
    /// @return Translated name or registry name if none exists.
    /// @see #getDescriptionKey()
    default Component getDescription() {
        return Component.translatableWithFallback(getDescriptionKey(), self().dimension().identifier().toString());
    }
}
