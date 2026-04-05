/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.level;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

/// This event is fired whenever a chunk has a watch-related action.
///
/// The [player][#getPlayer()]'s level may not be the same as the [level of the chunk][#getLevel()]
/// when the player is teleporting to another dimension.
///
/// This event is not [cancellable][ICancellableEvent] and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
/// only on the [logical server][LogicalSide#SERVER].
public abstract class ChunkWatchEvent extends Event {
    private final ServerLevel level;
    private final ServerPlayer player;
    private final ChunkPos pos;

    public ChunkWatchEvent(ServerPlayer player, ChunkPos pos, ServerLevel level) {
        this.player = player;
        this.pos = pos;
        this.level = level;
    }

    /// {@return the server player involved with the watch action}
    public ServerPlayer getPlayer() {
        return this.player;
    }

    /// {@return the chunk position this watch event is affecting}
    public ChunkPos getPos() {
        return this.pos;
    }

    /// {@return the server level containing the chunk}
    public ServerLevel getLevel() {
        return this.level;
    }

    /// This event is fired whenever a [ServerPlayer] begins watching a chunk and the chunk is queued up for
    /// sending to the client (see [net.minecraft.server.level.ChunkMap#markChunkPendingToSend(ServerPlayer, LevelChunk)]).
    ///
    /// This event must NOT be used to send additional chunk-related data to the client as the client will not be aware
    /// of the chunk yet when this event fires. [ChunkWatchEvent.Sent] should be used for this purpose instead
    ///
    /// This event is not [cancellable][ICancellableEvent] and does not [have a result][HasResult].
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
    /// only on the [logical server][LogicalSide#SERVER].
    public static class Watch extends ChunkWatchEvent {
        private final LevelChunk chunk;

        public Watch(ServerPlayer player, LevelChunk chunk, ServerLevel level) {
            super(player, chunk.getPos(), level);
            this.chunk = chunk;
        }

        public LevelChunk getChunk() {
            return this.chunk;
        }
    }

    /// This event is fired whenever a chunk being watched by a [ServerPlayer] is transmitted to their client
    /// (see [net.minecraft.server.network.PlayerChunkSender#sendNextChunks(ServerPlayer)]).
    ///
    /// This event may be used to send additional chunk-related data to the client.
    ///
    /// This event is not [cancellable][ICancellableEvent] and does not [have a result][HasResult].
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
    /// only on the [logical server][LogicalSide#SERVER].
    public static class Sent extends ChunkWatchEvent {
        private final LevelChunk chunk;

        public Sent(ServerPlayer player, LevelChunk chunk, ServerLevel level) {
            super(player, chunk.getPos(), level);
            this.chunk = chunk;
        }

        public LevelChunk getChunk() {
            return this.chunk;
        }
    }

    /// This event is fired whenever a [ServerPlayer] stops watching a chunk. The chunk this event fires for
    /// may never have actually been known to the client if the chunk goes out of range before being sent due to
    /// slow pacing of chunk sync on slow connections or to slow clients.
    ///
    /// This event is fired when a chunk is removed from the watched chunks of an [ServerPlayer]
    /// in [net.minecraft.server.level.ChunkMap#dropChunk(ServerPlayer, ChunkPos)].
    ///
    /// This event is not [cancellable][ICancellableEvent] and does not [have a result][HasResult].
    ///
    /// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS]
    /// only on the [logical server][LogicalSide#SERVER].
    public static class UnWatch extends ChunkWatchEvent {
        public UnWatch(ServerPlayer player, ChunkPos pos, ServerLevel level) {
            super(player, pos, level);
        }
    }
}
