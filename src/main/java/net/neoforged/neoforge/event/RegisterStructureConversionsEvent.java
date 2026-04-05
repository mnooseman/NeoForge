/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event;

import com.google.common.base.Preconditions;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.fixes.StructuresBecomeConfiguredFix;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/// Fired for registering structure conversions for pre-1.18.2 worlds. This is used by [StructuresBecomeConfiguredFix]
/// for converting old structure IDs in pre-1.18.2 worlds to their new equivalents, which can be differentiated per biome.
///
/// By default, structures whose old ID has a namespace which is not equal to {@value Identifier#DEFAULT\_NAMESPACE}
/// will be assumed to belong to a modded structure and will be used as the new ID. Mods may choose to register structure
/// conversions for their structures, if they wish to override this default behavior.
///
/// This event will only fire if [StructuresBecomeConfiguredFix] is used, as a result of converting a
/// pre-1.18.2 world to the current version.
///
/// This event is not [cancelable][ICancellableEvent], and does not [have a result][HasResult].
///
/// This event is fired on the [main Forge event bus][NeoForge#EVENT\_BUS],
/// only on the [logical server][net.neoforged.fml.LogicalSide#SERVER].
///
/// @see StructuresBecomeConfiguredFix
/// @see #register(String, StructuresBecomeConfiguredFix.Conversion)
public class RegisterStructureConversionsEvent extends Event {
    private final Map<String, StructuresBecomeConfiguredFix.Conversion> map;

    /// @hidden For internal use only.
    public RegisterStructureConversionsEvent(Map<String, StructuresBecomeConfiguredFix.Conversion> map) {
        this.map = map;
    }

    /// Registers a conversion for a structure.
    ///
    /// A structure conversion can be of two kinds:
    ///
    ///   - A _trivial_ conversion, created using [StructuresBecomeConfiguredFix.Conversion#trivial(String)],
    ///     contains only the new structure ID and simply converts all mentions of the old structure ID to the new
    ///     structure ID.
    ///   - A _biome-mapped_ conversion, created using
    ///     [StructuresBecomeConfiguredFix.Conversion#biomeMapped(Map, String)], contains a fallback structure ID, and a
    ///     biome-specific conversion map. Each entry in the map is composed of a list of biome IDs and the new structure
    ///     ID.
    ///
    ///     If a structure is in a biome which exists in the map, the
    ///     structure ID in the corresponding entry is used as the new structure ID. If there is no such biome found,
    ///     the new structure ID will be the fallback structure ID.
    ///
    ///     For example, the following registers a biome-mapped conversion for `exampleStructure` with the
    ///     following logic:
    ///
    ///       - If the structure is within either a `minecraft:desert` or a `minecraft:jungle` biome,
    ///         it is mapped to `examplemod:deserted_structure`.
    ///       - If the structure is within a `minecraft:ocean` biome, it is mapped to
    ///         `examplemod:flooded_structure`.
    ///       - Otherwise, the structure is mapped to `examplemod:structure`.
    /// ```
    /// event.register("exampleStructure", StructuresBecomeConfiguredFix.Conversion.biomeMapped(Map.of(
    ///         List.of("minecraft:desert", "minecraft:jungle"), "examplemod:deserted_structure",
    ///         List.of("minecraft:ocean"), "examplemod:flooded_structure"), "examplemod:structure"));
    /// ```
    ///
    /// @param oldStructureID the old structure ID, in all lowercase
    /// @param conversion     the conversion data
    /// @throws NullPointerException     if the old structure ID, the conversion data, or the fallback structure ID in
    ///                                  the conversion data is null
    /// @throws IllegalArgumentException if the old structure ID is not in full lowercase, or if a conversion for that
    ///                                  structure ID has already been registered previously
    public void register(String oldStructureID, StructuresBecomeConfiguredFix.Conversion conversion) {
        Preconditions.checkNotNull(oldStructureID, "Original structure ID must not be null");
        Preconditions.checkArgument(oldStructureID.toLowerCase(Locale.ROOT).equals(oldStructureID),
                "Original structure ID should be in all lowercase");
        Preconditions.checkNotNull(conversion, "Structure conversion must not be null");
        Preconditions.checkNotNull(conversion.fallback(), "Fallback structure ID in structure conversion must not be null");
        if (map.putIfAbsent(oldStructureID.toLowerCase(Locale.ROOT), conversion) != null) {
            throw new IllegalArgumentException("Conversion has already been registered for structure " + oldStructureID);
        }
    }
}
