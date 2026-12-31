package carpet.helpers.profiler;

import carpet.utils.TickPhase;

public enum ProfiledPhase {
    ASYNC_TASKS("Async Tasks",
            TickPhase.ASYNC_TASKS),
    SPAWNING("Spawning",
            TickPhase.SPAWNING),
    CHUNK_UNLOAD("Chunk Unload",
            TickPhase.CHUNK_UNLOAD),
    SCHEDULE_TICK("Schedule Ticks",
            TickPhase.SCHEDULE_TICK),
    CHUNK_UPDATE("Chunk Update", "Including chunk ticks and chunk loading",
            TickPhase.CHUNK_TICK,
            TickPhase.CHUNK_MAP),
    VILLAGE("Village Update", "Including village tick and siege",
            TickPhase.VILLAGE_TICK,
            TickPhase.VILLAGE_SIEGE),
    BLOCK_EVENT("Block Events",
            TickPhase.BLOCK_EVENT),
    ENTITY("Entity Updates", "Update all entities and serverside only player logic",
            TickPhase.GLOBAL_ENTITY,
            TickPhase.PLAYER_ENTITY,
            TickPhase.ENTITY_TICK),
    BLOCK_ENTITY("Block Entity",
            TickPhase.BLOCK_ENTITY),
    NETWORKING("Networking", "Handle network connections and basic player entity logic, etc.",
            TickPhase.CONNECTION,
            TickPhase.PLAYER_LIST),
    AUTO_SAVE("Auto Save", "Autosave every 900gt",
            TickPhase.AUTO_SAVE),
    CARPET("Carpet", "Player hud and extensions (If they choose to use carpet's onTick).",
            TickPhase.NULL);

    public final String name;
    public final String description;
    public final TickPhase[] phases;

    ProfiledPhase(String name, TickPhase tickPhase) {
        this(name, tickPhase.description, tickPhase);
    }

    ProfiledPhase(String name, String desc, TickPhase... tickphase) {
        this.name = name;
        this.description = desc;
        this.phases = tickphase;
    }

    public String fullDesc() {
        if (phases.length <= 1) {
            return this.description;
        }
        StringBuilder sb = new StringBuilder("This includes:\n");

        for (TickPhase p : this.phases) {
            sb.append(p.name);
            sb.append(": ");
            sb.append(p.description);
            sb.append("\n");
        }
        sb.delete(sb.length() - 2, sb.length());

        return sb.toString();
    }
}
