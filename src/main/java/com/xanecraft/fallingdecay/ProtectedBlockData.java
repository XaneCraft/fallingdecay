package com.xanecraft.fallingdecay;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class ProtectedBlockData extends SavedData {

    private static final String DATA_NAME = "fallingdecay_protected_blocks";

    private final Set<Long> protectedBlocks = new HashSet<>();

    public ProtectedBlockData() {
    }

    public static ProtectedBlockData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        ProtectedBlockData::new,
                        ProtectedBlockData::load
                ),
                DATA_NAME
        );
    }

    public static ProtectedBlockData load(CompoundTag tag) {
        ProtectedBlockData data = new ProtectedBlockData();

        ListTag list = tag.getList("ProtectedBlocks", Tag.TAG_LONG);

        for (int i = 0; i < list.size(); i++) {
            data.protectedBlocks.add(list.getLong(i));
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();

        for (long position : protectedBlocks) {
            list.add(net.minecraft.nbt.LongTag.valueOf(position));
        }

        tag.put("ProtectedBlocks", list);

        return tag;
    }

    public void protect(BlockPos pos) {
        protectedBlocks.add(pos.asLong());
        setDirty();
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
