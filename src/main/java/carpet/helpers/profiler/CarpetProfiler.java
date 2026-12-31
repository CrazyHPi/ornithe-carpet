package carpet.helpers.profiler;

import carpet.utils.Messenger;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CarpetProfiler {
    private static final Object2LongOpenHashMap<String> SECTION_STATS = new Object2LongOpenHashMap<>();
    private static final Object2LongOpenHashMap<Pair<World, Class<?>>> ENTITY_TIMES = new Object2LongOpenHashMap<>();
    private static final Object2LongOpenHashMap<Pair<World, Class<?>>> ENTITY_COUNT = new Object2LongOpenHashMap<>();

    private static final List<ProfiledPhase> SERVER_PHASE = ImmutableList.of(
            ProfiledPhase.ASYNC_TASKS,
            ProfiledPhase.NETWORKING,
            ProfiledPhase.AUTO_SAVE,
            ProfiledPhase.CARPET
    );

    private static final List<ProfiledPhase> WORLD_PHASE = Arrays.stream(ProfiledPhase.values())
            .filter(p -> !SERVER_PHASE.contains(p))
            .collect(Collectors.toList());

    public static int tick_health_requested = 0;
    private static int tick_health_elapsed = 0;
    private static TYPE test_type = TYPE.NONE; //1 for ticks, 2 for entities
    private static long current_tick_start = 0;


    public static void prepare_tick_report(int ticks) {
        //maybe add so it only spams the sending player, but honestly - all may want to see it
        SECTION_STATS.clear(); // everything then defaults to 0
        ENTITY_COUNT.clear();
        ENTITY_TIMES.clear();
        test_type = TYPE.GENERAL;

        tick_health_elapsed = ticks;
        tick_health_requested = ticks;
        current_tick_start = 0L;

    }

    public static void prepare_entity_report(int ticks) {
        //maybe add so it only spams the sending player, but honestly - all may want to see it
        SECTION_STATS.clear();
        ENTITY_COUNT.clear();
        ENTITY_TIMES.clear();
        test_type = TYPE.ENTITY;
        tick_health_elapsed = ticks;
        tick_health_requested = ticks;
        current_tick_start = 0L;
    }

    public static ProfilerToken start_section(World world, ProfiledPhase phase, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.GENERAL || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, phase, world);
    }

    public static ProfilerToken start_entity_section(World world, Entity e, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, e.getClass(), world);
    }

    public static ProfilerToken start_block_entity_section(World world, BlockEntity be, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, be.getClass(), world);
    }

    public static void end_current_section(ProfilerToken tok) {
        if (tick_health_requested == 0L || test_type != TYPE.GENERAL || current_tick_start == 0 || tok == null)
            return;
        long end_time = System.nanoTime();
        if (tok.type == TYPE.GENERAL) {
            World world = tok.world;
            ProfiledPhase phase = (ProfiledPhase) tok.section;
            String current_section = (world == null) ?
                    phase.name :
                    String.format("%s.%s%s", world.dimension.getType().getKey(), phase.name, world.isClient ? " (Client)" : "");
            SECTION_STATS.addTo(current_section, end_time - tok.start);
        }
    }

    public static void end_current_entity_section(ProfilerToken tok) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0 || tok == null)
            return;
        long end_time = System.nanoTime();

        Pair<World, Class<?>> section = Pair.of(tok.world, (Class<?>) tok.section);
        ENTITY_TIMES.addTo(section, end_time - tok.start);
        ENTITY_COUNT.addTo(section, 1);
    }

    public static void start_tick_profiling() {
        current_tick_start = System.nanoTime();
    }

    public static void end_tick_profiling(MinecraftServer server) {
        if (current_tick_start == 0L)
            return;
        SECTION_STATS.addTo("tick", System.nanoTime() - current_tick_start);
        tick_health_elapsed--;
        if (tick_health_elapsed <= 0) {
            finalize_tick_report(server);
        }
    }

    public static void finalize_tick_report(MinecraftServer server) {
        if (test_type == TYPE.GENERAL)
            finalize_tick_report_for_time(server);
        if (test_type == TYPE.ENTITY)
            finalize_tick_report_for_entities(server);
        cleanup_tick_report();
    }

    public static void cleanup_tick_report() {
        SECTION_STATS.clear();
        ENTITY_TIMES.clear();
        ENTITY_COUNT.clear();
        test_type = TYPE.NONE;
        tick_health_elapsed = 0;
        tick_health_requested = 0;
        current_tick_start = 0L;

    }

    public static void finalize_tick_report_for_time(MinecraftServer server) {
        //print stats

        long total_tick_time = SECTION_STATS.getLong("tick");
        double divider = 1.0D / tick_health_requested / 1000000;
        Messenger.print_server_message(server, Messenger.c("w "));
        Messenger.print_server_message(server, Messenger.c(
                "wb Average tick time: ", String.format("yb %.3fms", divider * total_tick_time)
        ));
        long accumulated = 0L;

        for (ProfiledPhase phase : SERVER_PHASE) {
            String section = phase.name;
            double amount = divider * SECTION_STATS.getLong(section);
            if (amount > 0.01) {
                accumulated += SECTION_STATS.getLong(section);
                Messenger.print_server_message(server, Messenger.c(
                        "w " + section + ": ",
                        "^ " + phase.fullDesc(),
                        String.format("y %.3fms", amount)
                ));
            }
        }

        for (World world : server.worlds) {
            String dimensionId = world.dimension.getType().getKey();
            boolean hasSomethin = false;
            for (ProfiledPhase phase : WORLD_PHASE) {
                String section = phase.name;
                double amount = divider * SECTION_STATS.getLong(dimensionId + "." + section);
                if (amount > 0.01) {
                    hasSomethin = true;
                    break;
                }
            }
            if (!(hasSomethin)) {
                continue;
            }
            Messenger.print_server_message(server,
                    Messenger.c("wb " + dimensionId + ":")
            );

            for (ProfiledPhase phase : WORLD_PHASE) {
                String section = phase.name;
                double amount = divider * SECTION_STATS.getLong(dimensionId + "." + section);
                if (amount > 0.01) {
                    boolean cli = section.endsWith("(Client)");
                    if (!cli)
                        accumulated += SECTION_STATS.getLong(dimensionId + "." + section);
                    Messenger.print_server_message(server, Messenger.c(
                            String.format("%s - %s: ", cli ? "gi" : "w", section),
                            "^ " + phase.fullDesc(),
                            String.format("%s %.3fms", cli ? "di" : "y", amount)
                    ));
                }
            }
        }

        long rest = total_tick_time - accumulated;

        Messenger.print_server_message(server, Messenger.c(
                String.format("gi The Rest, whatever that might be: %.3fms", divider * rest)
        ));
    }

    private static String sectionName(Pair<World, Class<?>> section) {
        World world = section.getLeft();
        Class<?> type = section.getRight();
        String name = null;

        if (PlayerEntity.class.isAssignableFrom(type)) {
            name = "Player";
        } else if (Entity.class.isAssignableFrom(type)) {
            name = Entities.getName(Entities.getId(type.asSubclass(Entity.class)));
        } else if (BlockEntity.class.isAssignableFrom(type)) {
            name = BlockEntity.getKey(type.asSubclass(BlockEntity.class)).getPath();
        }

        if (name == null) {
            name = type.getSimpleName();
        }
        if (world.isClient) {
            name += " (client)";
        }

        return name + " in " + world.dimension.getType().getKey();
    }

    public static void finalize_tick_report_for_entities(MinecraftServer server) {

        long total_tick_time = SECTION_STATS.getLong("tick");
        double divider = 1.0D / tick_health_requested / 1000000;
        double divider_1 = 1.0D / (tick_health_requested - 1) / 1000000;
        Messenger.print_server_message(server, Messenger.c("w "));
        Messenger.print_server_message(server, Messenger.c(
                "wb Average tick time: ", String.format("yb %.3fms", divider * total_tick_time)
        ));
        SECTION_STATS.removeLong("tick");
        Messenger.print_server_message(server, Messenger.c("wb Top 10 counts:"));
        int total = 0;
        for (Object2LongMap.Entry<Pair<World, Class<?>>> sectionEntry : sortedByValue(ENTITY_COUNT)) {
            if (++total > 10) break;
            Pair<World, Class<?>> section = sectionEntry.getKey();
            boolean cli = section.getKey().isClient;
            Messenger.print_server_message(server, Messenger.c(
                    String.format("%s - %s: ", cli ? "gi" : "w", sectionName(section)),
                    String.format("%s %.1f", cli ? "di" : "y", 1.0D * sectionEntry.getLongValue() / (tick_health_requested - (cli ? 1 : 0))
                    )
            ));
        }
        Messenger.print_server_message(server, Messenger.c("wb Top 10 CPU hogs:"));
        total = 0;
        for (Object2LongMap.Entry<Pair<World, Class<?>>> sectionEntry : sortedByValue(ENTITY_TIMES)) {
            if (++total > 10) break;
            Pair<World, Class<?>> section = sectionEntry.getKey();
            boolean cli = section.getKey().isClient;
            Messenger.print_server_message(server, Messenger.c(
                    String.format("%s - %s: ", cli ? "gi" : "w", sectionName(section)),
                    String.format("%s %.2fms", cli ? "di" : "y", (cli ? divider : divider_1) * sectionEntry.getLongValue()
                    )
            ));
        }
    }

    private static <T> Iterable<Object2LongMap.Entry<T>> sortedByValue(Object2LongMap<T> mapToSort) {
        return () -> mapToSort
                .object2LongEntrySet()
                .stream()
                .sorted(Comparator.<Object2LongMap.Entry<T>>comparingLong(Object2LongMap.Entry::getLongValue).reversed())
                .iterator();
    }


    public enum TYPE {
        NONE,
        GENERAL,
        ENTITY,
        TILEENTITY;
    }
}
