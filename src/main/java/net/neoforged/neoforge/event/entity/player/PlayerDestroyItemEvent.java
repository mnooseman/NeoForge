/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

/// PlayerDestroyItemEvent is fired when a player destroys an item.
///
/// This event is fired whenever a player destroys an item in
/// [MultiPlayerGameMode#destroyBlock(BlockPos)],
/// [MultiPlayerGameMode#useItem(Player, InteractionHand)],
/// [MultiPlayerGameMode#useItemOn(LocalPlayer, InteractionHand, BlockHitResult)] ,
/// [Player#attack(Entity)],
/// `Player#hurtCurrentlyUsedShield(float)`,
/// [Player#interactOn(Entity, InteractionHand)],
/// [CommonHooks#getCraftingRemainder(ItemStack)],
/// [ServerPlayerGameMode#useItem(ServerPlayer, Level, ItemStack, InteractionHand)] ,
/// [ServerPlayerGameMode#useItemOn(ServerPlayer, Level, ItemStack, InteractionHand, BlockHitResult)]
/// and [ServerPlayerGameMode#destroyBlock(BlockPos)].
///
/// [#original] contains the original ItemStack before the item was destroyed.
///
/// (@link #hand) contains the hand that the current item was held in.
///
/// This event is not [ICancellableEvent].
///
/// This event is fired from [EventHooks#onPlayerDestroyItem(Player, ItemStack, InteractionHand)].
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class PlayerDestroyItemEvent extends PlayerEvent {
    private final ItemStack original;
    @Nullable
    private final InteractionHand hand; // May be null if this player destroys the item by any use besides holding it.

    public PlayerDestroyItemEvent(Player player, ItemStack original, @Nullable InteractionHand hand) {
        super(player);
        this.original = original;
        this.hand = hand;
    }

    public ItemStack getOriginal() {
        return this.original;
    }

    @Nullable
    public InteractionHand getHand() {
        return this.hand;
    }
}
