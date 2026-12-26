package cn.nukkit.settings.transformer;

import cn.nukkit.settings.GeneralSettings.ServerAuthoritativeMovement;
import cn.nukkit.settings.PlayerSettings.SpaceNameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ResourceLock(Resources.LOCALE)
class SettingsLocaleTest {
    @Test
    void settingsRoundTripInTurkishLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            SpaceNameModeTransformer names = new SpaceNameModeTransformer();
            for (SpaceNameMode mode : SpaceNameMode.values()) {
                String value = mode.name().toLowerCase(Locale.ROOT);
                assertEquals(value, names.rightToLeft(mode, null));
                assertEquals(mode, names.leftToRight(value, null));
            }
            ServerAuthoritativeMovementTransformer movement = new ServerAuthoritativeMovementTransformer();
            assertEquals(ServerAuthoritativeMovement.CLIENT_AUTH, movement.leftToRight("CLIENT-AUTH", null));
            assertEquals(ServerAuthoritativeMovement.SERVER_AUTH_WITH_REWIND,
                    movement.leftToRight("SERVER-AUTH-WITH-REWIND", null));
        } finally {
            Locale.setDefault(previous);
        }
    }
}
