/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import java.util.Collection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// LivingDropsEvent is fired when an Entity's death causes dropped items to appear.
///
/// This event is fired whenever an Entity dies and drops items in
/// [LivingEntity#die(DamageSource)].
///
/// This event is fired via the [CommonHooks#onLivingDrops(LivingEntity, DamageSource, Collection, int, boolean)] .
///
/// [#source] contains the DamageSource that caused the drop to occur.
///
/// [#drops] contains the ArrayList of EntityItems that will be dropped.
///
/// [#lootingLevel] contains the amount of loot that will be dropped.
///
/// [#recentlyHit] determines whether the Entity doing the drop has recently been damaged.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the Entity does not drop anything.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingDropsEvent extends LivingEvent implements ICancellableEvent {
    private final DamageSource source;
    private final Collection<ItemEntity> drops;
    private final boolean recentlyHit;

    public LivingDropsEvent(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, boolean recentlyHit) {
        super(entity);
        this.source = source;
        this.drops = drops;
        this.recentlyHit = recentlyHit;
    }

    public DamageSource getSource() {
        return source;
    }

    public Collection<ItemEntity> getDrops() {
        return drops;
    }

    public boolean isRecentlyHit() {
        return recentlyHit;
    }
}
