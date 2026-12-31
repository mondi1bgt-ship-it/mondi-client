package mondi.mixin;

import mondi.Mondi;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LabelMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void mondi$hide(LivingEntity e, double d, CallbackInfoReturnable<Boolean> cir) {
        if (Mondi.cfg.nametags && e instanceof PlayerEntity) cir.setReturnValue(false);
    }
}
