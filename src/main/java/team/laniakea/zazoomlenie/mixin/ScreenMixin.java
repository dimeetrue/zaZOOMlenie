package team.laniakea.zazoomlenie.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.laniakea.zazoomlenie.ZoomState;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Unique
    private boolean zazoomlenie$matrixPushed;

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"), remap = false)
    private void zazoomlenie$scaleScreen(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        double zoom = ZoomState.screenZoom();
        zazoomlenie$matrixPushed = Math.abs(zoom - 1.0) > 0.001;
        if (!zazoomlenie$matrixPushed) {
            return;
        }

        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        double anchorX = ZoomState.screenAnchorX();
        double anchorY = ZoomState.screenAnchorY();
        matrix.translate(
                (float) (anchorX * (1.0 - zoom)),
                (float) (anchorY * (1.0 - zoom))
        );
        matrix.scale((float) zoom, (float) zoom);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"), remap = false)
    private void zazoomlenie$restoreScreenScale(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        if (zazoomlenie$matrixPushed) {
            graphics.pose().popMatrix();
            zazoomlenie$matrixPushed = false;
        }
    }
}
