package cliffordha.totvw.tag;

import cliffordha.totvw.TOTVW;
import cliffordha.totvw.world.VWBiomes;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

import static cliffordha.totvw.tag.TagHelpers.biome;

public class VWBiomeTags extends FabricTagsProvider<Biome> {
    public VWBiomeTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, Registries.BIOME, registryLookupFuture);
    }

    public static final TagKey<Biome> IS_VERDANT_BIOMES = create("is_verdant_biomes");
    public static final TagKey<Biome> IS_VERDANT_MOUNTAINS = create("is_verdant_mountains");
    public static final TagKey<Biome> IS_VERDANT_FOREST = create("is_verdant_forest");
    public static final TagKey<Biome> HAS_VERDANT_FOREST_VILLAGE = create("has_verdant_forest_village");
    public static final TagKey<Biome> HAS_VERDANT_MOUNTAINS_VILLAGE = create("has_verdant_mountains_village");
    public static final TagKey<Biome> FOREST_WHERE_WOLVES_HOWL = create("forest_where_wolves_howl");
    public static final TagKey<Biome> AFFECTED_BY_THE_WAKING_FOG = create("affected_by_the_waking_fog");

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        getOrCreateRawBuilder(AFFECTED_BY_THE_WAKING_FOG)
                .add(biome(VWBiomes.VERDANT_FOREST))
                .add(biome(Biomes.DARK_FOREST))
                .addOptionalTag(BiomeTags.IS_TAIGA.location());

        getOrCreateRawBuilder(IS_VERDANT_BIOMES)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS))
                .add(biome(VWBiomes.VERDANT_FOREST));

        getOrCreateRawBuilder(FOREST_WHERE_WOLVES_HOWL)
                .addTag(IS_VERDANT_BIOMES.location())
                .add(biome(Biomes.FOREST))
                .add(biome(Biomes.FLOWER_FOREST))
                .add(biome(Biomes.DARK_FOREST));

        getOrCreateRawBuilder(IS_VERDANT_MOUNTAINS)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS));

        getOrCreateRawBuilder(IS_VERDANT_FOREST)
                .add(biome(VWBiomes.VERDANT_FOREST));

        getOrCreateRawBuilder(HAS_VERDANT_FOREST_VILLAGE)
                .addTag(IS_VERDANT_FOREST.location());

        getOrCreateRawBuilder(HAS_VERDANT_MOUNTAINS_VILLAGE)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS));

        getOrCreateRawBuilder(BiomeTags.IS_MOUNTAIN)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS));

        getOrCreateRawBuilder(BiomeTags.HAS_ANCIENT_CITY)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS));

        getOrCreateRawBuilder(BiomeTags.HAS_BURIED_TREASURE)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.HAS_JUNGLE_TEMPLE)
                .add(biome(VWBiomes.VERDANT_FOREST));

        getOrCreateRawBuilder(BiomeTags.HAS_MINESHAFT)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.HAS_PILLAGER_OUTPOST)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.HAS_RUINED_PORTAL_MOUNTAIN)
                .add(biome(VWBiomes.VERDANT_MOUNTAINS));

        getOrCreateRawBuilder(BiomeTags.HAS_RUINED_PORTAL_JUNGLE)
                .add(biome(VWBiomes.VERDANT_FOREST));

        getOrCreateRawBuilder(BiomeTags.HAS_STRONGHOLD)
                .addTag(IS_VERDANT_BIOMES.location());
        
        getOrCreateRawBuilder(BiomeTags.IS_DEEP_OCEAN)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.HAS_SWAMP_HUT)
                .add(biome(VWBiomes.VERDANT_FOREST));

        getOrCreateRawBuilder(BiomeTags.HAS_TRIAL_CHAMBERS)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.SPAWNS_COLD_VARIANT_FROGS)
                .addTag(IS_VERDANT_BIOMES.location());

        getOrCreateRawBuilder(BiomeTags.HAS_ABANDONED_CAMP_SNOWY_TAIGA)
                .addTag(IS_VERDANT_BIOMES.location());

    }

    private static TagKey<Biome> create(String name) {
        return TagKey.create(Registries.BIOME, TOTVW.registerID(name)); }
}
