/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/// This event is fired whenever an [Entity] joins a [Level].
/// This event is fired whenever an entity is added to a level in [Level#addFreshEntity(Entity)]
/// and `PersistentEntitySectionManager#addNewEntity(Entity, boolean)`.
///
/// **Note:** This event may be called before the underlying [LevelChunk] is promoted to [ChunkStatus#FULL].
/// You will cause chunk loading deadlocks if you do not delay your world interactions.
///
/// This event is [cancellable][ICancellableEvent] and does not [have a result][HasResult].
/// If the event is canceled, the entity will not be added to the level.
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
/// on both logical sides.
public class EntityJoinLevelEvent extends EntityEvent implements ICancellableEvent {
    private final Level level;
    private final boolean loadedFromDisk;

    public EntityJoinLevelEvent(Entity entity, Level level) {
        this(entity, level, false);
    }

    public EntityJoinLevelEvent(Entity entity, Level level, boolean loadedFromDisk) {
        super(entity);
        this.level = level;
        this.loadedFromDisk = loadedFromDisk;
    }

    /// {@return the level that the entity is set to join}
    public Level getLevel() {
        return level;
    }

    /// @return `true` if the entity was loaded from disk, `false` otherwise.
    ///         On the [logical client][LogicalSide#CLIENT], this will always return `false`.
    public boolean loadedFromDisk() {
        return loadedFromDisk;
    }
}
