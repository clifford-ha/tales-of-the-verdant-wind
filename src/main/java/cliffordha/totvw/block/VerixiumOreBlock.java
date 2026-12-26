package cliffordha.totvw.block;

import cliffordha.totvw.registry.VWParticles;
import cliffordha.totvw.util.EffectManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class VerixiumOreBlock extends Block {
    public VerixiumOreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            EffectManager.sendParticles(VWParticles.BENEDICTION_TRIGGER, level, pos, 8, 0.5, level.getRandom().nextDouble());
        }
        super.destroy(level, pos, state);
    }
}
