/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingDrownEvent is fired whenever a living entity can't breathe and its air supply is less than or equal to zero.
///
/// This event is fired via [CommonHooks#onLivingBreathe(LivingEntity, int, int)].
///
/// This event is [ICancellableEvent]. Effects of cancellation are noted in [#setCanceled(boolean)].
///
/// This event does not [have a result][HasResult].
/// This event is fired on [NeoForge#EVENT\_BUS]
public class LivingDrownEvent extends LivingEvent implements ICancellableEvent {
    private boolean isDrowning;
    private float damageAmount;
    private int bubbleCount;

    /// Constructs a new LivingDrownEvent.
    ///
    /// @param entity       The entity that is drowning.
    /// @param isDrowning   If the entity is "actively" drowning, and would take damage.
    /// @param damageAmount The amount of [drowning damage][DamageSources#drown()] the entity would take.
    /// @param bubbleCount  The number of [ParticleTypes#BUBBLE][ParticleTypes#BUBBLE] particles that will be spawned when actively drowning.
    public LivingDrownEvent(LivingEntity entity, boolean isDrowning, float damageAmount, int bubbleCount) {
        super(entity);
        this.isDrowning = isDrowning;
        this.damageAmount = damageAmount;
        this.bubbleCount = bubbleCount;
    }

    /// Constructor which auto-populates with all vanilla values.
    ///
    /// @see #LivingDrownEvent(LivingEntity, boolean, float, boolean)
    public LivingDrownEvent(LivingEntity entity) {
        this(entity, entity.getAirSupply() <= -20, 2.0F, 8);
    }

    /// This method returns true if the entity is "actively" drowning.
    ///
    /// For most entities, this happens when their air supply reaches -20.
    ///
    /// When this is true, the entity will take damage, spawn particles, and reset their air supply to 0.
    ///
    /// @return If the entity is actively drowning.
    public boolean isDrowning() {
        return isDrowning;
    }

    /// Sets if the entity is actively drowning.
    ///
    /// @param isDrowning The new value.
    /// @see #isDrowning()
    public void setDrowning(boolean isDrowning) {
        this.isDrowning = isDrowning;
    }

    /// Gets the amount of [drowning damage][DamageSources#drown()] the entity would take.
    ///
    /// Drowning damage is only inflicted if the entity is [actively drowning][#isDrowning()].
    ///
    /// For vanilla entities, the default amount of damage is 2 (1 heart).
    ///
    /// If the damage amount is less than or equal to zero, [Entity#hurt] will not be called.
    ///
    /// @return The amount of damage that will be dealt to the entity when actively drowning.
    public float getDamageAmount() {
        return damageAmount;
    }

    /// Sets the amount of drowning damage that may be inflicted.
    ///
    /// @param damageAmount The new value.
    /// @see #getDamageAmount()
    public void setDamageAmount(float damageAmount) {
        this.damageAmount = damageAmount;
    }

    /// Gets the number of [ParticleTypes#BUBBLE][ParticleTypes#BUBBLE] particles that would be spawned.
    ///
    /// Bubbles are only spawned if the entity is [actively drowning][#isDrowning()].
    ///
    /// For vanilla entities, the default value is 8 particles.
    ///
    /// @return The number of bubble particles that will spawn when actively drowning.
    public int getBubbleCount() {
        return bubbleCount;
    }

    /// Sets the amount of bubbles that may be spawned.
    ///
    /// @param bubbleCount The new value.
    /// @see #getBubbleCount()
    public void setBubbleCount(int bubbleCount) {
        this.bubbleCount = bubbleCount;
    }

    /// Cancels the drowning event.
    ///
    /// Cancellation is mostly equivalent to [#setDrowning(boolean)] with a value of false.
    ///
    /// However, this also incurs the usual side effects of cancellation.
    @Override
    public void setCanceled(boolean cancel) {
        ICancellableEvent.super.setCanceled(cancel);
    }
}
