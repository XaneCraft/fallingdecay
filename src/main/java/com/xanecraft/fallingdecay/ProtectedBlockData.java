
package com.xanecraft.fallingdecay;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProtectedBlockData extends SavedData {

    private static final String DATA_NAME = "protected_blocks";

    private final Set<Long> protectedBlocks = new HashSet<>();

    private static final Codec<ProtectedBlockData> CODEC =
            Codec.LONG.listOf().xmap(
                    values -> {
                        ProtectedBlockData data = new ProtectedBlockData();
                        data.protectedBlocks.addAll(values);
                        return data;
                    },
                    data -> new ArrayList<>(data.protectedBlocks)
            );

    public static final SavedDataType<ProtectedBlockData> TYPE =
            new SavedDataType<>(
                    Identifier.fromNamespaceAndPath("fallingdecay", DATA_NAME),
                    ProtectedBlockData::new,
                    CODEC,
                    null
            );

    public static ProtectedBlockData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public void protect(BlockPos pos) {
        if (protectedBlocks.add(pos.asLong())) {
            setDirty();
        }
    }

    public boolean isProtected(BlockPos pos) {
        return protectedBlocks.contains(pos.asLong());
    }

    public void unprotect(BlockPos pos) {
        if (protectedBlocks.remove(pos.asLong())) {
            setDirty();
        }
    }
}
