package net.mcreator.shaders.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class TerremotoPacket {
    private final int durationTicks;

    public TerremotoPacket(int durationTicks) {
        this.durationTicks = Math.max(1, Math.min(1200, durationTicks));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(durationTicks);
    }

    public static TerremotoPacket decode(FriendlyByteBuf buffer) {
        return new TerremotoPacket(buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
            Dist.CLIENT,
            () -> () -> ClientPacketHandler.handle(this)
        ));
        context.setPacketHandled(true);
    }

    public int getDurationTicks() {
        return durationTicks;
    }
}
