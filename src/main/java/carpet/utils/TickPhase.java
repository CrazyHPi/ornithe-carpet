package carpet.utils;

public enum TickPhase {
    NULL("PLACEHOLDER", "This is NOT a tick phase", false),

    // @formatter:off
    ASYNC_TASKS       ("Async Tasks",          "Execute async submitted tasks on main thread, mainly player action", false),
    WEATHER_UPDATE    ("Weather Update",       "Update weather timers and the intensity of rain and thunder"),
    SLEEPING          ("Sleeping",             "Player sleeping logic"),
    SPAWNING          ("Natural Spawning",     "Natural Mob Spawning"),
    CHUNK_UNLOAD      ("Chunk Unload",         "Save and unload chunks queued for removal"),
    WORLD_TIME_CHANGE ("World Time Change",    "Advance gametime and daytime of the world"),
    SCHEDULE_TICK     ("Tile Tick",            "Executing tile tick events, including block tile ticks and fluid tile ticks"),
    PLAYER_CHECK_LIGHT("Player Light Check",   "Random light level checks near player"),
    CHUNK_TICK        ("Chunk Tick",           "Update Chunks, including light change, thunder, ice/snow and random ticks"),
    CHUNK_MAP         ("Chunk Map",            "Load chunks, sync chunks(block change) with player"),
    VILLAGE_TICK      ("Village Update",       "Update village, spawning village iron golem"),
    VILLAGE_SIEGE     ("Village Siege",        "Check for village sieges and spawn attacking zombies"),
    PORTAL_CACHE      ("Portal Cache Removal", "Every 100gt, removes cached portal that are unused for 300gt"),
    BLOCK_EVENT       ("Block Events",         "Process queued block events such as piston movement and note block sounds"),
    DRAGON_FIGHT      ("Dragon Fight",         "Update the Ender Dragon fight and the dragon respawn sequence"),
    GLOBAL_ENTITY     ("Global Entity Update", "Update global entities. In 1.12.2, only lightning bolt is in global entity list"),
    ENTITY_UNLOAD     ("Entity Unload",        "Removes entities that got unloaded during Chunk Unloading"),
    PLAYER_ENTITY     ("Server Player Entity", "Serverside only player entity logic"),
    ENTITY_TICK       ("Entity Update",        "Update/remove regular entities except player and lightning bolt"),
    BLOCK_ENTITY      ("Block Entity Update",  "Update block entities such as hoppers"),
    CONNECTION        ("Connection",           "Handle network connections and basic player entity logic", false),
    PLAYER_LIST       ("Player List",          "Update player ping every 601 ticks", false),
    COMMAND_FUNCTION  ("Command Function",     "Run the function specified by the gameLoopFunction rule", false),
    AUTO_SAVE         ("Auto Save",            "Save player data and all worlds every 900 ticks", false),

    ;
    // @formatter:on

    public final String name;
    public final String description;
    public final boolean dimensional;

    TickPhase(String name, String desc) {
        this(name, desc, true);
    }

    TickPhase(String name, String desc, boolean dimensional) {
        this.name = name;
        this.description = desc;
        this.dimensional = dimensional;
    }

    private static TickPhase currentPhase = NULL;

    public static TickPhase current() {
        return currentPhase;
    }

    public void swap() {
        currentPhase = this;
    }
}
