/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event;

import net.minecraft.world.Difficulty;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;

/// DifficultyChangeEvent is fired when difficulty is changing.
///
/// This event is fired via the [CommonHooks#onDifficultyChange(Difficulty, Difficulty)].
///
/// This event is fired on the [NeoForge#EVENT\_BUS].
public class DifficultyChangeEvent extends Event {
    private final Difficulty difficulty;
    private final Difficulty oldDifficulty;

    public DifficultyChangeEvent(Difficulty difficulty, Difficulty oldDifficulty) {
        this.difficulty = difficulty;
        this.oldDifficulty = oldDifficulty;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public Difficulty getOldDifficulty() {
        return oldDifficulty;
    }
}
