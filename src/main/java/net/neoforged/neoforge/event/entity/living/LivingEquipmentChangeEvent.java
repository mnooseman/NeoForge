/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;

/// [LivingEquipmentChangeEvent] is fired when the Equipment of a Entity changes.
///
/// This event is fired whenever changes in Equipment are detected in [LivingEntity#tick()].
///
/// This also includes entities joining the World, as well as being cloned.
///
/// This event is fired on server-side only.
///
/// [#slot] contains the affected [EquipmentSlot].
///
/// [#from] contains the [ItemStack] that was equipped previously.
///
/// [#to] contains the [ItemStack] that is equipped now.
///
/// This event is not [ICancellableEvent].
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class LivingEquipmentChangeEvent extends LivingEvent {
    private final EquipmentSlot slot;
    private final ItemStack from;
    private final ItemStack to;

    public LivingEquipmentChangeEvent(LivingEntity entity, EquipmentSlot slot, ItemStack from, ItemStack to) {
        super(entity);
        this.slot = slot;
        this.from = from;
        this.to = to;
    }

    public EquipmentSlot getSlot() {
        return this.slot;
    }

    public ItemStack getFrom() {
        return this.from;
    }

    public ItemStack getTo() {
        return this.to;
    }
}
