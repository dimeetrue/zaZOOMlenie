package team.laniakea.zazoomlenie.mixin;

import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.laniakea.zazoomlenie.ZoomState;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "getCameraType", at = @At("RETURN"), cancellable = true, remap = false)
    private void zazoomlenie$showPlayerInTopDownView(CallbackInfoReturnable<CameraType> callback) {
        if (ZoomState.shouldRenderPlayerInTopDownView()) {
            callback.setReturnValue(CameraType.THIRD_PERSON_BACK);
        }
    }
}
