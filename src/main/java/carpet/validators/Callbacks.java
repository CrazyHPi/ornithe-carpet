package carpet.validators;

import carpet.CarpetServer;
import carpet.api.settings.CarpetRule;
import carpet.api.settings.SettingsManager;
import carpet.mixins.accessor.ChunkMapA;
import carpet.mixins.accessor.RedstoneWireBlockA;
import carpet.mixins.accessor.ServerWorldA;
import carpet.mixins.accessor.WorldA;
import com.google.common.collect.Sets;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Callbacks {

    @FunctionalInterface
    public interface RuleCallback<T> {
        void execute(CommandSource source, CarpetRule<?> rule, T value, String userInput);
    }

    // key: String mush match a carpet rule name
    // called only when rule value changed
    private static final Map<String, RuleCallback<?>> ruleChangeHandler = new HashMap<>();
    // always called when rule value set
    private static final Map<String, RuleCallback<?>> ruleSetHandler = new HashMap<>();

    @SuppressWarnings("unchecked")
    private static <T> void observeRule(Map<String ,RuleCallback<?>> handler, CommandSource source, CarpetRule<T> rule, String userInput) {
        RuleCallback<T> callback = (RuleCallback<T>) handler.get(rule.name());
        if (callback != null) {
            callback.execute(source, rule, rule.value(), userInput);
        }
    }

    public static void registerObserver(SettingsManager sm) {
        sm.registerRuleObserver((source, changedRule, userInput) -> observeRule(ruleChangeHandler, source, changedRule, userInput));
        sm.registerRuleSetObserver(((source, changedRule, userInput) -> observeRule(ruleSetHandler, source, changedRule, userInput)));
    }

    public static final RuleCallback<Integer> spawnChunkSize = (source, rule, radius, userInput) -> {
        if (radius < 1) {
            return;
        }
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
    };

    public static final RuleCallback<Boolean> chunkMapCrashFix = (source, rule, crashFix, userInput) -> {
        if (CarpetServer.minecraftServer == null || CarpetServer.minecraftServer.worlds == null) {
            return;
        }
        for (ServerWorld world : CarpetServer.minecraftServer.worlds) {
            if (world == null) {
                continue;
            }
            fixChunkMap(((ServerWorldA) world).getChunkMap(), crashFix);
        }
    };

    private static void fixChunkMap(ChunkMap chunkMap, boolean crashFix) {
        Set<ChunkHolder> oldDirty = ((ChunkMapA) chunkMap).getDirty();
        Set<ChunkHolder> newDirty = crashFix ? Sets.newConcurrentHashSet() : Sets.newHashSet();
        newDirty.addAll(oldDirty);
        ((ChunkMapA) chunkMap).setDirty(newDirty);
    }

    public static final RuleCallback<Integer> viewDistance = (source, rule, value, userInput) -> {
        MinecraftServer server = source.getServer();
        if (server == null || !server.isDedicated()) {
            return;
        }
        int viewDistance = value >= 2 ? value : ((DedicatedServer) server).getIntProperty("view-distance", 10);
        if (viewDistance != server.getPlayerManager().getViewDistance()) {
            server.getPlayerManager().updateViewDistance(viewDistance);
        }
    };

    public static final RuleCallback<Boolean> instantFall = (source, rule, value, userInput) -> FallingBlock.fallImmediately = value;

    public static final RuleCallback<String> instantTileTicks = (source, rule, value, userInput) -> {
        if ("none".equals(value) || source.getServer() == null) {
            return;
        }
        if (!value.contains("_")) {
            return;
        }

        boolean flag = value.endsWith("true");
        ServerWorld[] worlds = source.getServer().worlds;
        switch (value.split("_")[0]) {
            case "overworld": apply(worlds[0], flag); break;
            case "nether":    apply(worlds[1], flag); break;
            case "end":       apply(worlds[2], flag); break;
            case "all":
                for (ServerWorld world : worlds) apply(world, flag);
                break;
        }
    };

    private static void apply(ServerWorld world, boolean value) {
        if (world != null) ((WorldA) world).setDoTicksImmediately(value);
    }

    public static final RuleCallback<Boolean> redstonePower = (source, rule, value, userInput) -> ((RedstoneWireBlockA) Blocks.REDSTONE_WIRE).setShouldSignal(value);



    static {
        ruleChangeHandler.put("spawnChunksSize", spawnChunkSize);
        ruleChangeHandler.put("fixAsyncChunkMapCrash", chunkMapCrashFix);
        ruleChangeHandler.put("viewDistance", viewDistance);

        ruleSetHandler.put("instantFall", instantFall);
        ruleSetHandler.put("instantTileTicks", instantTileTicks);
        ruleSetHandler.put("redstonePower", redstonePower);
    }
}
