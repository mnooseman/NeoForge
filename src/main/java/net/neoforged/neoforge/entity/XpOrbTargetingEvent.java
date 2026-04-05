/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.entity;

import java.util.Optional;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.jspecify.annotations.Nullable;

/// Event to determine which player an XP Orb should follow.
///
/// This is fired once a second when an XP Orbit find itself without a player to move toward.
///
/// The default (nearest player within [#getScanDistance()]) can be overridden with
/// either a new (Fake)Player or null to cancel the attraction.
///
/// Note that providing a player that is more than 8 blocks away does work, but it will
/// cause this event to be fired again after 20 ticks.
///
/// See also: [PlayerXpEvent.PickupXp] for cancelling the pickup.
///
/// This event is fired on both server and client on the [NeoForge#EVENT\_BUS].
public class XpOrbTargetingEvent extends Event {
    private final ExperienceOrb xpOrb;
    private final double scanDistance;
    @Nullable
    private Optional<Player> followingPlayer = null;

    // Not internal, modded XP Orbs may call this.
    public XpOrbTargetingEvent(ExperienceOrb xpOrb, double scanDistance) {
        this.xpOrb = xpOrb;
        this.scanDistance = scanDistance;
    }

    /// The result of the event.
    public @Nullable Player getFollowingPlayer() {
        return followingPlayer != null ? followingPlayer.orElse(null) : xpOrb.level().getNearestPlayer(xpOrb, scanDistance);
    }

    /// Sets a new result. Can be null to cancel the default search.
    public void setFollowingPlayer(@Nullable Player newFollowingPlayer) {
        this.followingPlayer = Optional.ofNullable(newFollowingPlayer);
    }

    /// The [ExperienceOrb] that's looking for a player to follow.
    ///
    /// You can get the [Level] from this.
    public ExperienceOrb getXpOrb() {
        return xpOrb;
    }

    /// The maximum distance to scan for players. This is 8 for vanilla orbs.
    public double getScanDistance() {
        return scanDistance;
    }
}
