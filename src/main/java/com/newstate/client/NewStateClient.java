package com.newstate.client;

import net.fabricmc.api.ClientModInitializer;

public class NewStateClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ZoneRenderer.init();
    }
}
