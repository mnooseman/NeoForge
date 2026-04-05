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

/// Fired when a _non-streaming_ sound is being played. A non-streaming sound is loaded fully into memory
/// in a buffer before being played, and used for most sounds of short length such as sound effects for clicking
/// buttons.
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
///
/// @see PlayStreamingSourceEvent
public class PlaySoundSourceEvent extends SoundSourceEvent {
    @ApiStatus.Internal
    public PlaySoundSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
        super(engine, sound, channel);
    }
}
