package com.newstate.state;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Запоминает, каким игрокам уже выдан стартовый флаг. */
public class GivenFlagsState extends PersistentState {
    private final Set<UUID> given = new HashSet<>();

    public static final PersistentState.Type<GivenFlagsState> TYPE =
            new PersistentState.Type<>(GivenFlagsState::new, GivenFlagsState::fromNbt, null);

    public static GivenFlagsState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "newstate_given_flags");
    }

    /** @return true, если флаг ещё не выдавался (и теперь отмечено, что выдан) */
    public boolean markGiven(UUID id) {
        boolean added = given.add(id);
        if (added) markDirty();
        return added;
    }

    public static GivenFlagsState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        GivenFlagsState s = new GivenFlagsState();
        NbtList list = nbt.getList("given", NbtElement.STRING_TYPE);
        for (int i = 0; i < list.size(); i++) {
            s.given.add(UUID.fromString(list.getString(i)));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtList list = new NbtList();
        for (UUID id : given) list.add(NbtString.of(id.toString()));
        nbt.put("given", list);
        return nbt;
    }
}
