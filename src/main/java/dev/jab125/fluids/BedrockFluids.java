package dev.jab125.fluids;

import net.fabricmc.api.ModInitializer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BedrockFluids implements ModInitializer {
	public static final IntegerProperty LEVEL = IntegerProperty.create("waterloggedlevel", 0, 15);
	public static final String MOD_ID = "bedrock-fluids";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		ServerLevel level = null;
		LOGGER.info("Hello Fabric world!");
		//GameRules.RULE_WATER_SOURCE_CONVERSION
		//FenceBlock
		//BucketItem
		//SimpleWaterloggedBlock
		//LiquidBlock
	}
}