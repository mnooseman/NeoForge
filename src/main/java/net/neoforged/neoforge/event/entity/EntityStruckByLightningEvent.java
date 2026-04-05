/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;

/// EntityStruckByLightningEvent is fired when an Entity is about to be struck by lightening.
///
/// This event is fired whenever an EntityLightningBolt is updated to strike an Entity in
/// [LightningBolt#tick()] via [EventHooks#onEntityStruckByLightning(Entity, LightningBolt)].
///
/// [#lightning] contains the instance of EntityLightningBolt attempting to strike an entity.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the Entity is not struck by the lightening.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class EntityStruckByLightningEvent extends EntityEvent implements ICancellableEvent {
    private final LightningBolt lightning;

    public EntityStruckByLightningEvent(Entity entity, LightningBolt lightning) {
        super(entity);
        this.lightning = lightning;
    }

    public LightningBolt getLightning() {
        return lightning;
    }
}
