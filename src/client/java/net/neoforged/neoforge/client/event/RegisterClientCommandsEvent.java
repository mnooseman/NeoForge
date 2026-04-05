/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.ApiStatus;

/// Fired to allow mods to register client commands.
///
/// Some command arguments behave differently for the client commands dispatcher:
///
///   - [IdentifierArgument#getAdvancement(com.mojang.brigadier.context.CommandContext, String)] only returns
///     advancements that are shown on the advancements screen.
///   - [ObjectiveArgument#getObjective(com.mojang.brigadier.context.CommandContext, String)] only returns
///     objectives that are displayed to the player.
///
/// This event is not [cancellable][ICancellableEvent], and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical client][LogicalSide#CLIENT].
///
/// @see RegisterCommandsEvent
public class RegisterClientCommandsEvent extends Event {
    private final CommandDispatcher<CommandSourceStack> dispatcher;
    private final CommandBuildContext context;

    @ApiStatus.Internal
    public RegisterClientCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        this.dispatcher = dispatcher;
        this.context = context;
    }

    /// {@return the command dispatcher for registering commands to be executed on the client}
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }

    /// {@return the context to build the commands for}
    public CommandBuildContext getBuildContext() {
        return context;
    }
}
