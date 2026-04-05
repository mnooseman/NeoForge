/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired before the player's arm is rendered in first person. This is a more targeted version of [RenderHandEvent],
/// and can be used to replace the rendering of the player's arm, such as for rendering armor on the arm or outright
/// replacing the arm with armor.
///
/// This event is [cancellable][ICancellableEvent], and does not [have a result][HasResult].
/// If this event is cancelled, then the arm will not be rendered.
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
public class RenderArmEvent extends Event implements ICancellableEvent {
    private final PoseStack poseStack;
    private final SubmitNodeCollector submitNodeCollector;
    private final int packedLight;
    private final AbstractClientPlayer player;
    private final HumanoidArm arm;

    @ApiStatus.Internal
    public RenderArmEvent(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, AbstractClientPlayer player, HumanoidArm arm) {
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
        this.packedLight = packedLight;
        this.player = player;
        this.arm = arm;
    }

    /// {@return the arm being rendered}
    public HumanoidArm getArm() {
        return arm;
    }

    /// {@return the pose stack used for rendering}
    public PoseStack getPoseStack() {
        return poseStack;
    }

    /// {@return the submit node collector}
    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    /// {@return the amount of packed (sky and block) light for rendering}
    ///
    /// @see net.minecraft.util.LightCoordsUtil
    public int getPackedLight() {
        return packedLight;
    }

    /// {@return the client player that is having their arm rendered} In general, this will be the same as
    /// [net.minecraft.client.Minecraft#player].
    public AbstractClientPlayer getPlayer() {
        return player;
    }
}
