/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.client.event.sound.SoundEvent.SoundSourceEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/// Fired when a _streaming_ sound is being played. A streaming sound is streamed directly from its source
/// (such as a file), and used for sounds of long length which are unsuitable to keep fully loaded in-memory in a buffer
/// (as is done for regular non-streaming sounds), such as background music or music discs.
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
///
/// @see PlayStreamingSourceEvent
public class PlayStreamingSourceEvent extends SoundSourceEvent {
    @ApiStatus.Internal
    public PlayStreamingSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
        super(engine, sound, channel);
    }
}
