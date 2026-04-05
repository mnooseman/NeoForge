/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class GrindstoneEvent extends Event {
    private final ItemStack top;
    private final ItemStack bottom;
    private int xp;

    protected GrindstoneEvent(ItemStack top, ItemStack bottom, int xp) {
        this.top = top;
        this.bottom = bottom;
        this.xp = xp;
    }

    /// @return The item in the top input grindstone slot.
    public ItemStack getTopItem() {
        return top;
    }

    /// @return The item in the bottom input grindstone slot.
    public ItemStack getBottomItem() {
        return bottom;
    }

    /// This is the experience amount determined by the event. It will be `-1` unless [#setXp(int)] is called.
    ///
    /// @return The experience amount given to the player.
    public int getXp() {
        return xp;
    }

    /// Sets the experience amount.
    ///
    /// @param xp The experience amount given to the player.
    public void setXp(int xp) {
        this.xp = xp;
    }

    /// This event is [ICancellableEvent]
    ///
    /// [OnPlaceItem] is fired when the inputs to a grindstone are changed.
    ///
    /// The following rules apply:
    ///
    ///   - If the event is canceled, vanilla behavior will not run, and the output will be [empty][ItemStack#EMPTY].
    ///   - If the event is not canceled
    ///       - and the output is empty, the output will be determined by vanilla.
    ///       - and the output is not empty, the output will be set, without running vanilla behavior.
    ///   - Vanilla XP calculation logic will be used unless all of the following criterias are met:
    ///       - the amount of experience is greater than or equal to `0`;
    ///       - the event is not [canceled][#isCanceled()];
    ///       - the [output][#getOutput()] is not empty.
    public static class OnPlaceItem extends GrindstoneEvent implements ICancellableEvent {
        private ItemStack output;

        public OnPlaceItem(ItemStack top, ItemStack bottom, int xp) {
            super(top, bottom, xp);
            this.output = ItemStack.EMPTY;
        }

        /// This is the output as determined by the event, not by the vanilla behavior between these two items.
        ///
        /// If you are the first receiver of this event, it is guaranteed to be empty.
        ///
        /// It will only be non-empty if changed by an event handler.
        ///
        /// If this event is cancelled, this output stack is discarded.
        ///
        /// @return The item to set in the output grindstone slot.
        public ItemStack getOutput() {
            return output;
        }

        /// Sets the output slot to a specific itemstack.
        ///
        /// @param output The stack to change the output to.
        public void setOutput(ItemStack output) {
            this.output = output;
        }
    }

    /// This event is [ICancellableEvent]
    ///
    /// [OnTakeItem] is fired when the output in a grindstone are is taken.
    ///
    /// It is called from [GrindstoneMenu#GrindstoneMenu(int, Inventory)].
    ///
    /// If the event is canceled, vanilla behavior will not run, and no inputs will be consumed.
    ///
    /// if the amount of experience is larger than or equal 0, the vanilla behavior for calculating experience will not run.
    public static class OnTakeItem extends GrindstoneEvent implements ICancellableEvent {
        private ItemStack newTop = ItemStack.EMPTY;
        private ItemStack newBottom = ItemStack.EMPTY;

        private final ContainerLevelAccess access;
        private final Player player;

        public OnTakeItem(ContainerLevelAccess access, Player player, ItemStack top, ItemStack bottom, int xp) {
            super(top, bottom, xp);
            this.access = access;
            this.player = player;
        }

        /// {@return the item in that will be in the top input grindstone slot after the event}
        public ItemStack getNewTopItem() {
            return newTop;
        }

        /// {@return the item in that will be in the bottom input grindstone slot after the event}
        public ItemStack getNewBottomItem() {
            return newBottom;
        }

        /// Sets the itemstack in the top slot.
        ///
        /// @param newTop
        public void setNewTopItem(ItemStack newTop) {
            this.newTop = newTop;
        }

        /// Sets the itemstack in the bottom slot.
        ///
        /// @param newBottom
        public void setNewBottomItem(ItemStack newBottom) {
            this.newBottom = newBottom;
        }

        /// This is the experience amount that will be returned by the event.
        ///
        /// @return The experience amount given to the player.
        public int getXp() {
            return super.getXp();
        }

        /// {@return an accessor for the grindstone's level and position}
        public ContainerLevelAccess getContainerAccess() {
            return this.access;
        }

        /// {@return the player currently using the grindstone}
        public Player getPlayer() {
            return this.player;
        }
    }
}
