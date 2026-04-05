/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityEvent;
import org.jspecify.annotations.Nullable;

/// Base class of the events specific to LivingEntities.
///
/// @see LivingEvent.LivingJumpEvent
/// @see LivingEvent.LivingVisibilityEvent
public abstract class LivingEvent extends EntityEvent {
    private final LivingEntity livingEntity;

    public LivingEvent(LivingEntity entity) {
        super(entity);
        livingEntity = entity;
    }

    @Override
    public LivingEntity getEntity() {
        return livingEntity;
    }

    /// LivingJumpEvent is fired when a LivingEntity jumps.
    ///
    /// This event is fired whenever a LivingEntity jumps in
    /// `LivingEntity#jumpFromGround()`, `MagmaCube#jumpFromGround()`,
    /// `Slime#jumpFromGround()`, `Camel#executeRidersJump()`,
    /// and `AbstractHorse#executeRidersJump()`.
    ///
    /// This event is fired via the [CommonHooks#onLivingJump(LivingEntity)].
    ///
    ///   - [#getEntity] contains the entity that caused this event to occur.
    ///
    /// This event is not [cancellable][net.neoforged.bus.api.ICancellableEvent], and is fired on the
    /// [game event bus][NeoForge#EVENT\_BUS].
    public static class LivingJumpEvent extends LivingEvent {
        public LivingJumpEvent(LivingEntity e) {
            super(e);
        }
    }

    /// LivingVisibilityEvent is fired when an LivingEntity's visibility is queried.
    ///
    /// This event is fired whenever `LivingEntity#getVisibilityPercent()` is called.
    ///
    /// This event is fired via the [CommonHooks#getEntityVisibilityMultiplier(LivingEntity, Entity, double)].
    ///
    ///   - [#getEntity] contains the entity that caused this event to occur.
    ///
    /// This event is not [cancellable][net.neoforged.bus.api.ICancellableEvent], and is fired on the
    /// [game event bus][NeoForge#EVENT\_BUS].
    public static class LivingVisibilityEvent extends LivingEvent {
        private double visibilityModifier;
        @Nullable
        private final Entity lookingEntity;

        public LivingVisibilityEvent(LivingEntity livingEntity, @Nullable Entity lookingEntity, double originalMultiplier) {
            super(livingEntity);
            this.visibilityModifier = originalMultiplier;
            this.lookingEntity = lookingEntity;
        }

        /// @param mod Is multiplied with the current modifier
        public void modifyVisibility(double mod) {
            visibilityModifier *= mod;
        }

        /// @return The current modifier
        public double getVisibilityModifier() {
            return visibilityModifier;
        }

        /// @return The entity trying to see this LivingEntity, if available
        @Nullable
        public Entity getLookingEntity() {
            return lookingEntity;
        }
    }
}
