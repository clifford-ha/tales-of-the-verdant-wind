package cliffordha.totvw;

import cliffordha.totvw.data.networking.VWNetworking;
import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.loot.VWLootTables;
import cliffordha.totvw.registry.*;
import cliffordha.totvw.attachment.VWAttachment;
import cliffordha.totvw.world.*;
import cliffordha.totvw.world.tree.VWRootPlacerTypes;

import net.fabricmc.api.ModInitializer;
import terrablender.api.TerraBlenderApi;

public class TalesOfTheVerdantWind implements ModInitializer, TerraBlenderApi {
	public TalesOfTheVerdantWind() {}

	public static boolean IN_DEVELOPMENT = false;

	@Override
	public void onInitialize() {
		TOTVW.sendStat(TOTVW.MOD_NAME_LONG + " (or TOTVW for short) started initializing...");
		VWConfig.loadAndVerify();

		VWItems.register();
		VWBlocks.register();
		VWBlockProperties.register();
		VWFluids.register();

		VWAttachment.register();
		VWEntities.register();
		VWBlockEntityTypes.register();
		VWEnchantments.register();

		VWEffects.register();
		VWPotions.register();
		VWParticles.register();
		VWSounds.register();

		VWRootPlacerTypes.register();
		VWWorldModifications.register();

		VWCommands.register();
		VWLootTables.register();
		VWNetworking.register();
		TOTVW.sendStat(TOTVW.MOD_NAME_LONG + " is up and running!");
	}

	@Override
	public void onTerraBlenderInitialized() {
		VWBiomes.registerBiomes();

		TOTVW.sendClassRegisterLog("[Dependency] TerraBlender");
	}
}