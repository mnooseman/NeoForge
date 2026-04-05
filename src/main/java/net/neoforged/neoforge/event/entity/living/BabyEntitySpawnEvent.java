/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/// BabyEntitySpawnEvent is fired just before a baby entity is about to be spawned.
///
/// Parents will have disengaged their relationship. [ICancellableEvent]
///
/// It is possible to change the child completely by using [#setChild(AgeableMob)]
///
/// This event is fired from [Animal#spawnChildFromBreeding(ServerLevel, Animal)] and
/// [Fox#spawnChildFromBreeding(ServerLevel, Animal)]
///
/// [#parentA] contains the initiating parent entity.
///
/// [#parentB] contains the secondary parent entity.
///
/// [#causedByPlayer] contains the player responsible for the breading (if applicable).
///
/// [#child] contains the child that will be spawned.
///
/// This event is [ICancellableEvent].
///
/// If this event is canceled, the child Entity is not added to the world, and the parents
///
/// will no longer attempt to mate.
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class BabyEntitySpawnEvent extends net.neoforged.bus.api.Event implements ICancellableEvent {
    private final Mob parentA;
    private final Mob parentB;
    private final Player causedByPlayer;
    private AgeableMob child;

    public BabyEntitySpawnEvent(Mob parentA, Mob parentB, @Nullable AgeableMob proposedChild) {
        //causedByPlayer calculated here to simplify the patch.
        Player causedByPlayer = null;
        if (parentA instanceof Animal) {
            causedByPlayer = ((Animal) parentA).getLoveCause();
        }

        if (causedByPlayer == null && parentB instanceof Animal) {
            causedByPlayer = ((Animal) parentB).getLoveCause();
        }

        this.parentA = parentA;
        this.parentB = parentB;
        this.causedByPlayer = causedByPlayer;
        this.child = proposedChild;
    }

    public Mob getParentA() {
        return parentA;
    }

    public Mob getParentB() {
        return parentB;
    }

    @Nullable
    public Player getCausedByPlayer() {
        return causedByPlayer;
    }

    @Nullable
    public AgeableMob getChild() {
        return child;
    }

    public void setChild(AgeableMob proposedChild) {
        child = proposedChild;
    }
}
