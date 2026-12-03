package com.teamresourceful.resourcefulbees.common.registries.minecraft;
import com.teamresourceful.resourcefulbees.common.lib.constants.ModConstants;
import com.teamresourceful.resourcefulbees.common.menus.RuneAltarMenu;
import com.teamresourceful.resourcefulbees.common.menus.content.PositionContent;
import com.teamresourceful.resourcefulbees.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.menu.MenuContentHelper;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
public final class ModMenuTypes {
    private ModMenuTypes() {}
    public static final ResourcefulRegistry<MenuType<?>> MENUS = RegistryHelper.create(BuiltInRegistries.MENU, ModConstants.MOD_ID);
    public static final RegistryEntry<MenuType<RuneAltarMenu>> RUNE_ALTAR = MENUS.register("rune_altar", () -> MenuContentHelper.create(RuneAltarMenu::new, PositionContent.SERIALIZER));
}
