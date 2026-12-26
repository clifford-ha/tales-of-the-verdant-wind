package cliffordha.totvw;

import cliffordha.totvw.datagen.*;
import cliffordha.totvw.datagen.villager.VWVillagerTrades;
import cliffordha.totvw.loot.VWBlockLootTableProvider;
import cliffordha.totvw.tag.*;
import cliffordha.totvw.registry.VWEnchantments;
import cliffordha.totvw.world.VWBiomes;
import cliffordha.totvw.worldgen.VWConfiguredFeatures;
import cliffordha.totvw.worldgen.VWPlacedFeatures;
import cliffordha.totvw.worldgen.dimension.VWDimensions;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class TOTVWDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(VWItemTags::new);
		pack.addProvider(VWBlockTags::new);
		pack.addProvider(VWBiomeTags::new);
		pack.addProvider(VWFluidTags::new);
		pack.addProvider(VWEnchantmentTags::new);
		pack.addProvider(VWDamageTypeTags::new);
		pack.addProvider(VWEntityTypeTags::new);
		pack.addProvider(VWVillagerTradeTags::new);

		pack.addProvider(VWModelProvider::new);
		pack.addProvider(VWSoundsProvider::new);
		pack.addProvider(VWLanguageProvider::new);
		pack.addProvider(VWRegistryProvider::new);
		pack.addProvider(VWBlockLootTableProvider::new);
		pack.addProvider(VWRecipeProvider::new);

		pack.addProvider(VWAdvancements::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder builder) {
		builder.add(Registries.ENCHANTMENT, VWEnchantments::bootstrap);
		builder.add(Registries.DAMAGE_TYPE, VWDamageTypes::bootstrap);

		builder.add(Registries.VILLAGER_TRADE, VWVillagerTrades::bootstrap);

		builder.add(Registries.WOLF_VARIANT, VWWolfVariants::bootstrap);

		builder.add(Registries.BIOME, VWBiomes::bootstrap);
		builder.add(Registries.FEATURE, VWConfiguredFeatures::configure);
		builder.add(Registries.PLACED_FEATURE, VWPlacedFeatures::configure);

		builder.add(Registries.LEVEL_STEM, VWDimensions::bootstrapStem);
		builder.add(Registries.DIMENSION_TYPE, VWDimensions::bootstrapType);
	}
}