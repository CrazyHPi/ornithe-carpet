package carpet.commands;

import carpet.CarpetSettings;
import carpet.helpers.profiler.CarpetProfiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class ProfileCommand extends CarpetAbstractCommand {

    @Override
    public String getName() {
        return "profile";
    }

    @Override
    public String getUsage(CommandSource source) {
        return "/profile <entities | health> <ticks>";
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource source) {
        return canUseCommand(source, CarpetSettings.commandProfile);
    }

    @Override
    public void run(MinecraftServer server, CommandSource source, String[] args) throws CommandException {
        if (args.length == 0) {
            throw new IncorrectUsageException(getUsage(source));
        }

        if ("entities".equalsIgnoreCase(args[0])) {
            if (args.length == 1) {
                CarpetProfiler.prepare_entity_report(100);
            } else if (args.length == 2) {
                CarpetProfiler.prepare_entity_report(parseInt(args[1], 20, 24000));
            }
        }

        if ("health".equalsIgnoreCase(args[0])) {
            if (args.length == 1) {
                CarpetProfiler.prepare_tick_report(100);
            } else if (args.length == 2) {
                CarpetProfiler.prepare_tick_report(parseInt(args[1], 20, 24000));
            }
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource source, String[] args, @Nullable BlockPos pos) {
        if (args.length == 1) {
            return suggestMatching(args, "entities", "health");
        } else if (args.length == 2) {
            if ("entities".equalsIgnoreCase(args[0]) || "health".equalsIgnoreCase(args[0])) {
                return suggestMatching(args, "100", "1200");
            }
        }

        return Collections.emptyList();
    }
}
