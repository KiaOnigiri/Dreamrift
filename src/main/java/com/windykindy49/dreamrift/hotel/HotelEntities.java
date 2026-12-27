package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.BillEntity;
import com.windykindy49.dreamrift.hotel.entity.BreathEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.ClockHandEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.GiantEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelStaff;
import com.windykindy49.dreamrift.hotel.entity.LiftmanEntity;
import com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.entity.ReflectionEntity;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import com.windykindy49.dreamrift.hotel.entity.ShadeEntity;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Those who work in the hotel, those who live in it, and the few things of it that are not blocks. */
public final class HotelEntities {
    public static final EntityType<PorterEntity> PORTER = add("hotel_porter", FabricEntityTypeBuilder.<PorterEntity>create(SpawnGroup.MISC, PorterEntity::new).dimensions(EntityDimensions.fixed(0.8F, 2.6F)).trackRangeBlocks(48));
    public static final EntityType<BellhopEntity> BELLHOP = add("hotel_bellhop", FabricEntityTypeBuilder.<BellhopEntity>create(SpawnGroup.MISC, BellhopEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.85F)).trackRangeBlocks(48));
    public static final EntityType<CartEntity> CART = add("hotel_cart", FabricEntityTypeBuilder.<CartEntity>create(SpawnGroup.MISC, CartEntity::new).dimensions(EntityDimensions.fixed(1.0F, 1.9F)).trackRangeBlocks(64).trackedUpdateRate(1));
    public static final EntityType<PapererEntity> PAPERER = add("hotel_paperer", FabricEntityTypeBuilder.<PapererEntity>create(SpawnGroup.MISC, PapererEntity::new).dimensions(EntityDimensions.fixed(0.9F, 2.0F)).trackRangeBlocks(48).trackedUpdateRate(1));
    public static final EntityType<LiftmanEntity> LIFTMAN = add("hotel_liftman", FabricEntityTypeBuilder.<LiftmanEntity>create(SpawnGroup.MISC, LiftmanEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.95F)).trackRangeBlocks(48));
    public static final EntityType<HotelCatEntity> CAT = add("hotel_cat", FabricEntityTypeBuilder.<HotelCatEntity>create(SpawnGroup.MISC, HotelCatEntity::new).dimensions(EntityDimensions.fixed(0.6F, 0.6F)).trackRangeBlocks(48));
    public static final EntityType<DancerEntity> DANCER = add("hotel_dancer", FabricEntityTypeBuilder.<DancerEntity>create(SpawnGroup.MISC, DancerEntity::new).dimensions(EntityDimensions.fixed(0.9F, 2.0F)).trackRangeBlocks(48).trackedUpdateRate(2));
    public static final EntityType<SleeperEntity> SLEEPER = add("hotel_sleeper", FabricEntityTypeBuilder.<SleeperEntity>create(SpawnGroup.MISC, SleeperEntity::new).dimensions(EntityDimensions.fixed(1.2F, 0.5F)).trackRangeBlocks(48));
    public static final EntityType<HotelSeatEntity> SEAT = add("hotel_seat", FabricEntityTypeBuilder.<HotelSeatEntity>create(SpawnGroup.MISC, HotelSeatEntity::new).dimensions(EntityDimensions.fixed(0.1F, 0.1F)).trackRangeBlocks(48).trackedUpdateRate(20));
    public static final EntityType<HotelSignEntity> SIGN = add("hotel_sign", FabricEntityTypeBuilder.<HotelSignEntity>create(SpawnGroup.MISC, HotelSignEntity::new).dimensions(EntityDimensions.fixed(0.4F, 0.7F)).trackRangeBlocks(48).trackedUpdateRate(20));

    // ---- from the floors above the twentieth number
    public static final EntityType<MatronEntity> MATRON = add("hotel_matron", FabricEntityTypeBuilder.<MatronEntity>create(SpawnGroup.MISC, MatronEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.95F)).trackRangeBlocks(64));
    public static final EntityType<OversleeperEntity> OVERSLEEPER = add("hotel_oversleeper", FabricEntityTypeBuilder.<OversleeperEntity>create(SpawnGroup.MISC, OversleeperEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.95F)).trackRangeBlocks(64));
    public static final EntityType<NeighbourEntity> NEIGHBOUR = add("hotel_neighbour", FabricEntityTypeBuilder.<NeighbourEntity>create(SpawnGroup.MISC, NeighbourEntity::new).dimensions(EntityDimensions.fixed(0.9F, 0.9F)).trackRangeBlocks(48));
    public static final EntityType<ShadeEntity> SHADE = add("hotel_shade", FabricEntityTypeBuilder.<ShadeEntity>create(SpawnGroup.MISC, ShadeEntity::new).dimensions(EntityDimensions.fixed(0.5F, 1.8F)).trackRangeBlocks(48).trackedUpdateRate(1));
    public static final EntityType<ReflectionEntity> REFLECTION = add("hotel_reflection", FabricEntityTypeBuilder.<ReflectionEntity>create(SpawnGroup.MISC, ReflectionEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F)).trackRangeBlocks(48).trackedUpdateRate(1));
    public static final EntityType<GiantEntity> GIANT = add("hotel_giant", FabricEntityTypeBuilder.<GiantEntity>create(SpawnGroup.MISC, GiantEntity::new).dimensions(EntityDimensions.fixed(1.0F, 1.0F)).trackRangeBlocks(96));
    public static final EntityType<BreathEntity> BREATH = add("hotel_breath", FabricEntityTypeBuilder.<BreathEntity>create(SpawnGroup.MISC, BreathEntity::new).dimensions(EntityDimensions.fixed(1.0F, 1.0F)).trackRangeBlocks(96));

    // ---- from the floors above the sixtieth
    public static final EntityType<EchoEntity> ECHO = add("hotel_echo", FabricEntityTypeBuilder.<EchoEntity>create(SpawnGroup.MISC, EchoEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F)).trackRangeBlocks(64).trackedUpdateRate(1).disableSaving());

    public static final EntityType<ManagerEntity> MANAGER = add("hotel_manager", FabricEntityTypeBuilder.<ManagerEntity>create(SpawnGroup.MISC, ManagerEntity::new).dimensions(EntityDimensions.fixed(1.9F, 5.2F)).trackRangeBlocks(96).trackedUpdateRate(1));
    public static final EntityType<BillEntity> BILL = add("hotel_bill", FabricEntityTypeBuilder.<BillEntity>create(SpawnGroup.MISC, BillEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.4F)).trackRangeBlocks(64).trackedUpdateRate(10).disableSaving());
    public static final EntityType<ClockHandEntity> CLOCK_HAND = add("hotel_clock_hand", FabricEntityTypeBuilder.<ClockHandEntity>create(SpawnGroup.MISC, ClockHandEntity::new).dimensions(EntityDimensions.fixed(1.0F, 0.6F)).trackRangeBlocks(96).trackedUpdateRate(1).disableSaving());
    public static final EntityType<LuggageCartEntity> LUGGAGE_CART = add("hotel_luggage_cart", FabricEntityTypeBuilder.<LuggageCartEntity>create(SpawnGroup.MISC, LuggageCartEntity::new).dimensions(EntityDimensions.fixed(1.05F, 1.1F)).trackRangeBlocks(64).trackedUpdateRate(2));

    public static final EntityType<ServiceDoorEntity> SERVICE_DOOR = add("hotel_service_door", FabricEntityTypeBuilder.<ServiceDoorEntity>create(SpawnGroup.MISC, ServiceDoorEntity::new).dimensions(EntityDimensions.fixed(1.0F, 2.0F)).trackRangeBlocks(64).trackedUpdateRate(20).disableSaving());

    private HotelEntities() {
    }

    private static <T extends Entity> EntityType<T> add(String name, FabricEntityTypeBuilder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), builder.build());
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(PORTER, HotelStaff.attributes(60.0, 0.25));
        FabricDefaultAttributeRegistry.register(BELLHOP, HotelStaff.attributes(24.0, 0.34));
        FabricDefaultAttributeRegistry.register(CART, HotelStaff.attributes(60.0, 0.3));
        FabricDefaultAttributeRegistry.register(PAPERER, HotelStaff.attributes(30.0, 0.25));
        FabricDefaultAttributeRegistry.register(LIFTMAN, HotelStaff.attributes(30.0, 0.25));
        FabricDefaultAttributeRegistry.register(CAT, HotelStaff.attributes(12.0, 0.3));
        FabricDefaultAttributeRegistry.register(DANCER, HotelStaff.attributes(20.0, 0.25));
        FabricDefaultAttributeRegistry.register(MATRON, HotelStaff.attributes(80.0, 0.26));
        FabricDefaultAttributeRegistry.register(OVERSLEEPER, HotelStaff.attributes(36.0, 0.19));
        FabricDefaultAttributeRegistry.register(MANAGER, ManagerEntity.attributes());
    }
}
