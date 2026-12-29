package folding;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class PulleyMixin {
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void folding$lift(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        var keys = player.input.keyPresses;
        if (!keys.sprint() || keys.shift() || player.isPassenger() || player.getAbilities().flying
                || !player.getInBlockState().is(Blocks.SCAFFOLDING)) return;

        var speed = player.getDeltaMovement();
        // Ease off at the cap so the player steps onto it without launching.
        double lift = Math.min(0.78, player.blockPosition().getY() + 1.01 - player.getY());
        if (player.level().getBlockState(player.blockPosition().above()).is(Blocks.SCAFFOLDING))
            lift = 0.78;
        player.setDeltaMovement(speed.x, lift, speed.z);
    }
}
