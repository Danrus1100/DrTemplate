//? if neoforge {
package com.danrus.modid.loaders.neoforge;

import com.danrus.modid.config.ModConfig;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod("modid")
public class NeoforgeEntrypoint {

    public NeoforgeEntrypoint() {
        ModIdClient.initialize();
        ModConfig.initialize();
        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (modContainer, parent) -> ModConfig.getConfigScreen(parent)
        );
    }
}
//?}
