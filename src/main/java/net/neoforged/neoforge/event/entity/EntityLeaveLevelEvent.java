/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelCallback;
import net.neoforged.neoforge.common.NeoForge;

/// This event is fired whenever an [Entity] leaves a [Level].
/// This event is fired whenever an entity is removed from the level in [LevelCallback#onTrackingEnd(Object)].
///
/// This event is not [cancellable][ICancellableEvent] and does not [have a result][net.neoforged.bus.api.Event.HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
/// on both logical sides.
public class EntityLeaveLevelEvent extends EntityEvent {
    private final Level level;

    public EntityLeaveLevelEvent(Entity entity, Level level) {
        super(entity);
        this.level = level;
    }

    /// {@return the level the entity is set to leave}
    public Level getLevel() {
        return level;
    }
}
