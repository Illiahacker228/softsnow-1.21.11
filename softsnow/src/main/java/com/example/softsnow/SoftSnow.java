package com.example.softsnow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class SoftSnow implements ModInitializer {
    public static Block SNOW;

    @Override
    public void onInitialize() {
        Config.load();
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath("softsnow", "soft_snow"));
        SNOW = Registry.register(BuiltInRegistries.BLOCK, key, new SoftSnowBlock(
                BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.SNOW)
                        .strength(0.1F).sound(SoundType.SNOW).replaceable()
                        .noOcclusion().pushReaction(PushReaction.DESTROY)));
        ServerTickEvents.END_WORLD_TICK.register(SnowLogic::tick);
    }
}
