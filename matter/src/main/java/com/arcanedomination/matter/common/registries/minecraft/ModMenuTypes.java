package com.arcanedomination.matter.common.registries.minecraft;
import com.arcanedomination.matter.common.lib.constants.ModConstants;
import com.arcanedomination.matter.common.menus.ArcaneMachineMenu;
import com.arcanedomination.core.common.menus.content.PositionContent;
import com.arcanedomination.core.common.registries.RegistryHelper;
import com.teamresourceful.resourcefullib.common.menu.MenuContentHelper;
import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import com.teamresourceful.resourcefullib.common.registry.ResourcefulRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
public final class ModMenuTypes {
    private ModMenuTypes() {}
    public static final ResourcefulRegistry<MenuType<?>> MENUS = RegistryHelper.create(BuiltInRegistries.MENU, ModConstants.MOD_ID);
    public static final RegistryEntry<MenuType<ArcaneMachineMenu>> ARCANE_MACHINE = MENUS.register("arcane_machine", () -> MenuContentHelper.create(ArcaneMachineMenu::new, PositionContent.SERIALIZER));
}
