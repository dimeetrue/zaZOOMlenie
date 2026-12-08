package team.laniakea.zazoomlenie.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Options;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import team.laniakea.zazoomlenie.ZoomState;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true, remap = false)
    private void zazoomlenie$adjustZoom(long handle, double xOffset, double yOffset, CallbackInfo callback) {
        if (handle == Minecraft.getInstance().getWindow().handle()
                && yOffset != 0.0
                && ZoomState.shouldAdjustFromScroll()) {
            ZoomState.adjustFromScroll(yOffset);
            callback.cancel();
        }
    }

    @Inject(
            method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private void zazoomlenie$mapScreenX(Window window, CallbackInfoReturnable<Double> callback) {
        callback.setReturnValue(ZoomState.mapScreenX(callback.getReturnValue()));
    }

    @Inject(
            method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private void zazoomlenie$mapScreenY(Window window, CallbackInfoReturnable<Double> callback) {
        callback.setReturnValue(ZoomState.mapScreenY(callback.getReturnValue()));
    }

    @ModifyArgs(
            method = "turnPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
            ),
            remap = false
    )
    private void zazoomlenie$reduceLookSensitivity(Args args) {
        if (Minecraft.getInstance().gui.screen() != null) {
            return;
        }

        double zoom = ZoomState.worldZoom();
        if (Math.abs(zoom - 1.0) <= 0.001) {
            return;
        }

        args.set(0, (double) args.get(0) / zoom);
        args.set(1, (double) args.get(1) / zoom);
    }

    @Redirect(
            method = "turnPlayer",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Options;smoothCamera:Z",
                    opcode = Opcodes.GETFIELD
            ),
            remap = false
    )
    private boolean zazoomlenie$enableCinematicCameraDuringZoom(Options options) {
        return options.smoothCamera || ZoomState.shouldUseCinematicCamera();
    }
}
