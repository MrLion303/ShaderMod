package net.mcreator.shaders.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.mcreator.shaders.ShadersMod;
import net.mcreator.shaders.network.ModMessages;
import net.mcreator.shaders.network.TerremotoPacket;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;

@Mod.EventBusSubscriber(modid = ShadersMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TerremotoCommand {
    private static final int DEFAULT_DURATION_SECONDS = 10;
    private static final int MAX_DURATION_SECONDS = 60;

    private TerremotoCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("terremoto")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("targets", EntityArgument.players())
                    .executes(context -> execute(context, DEFAULT_DURATION_SECONDS))
                    .then(Commands.argument("duration", IntegerArgumentType.integer(1, MAX_DURATION_SECONDS))
                        .executes(context -> execute(
                            context,
                            IntegerArgumentType.getInteger(context, "duration")
                        ))
                    )
                )
        );
    }

    private static int execute(CommandContext<CommandSourceStack> context, int durationSeconds)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        TerremotoPacket packet = new TerremotoPacket(durationSeconds * 20);

        for (ServerPlayer player : targets) {
            ModMessages.sendToPlayer(player, packet);
        }

        int affectedPlayers = targets.size();
        context.getSource().sendSuccess(
            () -> Component.literal("Terremoto enviado a " + affectedPlayers + " jugador(es)."),
            true
        );
        return Command.SINGLE_SUCCESS;
    }
}
