/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingDeathEvent is fired when an Entity dies.
///
/// This event is fired whenever an Entity dies in
/// [LivingEntity#die(DamageSource)],
/// [Player#die(DamageSource)], and
/// [ServerPlayer#die(DamageSource)].
///
/// This event is fired via the [CommonHooks#onLivingDeath(LivingEntity, DamageSource)].
///
/// [#source] contains the DamageSource that caused the entity to die.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the Entity does not die.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingDeathEvent extends LivingEvent implements ICancellableEvent {
    private final DamageSource source;

    public LivingDeathEvent(LivingEntity entity, DamageSource source) {
        super(entity);
        this.source = source;
    }

    public DamageSource getSource() {
        return source;
    }
}
