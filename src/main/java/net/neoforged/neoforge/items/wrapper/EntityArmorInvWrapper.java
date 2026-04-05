/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.item.LivingEntityEquipmentWrapper;

/// Exposes the armor inventory of an [LivingEntity] as an [IItemHandler] using [LivingEntity#getItemBySlot(EquipmentSlot)] and
/// [LivingEntity#setItemSlot(EquipmentSlot, ItemStack)].
///
/// @deprecated Use [LivingEntityEquipmentWrapper] instead, with the [EquipmentSlot.Type#HUMANOID\_ARMOR] equipment type.
@Deprecated(since = "1.21.9", forRemoval = true)
public class EntityArmorInvWrapper extends EntityEquipmentInvWrapper {
    public EntityArmorInvWrapper(final LivingEntity entity) {
        super(entity, EquipmentSlot.Type.HUMANOID_ARMOR);
    }
}
