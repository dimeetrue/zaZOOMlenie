package team.laniakea.zazoomlenie;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import team.laniakea.zazoomlenie.mixin.MouseHandlerAccessor;

public final class ZoomState {
    private static final double SCREEN_SCROLL_FRACTION = 0.2;
    private static final double MIN_ZOOM_OUT = 0.5;
    private static final double TOP_DOWN_MAX_DISTANCE = 8.0;
    private static final double PLAYER_RENDER_DISTANCE = 1.5;
    private static final double ANIMATION_EPSILON = 1.0e-6;
    private static final int TOP_DOWN_STAGE_COUNT = 3;
    private static final float TOP_DOWN_TRIGGER_FOV = 110.0F;

    private static double worldZoom = 1.0;
    private static double worldTarget = 1.0;
    private static double worldBaseFov = 70.0;
    private static double topDownDistance;
    private static double topDownDistanceTarget;
    private static double topDownScrollRemainder;
    private static int topDownStage;
    private static double previousWorldTarget = ZaZOOMlenie.SETTINGS.defaultZoom;
    private static double screenZoom = 1.0;
    private static double screenTarget = 1.0;
    private static boolean wasWorldZoomRequested;
    private static boolean wasScreenZoomRequested;
    private static long lastAnimationUpdateNanos = System.nanoTime();

    private ZoomState() {}

    public static void tick(Minecraft client) {
        advanceAnimations();

        Screen currentScreen = client.gui.screen();
        boolean worldRequested = isKeyDown(client, ZaZOOMlenie.ZOOM_KEY)
                && client.player != null
                && currentScreen == null
                && ZaZOOMlenie.SETTINGS.gameplayZoomEnabled;
        boolean screenRequested = isKeyDown(client, ZaZOOMlenie.SCREEN_ZOOM_KEY)
                && currentScreen != null
                && ZaZOOMlenie.SETTINGS.screenZoomEnabled;

        if (worldRequested && !wasWorldZoomRequested) {
            double minimum = ZaZOOMlenie.SETTINGS.allowZoomOut ? MIN_ZOOM_OUT : 1.0;
            worldTarget = ZaZOOMlenie.SETTINGS.resumeZoom
                    ? clamp(previousWorldTarget, minimum, ZaZOOMlenie.SETTINGS.maxZoom)
                    : ZaZOOMlenie.SETTINGS.defaultZoom;
        } else if (!worldRequested && wasWorldZoomRequested) {
            previousWorldTarget = worldTarget;
            worldTarget = 1.0;
            topDownStage = 0;
            topDownDistanceTarget = 0.0;
            topDownScrollRemainder = 0.0;
        }

        if (screenRequested && !wasScreenZoomRequested) {
            screenTarget = ZaZOOMlenie.SETTINGS.defaultScreenZoom;
        } else if (!screenRequested && wasScreenZoomRequested) {
            screenTarget = 1.0;
        }

        wasWorldZoomRequested = worldRequested;
        wasScreenZoomRequested = screenRequested;
    }

    public static boolean isWorldZoomActive() {
        return Math.abs(worldZoom() - 1.0) > 0.001;
    }

    public static double worldZoom() {
        advanceAnimations();
        return worldZoom;
    }

    public static float applyWorldFov(float fov) {
        worldBaseFov = fov;
        double zoom = worldZoom();
        return Math.abs(zoom - 1.0) > 0.001
                ? (float) (fov / zoom)
                : fov;
    }

    public static double topDownProgress() {
        return clamp(topDownDistance() / TOP_DOWN_MAX_DISTANCE, 0.0, 1.0);
    }

    public static double topDownDistance() {
        advanceAnimations();
        return topDownDistance;
    }

    public static boolean shouldRenderPlayerInTopDownView() {
        return topDownStage > 0 && topDownDistance() > PLAYER_RENDER_DISTANCE;
    }

    public static boolean shouldUseCinematicCamera() {
        Minecraft client = Minecraft.getInstance();
        return ZaZOOMlenie.SETTINGS.cinematicCameraEnabled
                && ZaZOOMlenie.SETTINGS.gameplayZoomEnabled
                && client.player != null
                && client.gui.screen() == null
                && (isKeyDown(client, ZaZOOMlenie.ZOOM_KEY) || isWorldZoomActive());
    }

    public static double screenZoom() {
        advanceAnimations();
        return screenZoom;
    }

    public static boolean shouldAdjustFromScroll() {
        Minecraft client = Minecraft.getInstance();
        Screen currentScreen = client.gui.screen();
        if (currentScreen == null) {
            return ZaZOOMlenie.SETTINGS.gameplayZoomEnabled
                    && client.player != null
                    && isKeyDown(client, ZaZOOMlenie.ZOOM_KEY);
        }

        return ZaZOOMlenie.SETTINGS.screenZoomEnabled
                && isKeyDown(client, ZaZOOMlenie.SCREEN_ZOOM_KEY);
    }

    public static void adjustFromScroll(double amount) {
        advanceAnimations();
        Minecraft client = Minecraft.getInstance();

        if (client.gui.screen() != null) {
            double minimum = ZaZOOMlenie.SETTINGS.allowZoomOut ? MIN_ZOOM_OUT : 1.0;
            screenTarget = clamp(
                    screenTarget + amount * screenTarget * SCREEN_SCROLL_FRACTION,
                    minimum,
                    ZaZOOMlenie.SETTINGS.maxScreenZoom
            );
        } else {
            adjustWorldFromScroll(amount);
        }
    }

    private static void adjustWorldFromScroll(double amount) {
        if (amount == 0.0) {
            return;
        }

        if (topDownStage > 0) {
            adjustTopDownStages(amount);
            return;
        }

        double minimum = ZaZOOMlenie.SETTINGS.allowZoomOut ? MIN_ZOOM_OUT : 1.0;
        double scrollChange = worldTarget / 10.0 * ZaZOOMlenie.SETTINGS.worldScrollSensitivity;
        double nextTarget = worldTarget + amount * scrollChange;
        double zoomOutStart = worldBaseFov / TOP_DOWN_TRIGGER_FOV;

        if (ZaZOOMlenie.SETTINGS.allowZoomOut
                && amount < 0.0
                && zoomOutStart > minimum
                && worldTarget > zoomOutStart
                && nextTarget < zoomOutStart) {
            double amountToTrigger = (zoomOutStart - worldTarget) / scrollChange;
            worldTarget = zoomOutStart;
            topDownStage = 1;
            topDownDistanceTarget = topDownDistanceForStage(topDownStage);
            adjustTopDownStages(amount - amountToTrigger);
            return;
        }

        if (ZaZOOMlenie.SETTINGS.allowZoomOut
                && amount < 0.0
                && zoomOutStart > minimum
                && worldTarget <= zoomOutStart) {
            worldTarget = zoomOutStart;
            topDownStage = 1;
            topDownDistanceTarget = topDownDistanceForStage(topDownStage);
            topDownScrollRemainder = 0.0;
            return;
        }

        worldTarget = clamp(nextTarget, minimum, ZaZOOMlenie.SETTINGS.maxZoom);
    }

    private static void adjustTopDownStages(double amount) {
        topDownScrollRemainder += amount;
        int steps = (int) topDownScrollRemainder;
        topDownScrollRemainder -= steps;

        if (steps < 0) {
            topDownStage = Math.min(TOP_DOWN_STAGE_COUNT, topDownStage - steps);
        } else if (steps > 0) {
            int stagesRemoved = Math.min(steps, topDownStage);
            topDownStage -= stagesRemoved;
            int extraZoomSteps = steps - stagesRemoved;
            if (extraZoomSteps > 0) {
                worldTarget = clamp(
                        worldTarget + extraZoomSteps * (worldTarget / 10.0)
                                * ZaZOOMlenie.SETTINGS.worldScrollSensitivity,
                        1.0,
                        ZaZOOMlenie.SETTINGS.maxZoom
                );
            }
        }

        topDownDistanceTarget = topDownDistanceForStage(topDownStage);
    }

    private static double topDownDistanceForStage(int stage) {
        return switch (stage) {
            case 1 -> 2.0;
            case 2 -> 4.0;
            case 3 -> 8.0;
            default -> 0.0;
        };
    }

    public static double mapScreenX(double x) {
        Screen screen = Minecraft.getInstance().gui.screen();
        double zoom = screenZoom();
        if (screen == null || Math.abs(zoom - 1.0) <= 0.001) {
            return x;
        }
        double anchorX = screenAnchorX();
        return anchorX + (x - anchorX) / zoom;
    }

    public static double mapScreenY(double y) {
        Screen screen = Minecraft.getInstance().gui.screen();
        double zoom = screenZoom();
        if (screen == null || Math.abs(zoom - 1.0) <= 0.001) {
            return y;
        }
        double anchorY = screenAnchorY();
        return anchorY + (y - anchorY) / zoom;
    }

    public static double screenAnchorX() {
        Minecraft client = Minecraft.getInstance();
        MouseHandlerAccessor mouse = (MouseHandlerAccessor) client.mouseHandler;
        return MouseHandler.getScaledXPos(client.getWindow(), mouse.zazoomlenie$getXpos());
    }

    public static double screenAnchorY() {
        Minecraft client = Minecraft.getInstance();
        MouseHandlerAccessor mouse = (MouseHandlerAccessor) client.mouseHandler;
        return MouseHandler.getScaledYPos(client.getWindow(), mouse.zazoomlenie$getYpos());
    }

    private static boolean isKeyDown(Minecraft client, KeyMapping keyMapping) {
        if (keyMapping.isUnbound()) {
            return false;
        }

        InputConstants.Key boundKey = KeyMappingHelper.getBoundKeyOf(keyMapping);
        if (boundKey.getType() == InputConstants.Type.KEYBOARD) {
            return InputConstants.isKeyDown(boundKey.getValue());
        }

        return keyMapping.isDown();
    }

    private static void advanceAnimations() {
        long now = System.nanoTime();
        long elapsedNanos = Math.min(now - lastAnimationUpdateNanos, 100_000_000L);
        lastAnimationUpdateNanos = now;
        boolean worldAnimationEnabled = ZaZOOMlenie.SETTINGS.zoomAnimationEnabled;
        boolean screenAnimationEnabled = ZaZOOMlenie.SETTINGS.screenZoomAnimationEnabled;
        if (!worldAnimationEnabled) {
            worldZoom = worldTarget;
            topDownDistance = topDownDistanceTarget;
        } else {
            if (isAnimationComplete(worldZoom, worldTarget)) {
                worldZoom = worldTarget;
            }
            if (isAnimationComplete(topDownDistance, topDownDistanceTarget)) {
                topDownDistance = topDownDistanceTarget;
            }
        }

        if (!screenAnimationEnabled) {
            screenZoom = screenTarget;
        } else if (isAnimationComplete(screenZoom, screenTarget)) {
            screenZoom = screenTarget;
        }

        boolean animateWorld = worldAnimationEnabled
                && (!isAnimationComplete(worldZoom, worldTarget)
                || !isAnimationComplete(topDownDistance, topDownDistanceTarget));
        boolean animateScreen = screenAnimationEnabled
                && !isAnimationComplete(screenZoom, screenTarget);
        if (elapsedNanos <= 0L || (!animateWorld && !animateScreen)) {
            return;
        }
        double elapsedTicks = elapsedNanos / 50_000_000.0;
        if (animateWorld) {
            double progress = -Math.expm1(
                    -0.45 * ZaZOOMlenie.SETTINGS.transitionSpeed * elapsedTicks
            );
            worldZoom = approachTarget(worldZoom, worldTarget, progress);
            topDownDistance = approachTarget(topDownDistance, topDownDistanceTarget, progress);
        }
        if (animateScreen) {
            double progress = -Math.expm1(
                    -0.45 * ZaZOOMlenie.SETTINGS.screenTransitionSpeed * elapsedTicks
            );
            screenZoom = approachTarget(screenZoom, screenTarget, progress);
        }
    }

    private static double approachTarget(double value, double target, double progress) {
        double next = value + (target - value) * progress;
        return isAnimationComplete(next, target) ? target : next;
    }

    private static boolean isAnimationComplete(double value, double target) {
        return Math.abs(value - target) <= ANIMATION_EPSILON * Math.max(1.0, Math.abs(target));
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
