package team.laniakea.zazoomlenie;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ZoomSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zaZOOMlenie.json");

    public double defaultZoom = 7.5;
    public double maxZoom = 100.0;
    public double worldScrollSensitivity = 1.0;
    public double transitionSpeed = 1.0;
    public double screenTransitionSpeed = 1.0;
    public double defaultScreenZoom = 2.0;
    public double maxScreenZoom = 5.0;
    public boolean gameplayZoomEnabled = true;
    public boolean allowZoomOut;
    public boolean screenZoomEnabled;
    public boolean resumeZoom;
    public boolean zoomAnimationEnabled;
    public boolean screenZoomAnimationEnabled = true;
    public boolean cinematicCameraEnabled;

    public static ZoomSettings load() {
        if (!Files.exists(FILE)) {
            ZoomSettings settings = new ZoomSettings();
            settings.save();
            return settings;
        }

        try (Reader reader = Files.newBufferedReader(FILE)) {
            ZoomSettings settings = GSON.fromJson(reader, ZoomSettings.class);
            if (settings == null || !settings.isValid()) {
                throw new JsonParseException("Settings contain invalid values");
            }
            return settings;
        } catch (IOException | JsonParseException exception) {
            ZaZOOMlenie.LOGGER.error("Could not load {}. Using default settings.", FILE, exception);
            return new ZoomSettings();
        }
    }

    private boolean isValid() {
        return Double.isFinite(defaultZoom)
                && defaultZoom >= 1.0
                && defaultZoom <= 15.0
                && Double.isFinite(maxZoom)
                && maxZoom >= defaultZoom
                && maxZoom <= 10000.0
                && Double.isFinite(worldScrollSensitivity)
                && worldScrollSensitivity >= 0.1
                && worldScrollSensitivity <= 5.0
                && Double.isFinite(transitionSpeed)
                && transitionSpeed > 0.0
                && transitionSpeed <= 5.0
                && Double.isFinite(screenTransitionSpeed)
                && screenTransitionSpeed > 0.0
                && screenTransitionSpeed <= 5.0
                && Double.isFinite(defaultScreenZoom)
                && defaultScreenZoom >= 1.0
                && Double.isFinite(maxScreenZoom)
                && maxScreenZoom >= defaultScreenZoom
                && maxScreenZoom >= 5.0
                && maxScreenZoom <= 25.0;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException exception) {
            ZaZOOMlenie.LOGGER.error("Could not save {}", FILE, exception);
        }
    }
}
