package team.laniakea.zazoomlenie.mixin;

import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import team.laniakea.zazoomlenie.ZoomState;

@Mixin(EntityPortraitWidget.class)
public abstract class EntityPortraitWidgetMixin {
    @ModifyArgs(
            method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFFLnet/minecraft/client/renderer/entity/state/EntityRenderState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIII)V"
            ),
            remap = false
    )
    private static void zazoomlenie$scalePortraitWithScreenZoom(Args args) {
        double zoom = ZoomState.screenZoom();
        if (Math.abs(zoom - 1.0) <= 0.001) {
            return;
        }

        double anchorX = ZoomState.screenAnchorX();
        double anchorY = ZoomState.screenAnchorY();
        args.set(1, (float) args.get(1) * (float) zoom);
        args.set(5, transform(anchorX, args.get(5), zoom));
        args.set(6, transform(anchorY, args.get(6), zoom));
        args.set(7, transform(anchorX, args.get(7), zoom));
        args.set(8, transform(anchorY, args.get(8), zoom));
    }

    private static int transform(double anchor, int coordinate, double zoom) {
        return (int) Math.round(anchor + (coordinate - anchor) * zoom);
    }
}
