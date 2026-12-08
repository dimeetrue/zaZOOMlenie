package team.laniakea.zazoomlenie;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZaZOOMlenie implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("zaZOOMlenie");
    public static final ZoomSettings SETTINGS = ZoomSettings.load();
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("zazoomlenie", "controls")
    );
    public static final KeyMapping ZOOM_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.zazoomlenie.zoom",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_C,
                    KEY_CATEGORY,
                    0
            )
    );
    public static final KeyMapping SCREEN_ZOOM_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.zazoomlenie.screen_zoom",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.UNKNOWN.getValue(),
                    KEY_CATEGORY,
                    1
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ZoomState::tick);
    }
}
