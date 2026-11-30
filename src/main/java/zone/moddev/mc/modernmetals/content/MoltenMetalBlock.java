package zone.moddev.mc.modernmetals.content;

import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class MoltenMetalBlock extends FlowingFluidBlock {
    public MoltenMetalBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        super.entityInside(state, world, pos, entity);
        if (!world.isClientSide && entity instanceof LivingEntity && !entity.fireImmune()
                && !entity.isInLava()
                && entity.getBoundingBox().minY < pos.getY() + state.getFluidState().getHeight(world, pos)) {
            entity.hurt(DamageSource.LAVA, 4.0F);
            entity.setSecondsOnFire(15);
        }
    }
}
