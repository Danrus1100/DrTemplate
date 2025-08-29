package com.danrus.modid.config.categories;

import dev.isxander.yacl3.api.*;

public class MainCategory {
    public static ConfigCategory get(){
        return ConfigCategory.createBuilder()

//                .name(Component.translatable("modid.config.group.general"))
//                .group(OptionGroup.createBuilder()
//                        .name(Component.translatable("modid.config.group.general"))
//
//                        .option(Option.<Boolean>createBuilder()
//                                .name(Component.translatable("modid.config.enable_mod"))
//                                .binding(
//                                        true,
//                                        () -> ModConfig.get().enableMod,
//                                        newVal -> ModConfig.get().enableMod = newVal
//                                )
//                                .controller(TickBoxControllerBuilder::create)
//                                .build())
//
//                        .build())

                .build();
    }
}

