package com.newstate;

import com.newstate.item.ModItems;
import com.newstate.state.GivenFlagsState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NewStateMod implements ModInitializer {
    public static final String MOD_ID = "newstate";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();

        // Флаг выдаётся один раз каждому игроку при первом входе в мир
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            GivenFlagsState state = GivenFlagsState.get(server);
            if (state.markGiven(player.getUuid())) {
                player.getInventory().offerOrDrop(new ItemStack(ModItems.STATE_FLAG));
            }
        });

        LOGGER.info("Новое государство: мод загружен");
    }
}
