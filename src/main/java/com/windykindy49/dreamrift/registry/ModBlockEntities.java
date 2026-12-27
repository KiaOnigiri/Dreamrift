package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.DreamMobileBlock;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationRecipe;
import com.windykindy49.dreamrift.station.StationScreenHandler;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;

public final class ModBlockEntities {
    public static final BlockEntityType<StationBlockEntity> STATION = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("station"),
        FabricBlockEntityTypeBuilder.create(StationBlockEntity::new, ModBlocks.SPINNING_WHEEL, ModBlocks.DREAM_STILL, ModBlocks.DREAMER_WORKBENCH, ModBlocks.DREAM_LOOM).build());
    public static final BlockEntityType<com.windykindy49.dreamrift.block.OniriteBlocks.TwinEntity> TWIN_CHEST = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("twin_chest"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.block.OniriteBlocks.TwinEntity::new, ModBlocks.TWIN_CHEST).build());
    public static final BlockEntityType<com.windykindy49.dreamrift.block.OniriteBlocks.GlobeEntity> DREAM_GLOBE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("dream_globe"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.block.OniriteBlocks.GlobeEntity::new, ModBlocks.DREAM_GLOBE).build());
    public static final BlockEntityType<DreamMobileBlock.Entity> MOBILE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("dream_mobile"),
        FabricBlockEntityTypeBuilder.create(DreamMobileBlock.Entity::new, ModBlocks.DREAM_MOBILE).build());
    public static final ScreenHandlerType<StationScreenHandler> STATION_SCREEN = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("station"),
        new ExtendedScreenHandlerType<>(StationScreenHandler::new));

    public static final BlockEntityType<com.windykindy49.dreamrift.forge.ForgeBlock.Entity> ONIRIC_FORGE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("oniric_forge"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.forge.ForgeBlock.Entity::new, ModBlocks.ONIRIC_FORGE).build());
    public static final ScreenHandlerType<com.windykindy49.dreamrift.forge.ForgeBlock.Handler> FORGE_SCREEN = Registry.register(Registries.SCREEN_HANDLER, Dreamrift.id("oniric_forge"),
        new ExtendedScreenHandlerType<>(com.windykindy49.dreamrift.forge.ForgeBlock.Handler::new));

    public static final BlockEntityType<com.windykindy49.dreamrift.block.PlaceBlocks.LampEntity> LIGHTHOUSE_LAMP = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("lighthouse_lamp"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.block.PlaceBlocks.LampEntity::new, ModBlocks.LIGHTHOUSE_LAMP).build());

    public static final BlockEntityType<com.windykindy49.dreamrift.block.Keepsakes.Swing> PENDULUM = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("manager_trophy"),
        FabricBlockEntityTypeBuilder.create(com.windykindy49.dreamrift.block.Keepsakes.Swing::new, ModBlocks.MANAGER_TROPHY).build());

    private ModBlockEntities() {
    }

    public static void init() {
        StationRecipe.init();
    }
}
