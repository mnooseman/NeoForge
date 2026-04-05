/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.datamaps.builtin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/// Holds all [`data maps`][DataMapType] provided by NeoForge.
///
/// These data maps are usually replacements for vanilla in-code maps, and are optionally
/// synced so that mods can use them on the client side.
public class NeoForgeDataMaps {
    /// The [EntityType][EntityType] data map that replaces [VillagerHostilesSensor#ACCEPTABLE\_DISTANCE\_FROM\_HOSTILES].
    ///
    /// The location of this data map is `neoforge/data_maps/entity_type/acceptable_villager_distances.json`, and the values are objects with 1 field:
    ///
    ///   - `distance`, a float - the acceptable distance between the hostile mob and a villager
    ///
    /// The use of a float as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<EntityType<?>, AcceptableVillagerDistance> ACCEPTABLE_VILLAGER_DISTANCES = DataMapType.builder(id("acceptable_villager_distances"), Registries.ENTITY_TYPE, AcceptableVillagerDistance.CODEC)
            .synced(AcceptableVillagerDistance.DISTANCE_CODEC, false).build();
    /// The [Item][Item] data map that replaces [ComposterBlock#COMPOSTABLES].
    ///
    /// The location of this data map is `neoforge/data_maps/item/compostables.json`, and the values are objects with 1 field:
    ///
    ///   - `chance`, a float between 0 and 1 (inclusive) - the chance that the item will add levels to the composter when composted
    ///
    /// The use of a float as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<Item, Compostable> COMPOSTABLES = DataMapType.builder(
            id("compostables"), Registries.ITEM, Compostable.CODEC).synced(Compostable.CHANCE_CODEC, false).build();

    /// The [Item][Item] data map that replaces [AbstractFurnaceBlockEntity#getFuel()].
    ///
    /// The location of this data map is `neoforge/data_maps/item/furnace_fuels.json`, and the values are objects with 1 field:
    ///
    ///   - `burn_time`, a positive integer - how long the item will burn, in ticks
    ///
    /// The use of a integer as the value is also possible, though discouraged in case more options are added in the future.
    ///
    /// @apiNote Use [net.neoforged.neoforge.common.extensions.IItemExtension#getBurnTime(ItemStack, RecipeType)] for NBT-sensitive burn times. That method takes precedence over the data map.
    /// @implNote This data map will be empty when connected to a Vanilla server.
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(
            id("furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.BURN_TIME_CODEC, false).build();

    /// The [EntityType][EntityType] data map that replaces [MonsterRoomFeature#MOBS].
    ///
    /// The location of this data map is `neoforge/data_maps/entity_type/monster_room_mobs.json`, and the values are objects with 1 field:
    ///
    ///   - `weight`, a positive nonzero integer - the weight of this type that will be used when selecting a type for the spawner.
    ///
    /// The use of an integer as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<EntityType<?>, MonsterRoomMob> MONSTER_ROOM_MOBS = DataMapType.builder(
            id("monster_room_mobs"), Registries.ENTITY_TYPE, MonsterRoomMob.CODEC).synced(MonsterRoomMob.WEIGHT_CODEC, false).build();

    /// The [Block][Block] data map that replaces [WeatheringCopper#NEXT\_BY\_BLOCK].
    ///
    /// The location of this data map is `neoforge/data_maps/block/oxidizables.json`, and the values are objects with 1 field:
    ///
    ///   - `next_oxidation_stage`, a block that the object should convert into once it changes oxidizing states
    ///
    /// The inverted map of this can be found at [DataMapHooks#getInverseOxidizablesMap()]
    public static final DataMapType<Block, Oxidizable> OXIDIZABLES = DataMapType.builder(
            id("oxidizables"), Registries.BLOCK, Oxidizable.CODEC).synced(Oxidizable.OXIDIZABLE_CODEC, false).build();

    /// The [EntityType][EntityType] data map that replaces [Parrot#MOB\_SOUND\_MAP].
    ///
    /// The location of this data map is `neoforge/data_maps/entity_type/parrot_imitations.json`, and the values are objects with 1 field:
    ///
    ///   - `sound`, sound event ID - the sound that the parrot will emit when imitating the mob
    ///
    /// The use of a string as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<EntityType<?>, ParrotImitation> PARROT_IMITATIONS = DataMapType.builder(
            id("parrot_imitations"), Registries.ENTITY_TYPE, ParrotImitation.CODEC).synced(ParrotImitation.SOUND_CODEC, false).build();

    /// The [VillagerProfession][VillagerProfession] data map that replaces [GiveGiftToHero#GIFTS].
    ///
    /// The location of this data map is `neoforge/data_maps/villager_profession/raid_hero_gifts.json`, and the values are objects with 1 field:
    ///
    ///   - `loot_table`, the path to the loot table that the villager gives to the player after a raid finishes
    public static final DataMapType<VillagerProfession, RaidHeroGift> RAID_HERO_GIFTS = DataMapType.builder(
            id("raid_hero_gifts"), Registries.VILLAGER_PROFESSION, RaidHeroGift.CODEC).synced(RaidHeroGift.LOOT_TABLE_CODEC, false).build();

    /// The [Block][Block] data map that replaces [AxeItem#STRIPPABLES].
    ///
    /// The location of this data map is `neoforge/data_maps/block/strippables.json`, and the values are objects with 1 field:
    ///
    ///   - `stripped_block` - the stripped equivalent of the block after being right-clicked on by an axe.
    ///
    /// Note that, upon stripping, all common properties will be copied from the unstripped state to the stripped state.
    /// If you want more advanced behavior, see [IBlockExtension#getToolModifiedState(BlockState, UseOnContext, ItemAbility, boolean)] and [BlockToolModificationEvent].
    public static final DataMapType<Block, Strippable> STRIPPABLES = DataMapType.builder(
            id("strippables"), Registries.BLOCK, Strippable.CODEC).synced(Strippable.STRIPPED_BLOCK_CODEC, false).build();

    /// The [GameEvent][GameEvent] data map that replaces [VibrationSystem#VIBRATION\_FREQUENCY\_FOR\_EVENT].
    ///
    /// The location of this data map is `neoforge/data_maps/game_event/vibration_frequencies.json`, and the values are objects with 1 field:
    ///
    ///   - `frequency`, an integer between `1` and `15` (inclusive) - the vibration frequency of the game event
    ///
    /// The use of an integer as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<GameEvent, VibrationFrequency> VIBRATION_FREQUENCIES = DataMapType.builder(
            id("vibration_frequencies"), Registries.GAME_EVENT, VibrationFrequency.CODEC).synced(VibrationFrequency.FREQUENCY_CODEC, false).build();

    /// The [Biome][Biome] data map that replaces [VillagerType#BY\_BIOME].
    ///
    /// The location of this data map is `neoforge/data_maps/worldgen/biome/villager_types.json`, and the values are objects with 1 field:
    ///
    ///   - `villager_type`, villager type ID - the type of the villagers present in the biome
    ///
    /// The use of a string as the value is also possible, though discouraged in case more options are added in the future.
    public static final DataMapType<Biome, BiomeVillagerType> VILLAGER_TYPES = DataMapType.builder(
            id("villager_types"), Registries.BIOME, BiomeVillagerType.CODEC).synced(BiomeVillagerType.TYPE_CODEC, false).build();

    /// The [Block][Block] data map that replaces [HoneycombItem#WAXABLES].
    ///
    /// The location of this data map is `neoforge/data_maps/block/waxables.json`, and the values are objects with 1 field:
    ///
    ///   - `waxed`, a block that the object should convert into once it is right clicked with a [ItemAbilities#AXE\_WAX\_OFF] ability
    ///
    /// The inverted map of this can be found at [DataMapHooks#INVERSE\_WAXABLES\_DATAMAP]
    public static final DataMapType<Block, Waxable> WAXABLES = DataMapType.builder(
            id("waxables"), Registries.BLOCK, Waxable.CODEC).synced(Waxable.WAXABLE_CODEC, false).build();

    private static Identifier id(final String name) {
        return Identifier.fromNamespaceAndPath(NeoForgeMod.MOD_ID, name);
    }

    @SubscribeEvent
    private static void register(final RegisterDataMapTypesEvent event) {
        event.register(ACCEPTABLE_VILLAGER_DISTANCES);
        event.register(COMPOSTABLES);
        event.register(FURNACE_FUELS);
        event.register(MONSTER_ROOM_MOBS);
        event.register(OXIDIZABLES);
        event.register(PARROT_IMITATIONS);
        event.register(RAID_HERO_GIFTS);
        event.register(STRIPPABLES);
        event.register(VIBRATION_FREQUENCIES);
        event.register(VILLAGER_TYPES);
        event.register(WAXABLES);
    }
}
