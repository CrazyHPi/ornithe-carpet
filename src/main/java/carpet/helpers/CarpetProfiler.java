package carpet.helpers;

import carpet.utils.Messenger;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CarpetProfiler {
    private static final Object2LongOpenHashMap<String> SECTION_STATS = new Object2LongOpenHashMap<>();
    private static final Object2LongOpenHashMap<Pair<World, Object>> ENTITY_TIMES = new Object2LongOpenHashMap<>();
    private static final Object2LongOpenHashMap<Pair<World, Object>> ENTITY_COUNT = new Object2LongOpenHashMap<>();

    private static final Map<String, String> SECTIONS = new HashMap<>();
    private static final Map<String, String> GENERAL_SECTIONS = new HashMap<>();

    public static int tick_health_requested = 0;
    private static int tick_health_elapsed = 0;
    private static TYPE test_type = TYPE.NONE; //1 for ticks, 2 for entities
    private static long current_tick_start = 0;


    static {
        // @formatter:off
        GENERAL_SECTIONS.put("Network",     "Packet sending, player logins, disconnects, kicks, anti-cheat check for player movement, etc.");
        GENERAL_SECTIONS.put("Autosave",    "Autosave");
        GENERAL_SECTIONS.put("Async Tasks", "Various asynchronous tasks on the server. Mainly chunk generation, chunk saving, etc.");
        GENERAL_SECTIONS.put("Carpet",      "Player hud, and extensions (If they choose to use carpet's onTick).");

        SECTIONS.put("Spawning",                "Spawning of various things. Natural mobs, cats, patrols, wandering traders, phantoms, skeleton horses, etc.");
        SECTIONS.put("Random Ticks",            "Random ticks. Both block random ticks and fluid random ticks.");
        SECTIONS.put("Ticket Manager",          "Chunk ticket manager. Assigning tickets, removing tickets, etc.");
        SECTIONS.put("Unloading",               "POI ticking and chunk unloading.");
        SECTIONS.put("Schedule Ticks",          "Scheduled ticks. Repeaters, observers, redstone torch, water, lava, etc.");
        SECTIONS.put("Block Events",            "Scheduled Block events. Pistons, comparators, block entity events (chests opening/closing), etc.");
        SECTIONS.put("Entities",                "All the entities in the server. Ticking, removing, despawning, dragon fight (if active), etc.");
        SECTIONS.put("Block Entities",          "All the block entities in the server. Removal, ticking, etc.");
        SECTIONS.put("Entities (Client)",       "Entity lag client side. Mostly rendering.");
        SECTIONS.put("Block Entities (Client)", "Block entity lag client side. Mostly rendering.");
        SECTIONS.put("Environment",             "Weather, time, waking up players, water freezing, cauldron filling, snow layers, etc.");
        // @formatter:on
    }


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

    public static ProfilerToken start_section(World world, String name, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.GENERAL || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, name, world);
    }

    public static ProfilerToken start_entity_section(World world, Entity e, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, e, world);
    }

    public static ProfilerToken start_block_entity_section(World world, BlockEntity be, TYPE type) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0)
            return null;
        return new ProfilerToken(type, be, world);
    }

    public static void end_current_section(ProfilerToken tok) {
        if (tick_health_requested == 0L || test_type != TYPE.GENERAL || current_tick_start == 0 || tok == null)
            return;
        long end_time = System.nanoTime();
        if (tok.type == TYPE.GENERAL) {
            World world = tok.world;
            String current_section = (world == null) ?
                    (String) tok.section :
                    String.format("%s.%s%s", world.dimension.getType().getKey(), tok.section, world.isClient ? " (Client)" : "");
            SECTION_STATS.addTo(current_section, end_time - tok.start);
        }
    }

    public static void end_current_entity_section(ProfilerToken tok) {
        if (tick_health_requested == 0L || test_type != TYPE.ENTITY || current_tick_start == 0 || tok == null)
            return;
        long end_time = System.nanoTime();
        Pair<World, Object> section = Pair.of(tok.world, tok.section);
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

        for (String section : GENERAL_SECTIONS.keySet()) {
            double amount = divider * SECTION_STATS.getLong(section);
            if (amount > 0.01) {
                accumulated += SECTION_STATS.getLong(section);
                Messenger.print_server_message(server, Messenger.c(
                        "w " + section + ": ",
                        "^ " + GENERAL_SECTIONS.get(section),
                        String.format("y %.3fms", amount)
                ));
            }
        }

        for (World world : server.worlds) {
            String dimensionId = world.dimension.getType().getKey();
            boolean hasSomethin = false;
            for (String section : SECTIONS.keySet()) {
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
            for (String section : SECTIONS.keySet()) {
                double amount = divider * SECTION_STATS.getLong(dimensionId + "." + section);
                if (amount > 0.01) {
                    boolean cli = section.endsWith("(Client)");
                    if (!cli)
                        accumulated += SECTION_STATS.getLong(dimensionId + "." + section);
                    Messenger.print_server_message(server, Messenger.c(
                            String.format("%s - %s: ", cli ? "gi" : "w", section),
                            "^ " + SECTIONS.get(section),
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

    private static String sectionName(Pair<World, Object> section) {
        String name = "";
        Object o = section.getRight();
        if (o instanceof Entity) {
            name = Entities.getName((Entity) o);
        } else if (o instanceof BlockEntity) {
            name = BlockEntity.getKey(o.getClass().asSubclass(BlockEntity.class)).getPath();
        }

        if (section.getLeft().isClient) {
            name += " (client)";
        }

        return name + " in " + section.getLeft().dimension.getType().getKey();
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
        for (Object2LongMap.Entry<Pair<World, Object>> sectionEntry : sortedByValue(ENTITY_COUNT)) {
            if (++total > 10) break;
            Pair<World, Object> section = sectionEntry.getKey();
            boolean cli = section.getKey().isClient;
            Messenger.print_server_message(server, Messenger.c(
                    String.format("%s - %s: ", cli ? "gi" : "w", sectionName(section)),
                    String.format("%s %.1f", cli ? "di" : "y", 1.0D * sectionEntry.getLongValue() / (tick_health_requested - (cli ? 1 : 0))
                    )
            ));
        }
        Messenger.print_server_message(server, Messenger.c("wb Top 10 CPU hogs:"));
        total = 0;
        for (Object2LongMap.Entry<Pair<World, Object>> sectionEntry : sortedByValue(ENTITY_TIMES)) {
            if (++total > 10) break;
            Pair<World, Object> section = sectionEntry.getKey();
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

    public static class ProfilerToken {
        private final TYPE type;
        private final Object section;
        private final long start;
        private final World world;

        public ProfilerToken(TYPE type, Object section, long start, World world) {
            this.type = type;
            this.section = section;
            this.start = start;
            this.world = world;
        }

        public ProfilerToken(TYPE type, Object section, World world) {
            this(type, section, System.nanoTime(), world);
        }

        public TYPE type() {
            return this.type;
        }

        public Object section() {
            return this.section;
        }

        public long start() {
            return this.start;
        }

        public World world() {
            return this.world;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof ProfilerToken)) {
                return false;
            }
            ProfilerToken other = (ProfilerToken) obj;
            return this.start == other.start
                    && this.type == other.type
                    && Objects.equals(this.section, other.section)
                    && Objects.equals(this.world, other.world);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.type, this.section, this.start, this.world);
        }

        @Override
        public String toString() {
            return "ProfilerToken[type=" + this.type + ", section=" + this.section + ", start=" + this.start + ", world=" + this.world + "]";
        }
    }
}
