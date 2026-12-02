package com.newstate.item;

import com.newstate.NewStateMod;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item STATE_FLAG = new StateFlagItem(new Item.Settings().maxCount(1));

    public static void register() {
        Registry.register(Registries.ITEM, Identifier.of(NewStateMod.MOD_ID, "state_flag"), STATE_FLAG);
    }
}
