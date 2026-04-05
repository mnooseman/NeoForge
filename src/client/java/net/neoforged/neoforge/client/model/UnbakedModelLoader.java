/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

/// A loader for custom [unbaked models][UnbakedModel].
///
/// If you do any caching, you should implement [ResourceManagerReloadListener] and register it with
/// [AddClientReloadListenersEvent].
///
/// @see ModelEvent.RegisterLoaders
/// @see AddClientReloadListenersEvent
public interface UnbakedModelLoader<T extends UnbakedModel> {
    /// Reads an unbaked model from the passed JSON object.
    ///
    /// The [JsonDeserializationContext] argument can be used to deserialize types that the system already understands.
    /// For example, `deserializationContext.deserialize(<sub object>, Transformation.class)` to parse a transformation,
    /// or `deserializationContext.deserialize(<sub object>, UnbakedModel.class)` to parse a nested model.
    /// The set of supported types can be found in the declaration of [CuboidModel#GSON].
    T read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException;
}
