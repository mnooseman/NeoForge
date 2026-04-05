/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired when a player trades with an [AbstractVillager].
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][Event.HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical server][LogicalSide#SERVER].
public class TradeWithVillagerEvent extends PlayerEvent {
    private final MerchantOffer offer;
    private final AbstractVillager abstractVillager;

    @ApiStatus.Internal
    public TradeWithVillagerEvent(Player player, MerchantOffer offer, AbstractVillager abstractVillager) {
        super(player);
        this.offer = offer;
        this.abstractVillager = abstractVillager;
    }

    /// {@return the {@link MerchantOffer} selected by the player to trade with}
    public MerchantOffer getMerchantOffer() {
        return offer;
    }

    /// {@return the villager the player traded with}
    public AbstractVillager getAbstractVillager() {
        return abstractVillager;
    }
}
