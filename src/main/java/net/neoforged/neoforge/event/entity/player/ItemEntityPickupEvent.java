/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

/// Parent class of the two events that fire when a [Player] collides with an [ItemEntity].
///
/// @see ItemEntityPickupEvent.Pre
/// @see ItemEntityPickupEvent.Post
public abstract class ItemEntityPickupEvent extends Event {
    private final Player player;
    private final ItemEntity item;

    public ItemEntityPickupEvent(Player player, ItemEntity item) {
        this.player = player;
        this.item = item;
    }

    /// {@return the player who collided with the item}
    public Player getPlayer() {
        return this.player;
    }

    /// Returns the [ItemEntity] that was collided with.
    ///
    /// Changes to this item entity will impact further processing by the game and other event handlers.
    ///
    /// Modification of the stored stack [ItemEntity#getItem()] is legal, but consumers of this event
    /// must not call [ItemEntity#setItem(ItemStack)], as it will incur undefined behavior.
    public ItemEntity getItemEntity() {
        return item;
    }

    /// This event is fired when a player collides with an [ItemEntity] on the ground.
    /// It can be used to determine if the item may be picked up by the player.
    ///
    /// If the pickup is successful (either by force or by default rules) [ItemEntityPickupEvent.Post] will be fired.
    ///
    /// This event is only fired on the logical server.
    public static class Pre extends ItemEntityPickupEvent {
        private TriState canPickup = TriState.DEFAULT;

        public Pre(Player player, ItemEntity item) {
            super(player, item);
        }

        /// Changes if the player may pickup the item. Setting [TriState#TRUE] or [TriState#FALSE] will allow/deny the pickup respectively.
        ///
        /// The default rules require that [ItemEntity#pickupDelay] is zero, and that [ItemEntity#target] matches (or is null).
        ///
        /// @param state The new pickup state.
        public void setCanPickup(TriState state) {
            this.canPickup = state;
        }

        /// {@return the current pickup state}
        ///
        /// @see #setCanPickup(TriState)
        public TriState canPickup() {
            return this.canPickup;
        }
    }

    /// This event is fired when an [ItemEntity] on the ground has been picked up by the player
    /// and after the item is added to the player's inventory.
    ///
    /// This event only fires if part of the item was picked up by the player.
    ///
    /// If the [remaining item stack][ItemEntity#getItem()] is empty, the item entity will be discarded.
    ///
    /// This event is only fired on the logical server.
    public static class Post extends ItemEntityPickupEvent {
        private final ItemStack originalStack;

        public Post(Player player, ItemEntity item, ItemStack originalStack) {
            super(player, item);
            this.originalStack = originalStack;
        }

        /// Returns a copy of the original stack, before it was added to the player's inventory.
        /// Changes to this item stack have no effect on any further processing.
        public ItemStack getOriginalStack() {
            return this.originalStack.copy();
        }

        /// Returns a live reference to the remaining stack held by the [ItemEntity].
        public ItemStack getCurrentStack() {
            return this.getItemEntity().getItem();
        }
    }
}
