/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.ApiStatus;

/// Fired for registering particle providers at the appropriate time.
///
/// [ParticleType]s must be registered during [RegisterEvent] as usual;
/// this event is only for the [ParticleProvider]s.
///
/// This event is not [cancellable][ICancellableEvent].
///
/// This event is fired on the mod-specific event bus, only on the [logical client][LogicalSide#CLIENT].
public class RegisterParticleProvidersEvent extends Event implements IModBusEvent {
    private final ParticleResources particleResources;

    @ApiStatus.Internal
    public RegisterParticleProvidersEvent(ParticleResources particleResources) {
        this.particleResources = particleResources;
    }

    /// Registers a ParticleProvider for a non-json-based ParticleType.
    /// These particles do not receive a list of texture sprites to use for rendering themselves.
    ///
    /// There must be **no** particle json with an ID matching the ParticleType,
    /// or a redundant texture list error will occur when particle jsons load.
    ///
    /// @param <T>      ParticleOptions used by the ParticleType and ParticleProvider.
    /// @param type     ParticleType to register a ParticleProvider for.
    /// @param provider ParticleProvider function responsible for providing that ParticleType's particles.
    @SuppressWarnings("deprecation")
    public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
        particleResources.register(type, provider);
    }

    /// Registers a ParticleProvider for a json-based ParticleType.
    /// Particle jsons define a list of texture sprites which the particle can use to render itself.
    ///
    /// A particle json with an ID matching the ParticleType **must exist** in the `particles` asset folder,
    /// or a missing texture list error will occur when particle jsons load.
    ///
    /// @param <T>          ParticleOptions used by the ParticleType and SpriteParticleRegistration function.
    /// @param type         ParticleType to register a particle provider for.
    /// @param registration SpriteParticleRegistration function responsible for providing that ParticleType's particles.
    @SuppressWarnings("deprecation")
    public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> registration) {
        particleResources.register(type, registration);
    }
}
