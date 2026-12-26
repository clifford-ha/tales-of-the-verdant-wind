package cliffordha.totvw.datagen;

import cliffordha.totvw.registry.VWItems;
import cliffordha.totvw.registry.VWPotions;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBrewingProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

public class VWPotionBrewingBuilder extends FabricBrewingProvider {
    public VWPotionBrewingBuilder(RecipeOutput output) {
        super(output);
    }

    @Override
    protected void buildMixes() {
        buildMix(Potions.POISON, Items.WITHER_ROSE, VWPotions.BALEFUL_STRENGTH_POTION);
        buildMix(Potions.STRENGTH, VWItems.VERIXIUM_POWDER, VWPotions.MIGHT_AMPLIFIER_POTION);
        buildMix(Potions.WIND_CHARGED, VWItems.VERIXIUM_POWDER, VWPotions.SACRED_VERDANT_POTION);
    }
}
