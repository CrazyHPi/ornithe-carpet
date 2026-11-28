package carpet.validators;

import carpet.CarpetServer;
import carpet.api.settings.CarpetRule;
import carpet.api.settings.Validator;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;


public class SpawnChunkModifier extends Validator<Integer> {
    @Override
    public Integer validate(@Nullable CommandSource source, CarpetRule<Integer> changingRule, Integer newValue, String userInput) {
        if (newValue < 0) {
            return null;
        }

        if (newValue > 0) {
            loadSpawnChunk(newValue);
        }
        return newValue;
    }

    public static void loadSpawnChunk(int radius) {
        if (CarpetServer.minecraftServer == null || CarpetServer.minecraftServer.worlds == null) {
            return;
        }

        World world = CarpetServer.minecraftServer.worlds[0];
        BlockPos spawn = world.getSpawnPoint();
        int spawnChunkX = spawn.getX() >> 4;
        int spawnChunkZ = spawn.getZ() >> 4;

        for (int x = spawnChunkX - radius; x <= spawnChunkX + radius; x++) {
            for (int z = spawnChunkZ - radius; z <= spawnChunkZ + radius; z++) {
                world.getChunkSource().getChunk(x, z);
            }
        }
    }

    @Override
    public String description() {
        return "Spawn chunk radius must be a positive number";
    }
}
