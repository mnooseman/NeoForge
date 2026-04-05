/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.util;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/// A subclass of [SoundType] that uses [Supplier<soundevent>]s.
/// <p>
/// This class allows mod developers to safely create custom <code><jbr-internal-inline>SoundType</jbr-internal-inline></code>s for use in their e.g. [Block].
/// </p><p>
/// The problem with using <code><jbr-internal-inline>SoundType</jbr-internal-inline></code> directly is it requires [SoundEvent] instances directly, because
/// <code><jbr-internal-inline>SoundType</jbr-internal-inline></code>s are required to be present during [Block] creation and registration. However,
/// <code><jbr-internal-inline>SoundEvent</jbr-internal-inline></code> must also be registered.
/// </p><p>
/// A possible solution of initializing <code><jbr-internal-inline>SoundEvent</jbr-internal-inline></code>s first would require static initialization of the
/// <code><jbr-internal-inline>SoundEvent</jbr-internal-inline></code> instances and later registration, which goes against the contract of the registry system and
/// prevents the use of [DeferredRegister] and [DeferredHolder]s.
/// </p><p>
/// This class offers an alternative and preferable solution, by allowing mods to create [SoundType]s using
/// [Supplier]s of [SoundEvent]s instead, which do not require static initialization of <code><jbr-internal-inline>SoundEvent</jbr-internal-inline></code>s
/// and allow the direct use of <code><jbr-internal-inline>RegistryObject</jbr-internal-inline></code>s.
///
/// <jbr-internal-jdoc>@see SoundType</jbr-internal-jdoc></p></soundevent>
public class DeferredSoundType extends SoundType {
    private final Supplier<SoundEvent> breakSound;
    private final Supplier<SoundEvent> stepSound;
    private final Supplier<SoundEvent> placeSound;
    private final Supplier<SoundEvent> hitSound;
    private final Supplier<SoundEvent> fallSound;

    public DeferredSoundType(float volumeIn, float pitchIn, Supplier<SoundEvent> breakSoundIn, Supplier<SoundEvent> stepSoundIn, Supplier<SoundEvent> placeSoundIn, Supplier<SoundEvent> hitSoundIn, Supplier<SoundEvent> fallSoundIn) {
        super(volumeIn, pitchIn, (SoundEvent) null, (SoundEvent) null, (SoundEvent) null, (SoundEvent) null, (SoundEvent) null);
        this.breakSound = breakSoundIn;
        this.stepSound = stepSoundIn;
        this.placeSound = placeSoundIn;
        this.hitSound = hitSoundIn;
        this.fallSound = fallSoundIn;
    }

    @Override
    public SoundEvent getBreakSound() {
        return breakSound.get();
    }

    @Override
    public SoundEvent getStepSound() {
        return stepSound.get();
    }

    @Override
    public SoundEvent getPlaceSound() {
        return placeSound.get();
    }

    @Override
    public SoundEvent getHitSound() {
        return hitSound.get();
    }

    @Override
    public SoundEvent getFallSound() {
        return fallSound.get();
    }
}
