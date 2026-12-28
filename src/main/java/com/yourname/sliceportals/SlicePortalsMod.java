package com.yourname.sliceportals;

import net.fabricmc.api.ModInitializer;

public class SlicePortalsMod implements ModInitializer {
    public static final String MODID = "easy_slice_portal_ce";

    public void onInitialize() {
        PlacementHandler.register(this);
    }
}
