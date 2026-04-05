/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import org.joml.Matrix4fc;

/// A custom skybox renderer that can be registered using [RegisterCustomEnvironmentEffectRendererEvent#registerSkyboxRenderer]
/// and used with [net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes#CUSTOM\_SKYBOX].
///
/// Custom render state needed for the various render methods must be extracted via [ExtractLevelRenderStateEvent]
/// and stored in the provided [LevelRenderState].
///
/// @see RegisterCustomEnvironmentEffectRendererEvent#registerSkyboxRenderer
/// @see net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes#CUSTOM\_SKYBOX
public interface CustomSkyboxRenderer {
    /// Renders the sky of this dimension.
    ///
    /// @return true to prevent vanilla sky rendering
    default boolean renderSky(LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix, Runnable setupFog) {
        return false;
    }
}
