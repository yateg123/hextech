package com.hextech.player;

import com.hextech.HexTech;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * PlayerHexData 的 provider。
 */
public class HexProvider implements ICapabilitySerializable<CompoundTag> {

    public static final ResourceLocation ID = new ResourceLocation(HexTech.MODID, "player_hex");

    private final PlayerHexData data = new PlayerHexData();
    private LazyOptional<PlayerHexData> optional = LazyOptional.of(() -> data);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == HexCapability.PLAYER_HEX ? optional.cast() : LazyOptional.empty();
    }

    /** 旧实体在 Clone 回调中短暂 reviveCaps 时仍可读取原数据。 */
    public void invalidate() {
        optional.invalidate();
        optional = LazyOptional.of(() -> data);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        data.load(nbt);
    }
}
