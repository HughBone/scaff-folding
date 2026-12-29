package folding;

import java.util.ArrayList;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
abstract class SupportMixin {
    @Inject(method = "placeBlock", at = @At("HEAD"), cancellable = true)
    private void folding$support(BlockPlaceContext ctx, BlockState state, CallbackInfoReturnable<Boolean> ci) {
        if (!state.is(Blocks.SCAFFOLDING) || state.getValue(ScaffoldingBlock.DISTANCE) != 7) return;
        var player = ctx.getPlayer();
        if (player == null) return;
        ci.setReturnValue(false);
        var level = ctx.getLevel();
        var top = ctx.getClickedPos();
        if (!player.mayBuild() || !level.mayInteract(player, top)) return;

        var originals = new ArrayList<BlockState>();
        var base = top.below();
        while (level.isInWorldBounds(base) && level.getBlockState(base).isAir()) {
            if (!level.mayInteract(player, base)) return;
            originals.add(level.getBlockState(base));
            base = base.below();
        }
        if (!level.isInWorldBounds(base) || !level.getBlockState(base).isFaceSturdy(level, base, Direction.UP)) return;

        // Vanilla consumes the final block in the active hand after placeBlock succeeds.
        var held = ctx.getItemInHand();
        var stacks = new ArrayList<>(player.getInventory().getNonEquipmentItems());
        stacks.add(player.getOffhandItem());
        stacks.removeIf(s -> !ItemStack.isSameItemSameComponents(s, held));
        int cost = player.hasInfiniteMaterials() ? 0 : originals.size();
        if (cost > 0 && stacks.stream().mapToInt(ItemStack::getCount).sum() <= cost) return;

        var column = Blocks.SCAFFOLDING.defaultBlockState()
                .setValue(ScaffoldingBlock.DISTANCE, 0).setValue(ScaffoldingBlock.BOTTOM, false);
        for (int i = originals.size(); i >= 0; i--) {
            var next = i == 0 ? state.setValue(ScaffoldingBlock.DISTANCE, 0)
                    .setValue(ScaffoldingBlock.BOTTOM, false) : column;
            if (!level.setBlock(top.below(i), next, 11)) {
                for (int j = i + 1; j <= originals.size(); j++)
                    level.setBlock(top.below(j), originals.get(j - 1), 11);
                return;
            }
        }
        for (var stack : stacks) {
            if (cost == 0) break;
            int used = Math.min(cost, stack.getCount() - (stack == held ? 1 : 0));
            stack.shrink(used);
            cost -= used;
        }
        ci.setReturnValue(true);
    }
}
