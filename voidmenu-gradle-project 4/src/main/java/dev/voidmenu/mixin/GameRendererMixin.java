package dev.voidmenu.mixin;

import dev.voidmenu.render.Projector;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Records the real field of view (incl. sprint/zoom effects) so ESP boxes line up. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), require = 0)
    private void voidmenu$captureFov(Camera camera, float partialTick, boolean useFovSetting,
                                     CallbackInfoReturnable<Float> cir) {
        if (useFovSetting) {
            Projector.capturedFov = cir.getReturnValue();
        }
    }
}
