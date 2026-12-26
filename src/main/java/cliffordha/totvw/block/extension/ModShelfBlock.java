package cliffordha.totvw.block.extension;

import cliffordha.totvw.block.extension.entity.ModShelfBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class ModShelfBlock extends ShelfBlock {
    public ModShelfBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new ModShelfBlockEntity(worldPosition, blockState);
    }
}
