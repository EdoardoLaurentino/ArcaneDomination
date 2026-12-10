package com.arcanedomination.rifts.common.registries.minecraft;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.rifts.common.menus.BasicMixerMenu;
import com.teamresourceful.resourcefullib.common.menu.MenuContentHelper;
import com.teamresourceful.resourcefullib.common.registry.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
public final class ModMenuTypes {
    public static final ResourcefulRegistry<MenuType<?>> MENUS=RegistryHelper.create(BuiltInRegistries.MENU,"arcane_rifts");
    public static final RegistryEntry<MenuType<BasicMixerMenu>> BASIC_MIXER=MENUS.register("basic_mixer",()->MenuContentHelper.create(BasicMixerMenu::new,PositionContent.SERIALIZER));
    public static final RegistryEntry<MenuType<com.arcanedomination.rifts.common.menus.FacilityMenu>> FACILITY=MENUS.register("facility",()->MenuContentHelper.create(com.arcanedomination.rifts.common.menus.FacilityMenu::new,PositionContent.SERIALIZER));
    private ModMenuTypes(){}
}
