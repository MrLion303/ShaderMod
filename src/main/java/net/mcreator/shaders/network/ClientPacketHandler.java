package net.mcreator.shaders.network;

import net.mcreator.shaders.ShaderController;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void handle(TerremotoPacket packet) {
        ShaderController.triggerTerremoto(packet.getDurationTicks());
    }
}
