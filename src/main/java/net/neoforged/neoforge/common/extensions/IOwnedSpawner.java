/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import org.jspecify.annotations.Nullable;

public interface IOwnedSpawner {
    /// Returns the block entity or entity which owns this spawner object.
    ///
    /// For a [BaseSpawner], this is the [MobSpawnerBlockEntity] or [MinecartSpawner].
    ///
    /// For a [TrialSpawner], this is the [TrialSpawnerBlockEntity].
    @Nullable
    Either<BlockEntity, Entity> getOwner();
}
