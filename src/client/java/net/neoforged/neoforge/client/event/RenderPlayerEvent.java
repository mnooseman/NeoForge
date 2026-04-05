/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired when a player is being rendered.
/// See the two subclasses for listening for before and after rendering.
///
/// @see RenderPlayerEvent.Pre
/// @see RenderPlayerEvent.Post
/// @see AvatarRenderer
public abstract class RenderPlayerEvent<T extends Avatar & ClientAvatarEntity> extends RenderLivingEvent<T, AvatarRenderState, PlayerModel> {
    @ApiStatus.Internal
    protected RenderPlayerEvent(AvatarRenderState renderState, AvatarRenderer<T> renderer, float partialTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        super(renderState, renderer, partialTick, poseStack, submitNodeCollector);
    }

    @Override
    public AvatarRenderer<T> getRenderer() {
        return (AvatarRenderer<T>) super.getRenderer();
    }

    /// Fired **before** the player is rendered.
    /// This can be used for rendering additional effects or suppressing rendering.
    ///
    /// This event is [cancellable][ICancellableEvent].
    /// If this event is cancelled, then the player will not be rendered and the corresponding
    /// [RenderPlayerEvent.Post] will not be fired.
    ///
    /// This event is fired on the [main game event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    public static class Pre<T extends Avatar & ClientAvatarEntity> extends RenderPlayerEvent<T> implements ICancellableEvent {
        @ApiStatus.Internal
        public Pre(AvatarRenderState renderState, AvatarRenderer<T> renderer, float partialTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
            super(renderState, renderer, partialTick, poseStack, submitNodeCollector);
        }
    }

    /// Fired **after** the player is rendered, if the corresponding [RenderPlayerEvent.Pre] is not cancelled.
    ///
    /// This event is not [cancellable][ICancellableEvent].
    ///
    /// This event is fired on the [main game event bus][NeoForge#EVENT\_BUS],
    /// only on the [logical client][LogicalSide#CLIENT].
    public static class Post<T extends Avatar & ClientAvatarEntity> extends RenderPlayerEvent<T> {
        @ApiStatus.Internal
        public Post(AvatarRenderState renderState, AvatarRenderer<T> renderer, float partialTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
            super(renderState, renderer, partialTick, poseStack, submitNodeCollector);
        }
    }
}
