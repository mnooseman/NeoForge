/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;

/// ArrowLooseEvent is fired when a player stops using a bow.
///
/// This event is fired whenever a player stops using a bow in
/// [BowItem#releaseUsing(ItemStack, Level, LivingEntity, int)].
///
/// [#bow] contains the ItemBow ItemStack that was used in this event.
///
/// [#charge] contains the value for how much the player had charged before stopping the shot.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the player does not stop using the bow.
///
/// For crossbows, the charge will always be 1; Set it to -1 in order to prevent firing the arrow.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class ArrowLooseEvent extends PlayerEvent implements ICancellableEvent {
    private final ItemStack bow;
    private final Level level;
    private final boolean hasAmmo;
    private int charge;

    public ArrowLooseEvent(Player player, ItemStack bow, Level level, int charge, boolean hasAmmo) {
        super(player);
        this.bow = bow;
        this.level = level;
        this.charge = charge;
        this.hasAmmo = hasAmmo;
    }

    public ItemStack getBow() {
        return this.bow;
    }

    public Level getLevel() {
        return this.level;
    }

    public boolean hasAmmo() {
        return this.hasAmmo;
    }

    public int getCharge() {
        return this.charge;
    }

    public void setCharge(int charge) {
        this.charge = charge;
    }
}
