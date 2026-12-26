package cliffordha.totvw.config;

import cliffordha.totvw.client.screen.ConfigScreen;
import com.terraformersmc.modmenu.api.*;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::create;
    }
}