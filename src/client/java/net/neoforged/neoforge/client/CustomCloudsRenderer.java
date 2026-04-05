/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import org.joml.Matrix4fc;

/// A custom cloud renderer that can be registered using [`)`][RegisterCustomEnvironmentEffectRendererEvent#registerCloudRenderer]
/// and used with [net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes#CUSTOM\_CLOUDS].
///
/// Custom render state needed for the various render methods must be extracted via [ExtractLevelRenderStateEvent]
/// and stored in the provided [LevelRenderState].
///
/// @see RegisterCustomEnvironmentEffectRendererEvent#registerCloudRenderer
/// @see net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes#CUSTOM\_CLOUDS
public interface CustomCloudsRenderer {
    /// Renders the clouds of this dimension.
    ///
    /// @return true to prevent vanilla cloud rendering
    default boolean renderClouds(LevelRenderState levelRenderState, Vec3 camPos, CloudStatus cloudStatus, int cloudColor, float cloudHeight, int cloudRange, Matrix4fc modelViewMatrix) {
        return false;
    }
}
