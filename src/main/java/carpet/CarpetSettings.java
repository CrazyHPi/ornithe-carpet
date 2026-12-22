package carpet;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Rule;
import carpet.api.settings.Validator;
import carpet.api.settings.Validators;
import carpet.utils.Messenger;
import carpet.utils.Translations;
import carpet.validators.ViewDistanceValidator;
import net.minecraft.server.command.source.CommandSource;

import static carpet.api.settings.RuleCategory.*;

public class CarpetSettings {
    /*
          ____
         / ___|  ___   _ __   ___
        | |     / _ \ | '__| / _ \
        | |___ | (_) || |   |  __/
         \____| \___/ |_|    \___|
     */
    // CORE - Central settings important for the carpet mod framework
    @Rule(
            desc = "Sets the language for Carpet",
            categories = FEATURE,
            options = {"en_us", "zh_cn"},
            validators = LanguageValidator.class
    )
    public static String language = "en_us";
    private static class LanguageValidator extends Validator<String> {
        @Override
        public String validate(CommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            if (!Translations.isValidLanguage(newValue)) {
                Messenger.m(source, "r " + newValue + " is not a valid language");
                return null;
            }
            language = newValue;
            Translations.updateLanguage();
            return newValue;
        }
    }

    @Rule(
            desc = "Carpet command permission level",
            categories = CREATIVE,
            validators = CarpetPermissionLevel.class,
            options = {"ops", "0", "2", "4"}
    )
    public static String carpetCommandPermissionLevel = "ops";
    private static class CarpetPermissionLevel extends Validator<String> {
        @Override
        public String validate(CommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            if (source == null || source.canUseCommand(4, source.getName()))
                return newValue;
            return null;
        }

        @Override
        public String description() {
            return "This setting can only be set by admins with op level 4";
        }
    }

    /*
          _____         _
         |_   _|       | |
           | |   _ __  | |_  ___
           | |  | '_ \ | __|/ __|
          _| |_ | | | || |_ \__ \
         |_____||_| |_| \__||___/
     */
    // INTS - This sections contains all the integer fields
    @Rule(
            desc = "Range for block events to be synced to client",
            options = {"4", "64", "256"},
            categories = OPTIMIZATION,
            strict = false,
            validators = Validators.PositiveIn10Bits.class
    )
    public static int blockEventRange = 64;

    @Rule(
            desc = "Custom limit of changed blocks for /fill and /clone",
            options = {"32768", "114514", "1919810", "2147483647"},
            categories = CREATIVE,
            strict = false,
            validators = Validators.NonNegativeNumber.class
    )
    public static int fillLimit = 32768;

    @Rule(
            desc = "Limit for entity collisions per entity per tick, 0 = no limit",
            options = {"0", "20", "100"}, categories = OPTIMIZATION,
            strict = false, validators = Validators.NonNegativeNumber.class
    )
    public static int maxEntityCollisions = 0;

    @Rule(
            desc = "Percentage of online players required to be sleeping to skip night",
            options = {"100", "0", "20"},
            categories = FEATURE,
            strict = false,
            validators = Validators.Percentage.class
    )
    public static int playersSleepingPercentage = 100;

    @Rule(
            desc = "Amount of delay ticks to use a nether portal in creative",
            options = {"1", "40", "80", "72000"},
            categories = CREATIVE,
            strict = false,
            validators = Validators.OneHourMaxDelayLimit.class
    )
    public static int portalCreativeDelay = 1;

    @Rule(
            desc = "Amount of delay ticks to use a nether portal in survival",
            options = {"1", "40", "80", "72000"},
            categories = SURVIVAL,
            strict = false,
            validators = Validators.OneHourMaxDelayLimit.class
    )
    public static int portalSurvivalDelay = 80;

    @Rule(
            desc = "Customizable piston push limit",
            options = {"10", "12", "14", "100"},
            categories = CREATIVE,
            strict = false,
            validators = Validators.PositiveIn10Bits.class
    )
    public static int pushLimit = 12;

    @Rule(
            desc = "Customizable powered rail power range",
            options = {"9", "15", "30"},
            categories = CREATIVE,
            strict = false,
            validators = Validators.PositiveIn10Bits.class
    )
    public static int railPowerLimit = 9;

    @Rule(
            desc = "Customizable maximum # of tile ticks ran per tick",
            options = {"1000", "65536", "2147483647"},
            categories = CREATIVE,
            strict = false,
            validators = Validators.NonNegativeNumber.class
    )
    public static int tileTickLimit = 65536;

	/*
		  ____  _  _               _
		 / ___|| |(_)  ___  _ __  | |_
		| |    | || | / _ \| '_ \ | __|
		| |___ | || ||  __/| | | || |_
		 \____||_||_| \___||_| |_| \__|
	 */
    // CLIENT - This section contains all the client-related settings

    @Rule(
            desc = "Creative No Clip",
            extra = {
                    "On servers it needs to be set on both ",
                    "client and server to function properly.",
                    "Has no effect when set on the server only",
                    "Can allow to phase through walls",
                    "if only set on the carpet client side",
                    "but requires some trapdoor magic to",
                    "allow the player to enter blocks"
            },
            categories = {CREATIVE, CLIENT}
    )
    public static boolean creativeNoClip = false;

    @Rule(
            desc = "smooth client animations with low tps settings",
            extra = "works only in SP, and will slow down players",
            categories = {CREATIVE, SURVIVAL, CLIENT}
    )
    public static boolean smoothClientAnimations = false;

	/*
		 _____  _   _  _____
		|_   _|| \ | ||_   _|
		  | |  |  \| |  | |
		  | |  | |\  |  | |
		  |_|  |_| \_|  |_|
	 */
    // TNT - This section contains all the TNT related settings

    @Rule(desc = "Explosions won't destroy blocks",
            categories = {CREATIVE, TNT})
    public static boolean explosionNoBlockDamage = false;

    @Rule(desc = "TNT doesn't update when placed against a power source",
            categories = {CREATIVE, TNT})
    public static boolean tntDoNotUpdate = false;

    @Rule(desc = "Fix random angle of TNT for debugging; unit in radians, <0 = vanilla behavior",
            categories = {CREATIVE, TNT},
            options = {"-1.0"}, strict = false)
    public static double tntFixedRandomAngle = -1.0;

    @Rule(desc = "Fix random range of TNT to 0.7+0.6*setting, <0 = vanilla behavior",
            categories = {CREATIVE, TNT},
            options = {"-1.0"}, strict = false,
            validators = Validators.OptionalProbability.class)
    public static float tntFixedRandomRange = -1.0f;

    @Rule(desc = "Changes default tnt fuse.",
            categories = {CREATIVE, TNT},
            validators = Validators.NonNegativeNumber.class,
            options = {"70", "80", "100"},
            strict = false)
    public static int tntFuseLength = 80;

    @Rule(desc = "TNT no longer receives initial momentum", categories = {TNT, YEET})
    public static boolean yeetTntInitialMotion = false;

    /*
         ____                        _         _    _
        |  _ \   ___   _ __   _   _ | |  __ _ | |_ (_)  ___   _ __
        | |_) | / _ \ | '_ \ | | | || | / _` || __|| | / _ \ | '_ \
        |  __/ | (_) || |_) || |_| || || (_| || |_ | || (_) || | | |
        |_|     \___/ | .__/  \__,_||_| \__,_| \__||_| \___/ |_| |_|
                      |_|
     */
    // POPULATION - This section contains population/population suppression/async exploit
    //              related rules
    @Rule(desc = "Updating a beacon with redstone power sends an async NC and PP update each",
            categories = {CREATIVE, POPULATION})
    public static boolean asyncBeaconUpdate = false;

    @Rule(desc = "Async world modification no longer mess up internal states of player chunk map",
            categories = {CREATIVE, POPULATION})
    public static boolean asyncPacketSyncing = false;

    @Rule(desc = "Chunk map no longer throws a possible CME with an async line running - infamous 8001gt crash",
            categories = {CREATIVE, POPULATION, TWEAK})
    public static boolean fixAsyncChunkMapCrash = false;

    @Rule(desc = "Instant fall, the global flag turned on by suppression any part of a population",
            categories = {CREATIVE, POPULATION})
    public static boolean instantFall = false;

    @Rule(desc = "Instant tile ticks, the dimensional flag turned on by suppressing a populating liquid pocket",
            categories = {CREATIVE, POPULATION},
            strict = true,
            options = {"none", "overworld_false", "overworld_true", "nether_false", "nether_true",
                    "end_false", "end_true", "all_true", "all_false"})
    public static String instantTileTicks = "none";

    @Rule(desc = "Redstone power, the global flag turned off by suppressing a population caused by an RS dust power check",
            categories = {CREATIVE, POPULATION})
    public static boolean redstonePower = true;


    /*
          ____                     _    _
         / ___| _ __   ___   __ _ | |_ (_)__   __  ___
        | |    | '__| / _ \ / _` || __|| |\ \ / / / _ \
        | |___ | |   |  __/| (_| || |_ | | \ V / |  __/
         \____||_|    \___| \__,_| \__||_|  \_/   \___|
     */
    // CREATIVE - This sections contains rule solely for the purpose of creative mode testing and should never be on
    //            for survival servers
    @Rule(desc = "Controls the circumstances in which dispensers don't consume items when firing",
            categories = CREATIVE,
            options = {"off", "wool", "all"})
    public static String dispenserNoItemCost = "off";

    @Rule(desc = "Controls the circumstances in which droppers don't consume items when firing",
            categories = CREATIVE,
            options = {"off", "wool", "all"})
    public static String dropperNoItemCost = "off";

    @Rule(desc = "fill/clone/setblock and structure blocks cause block updates",
            categories = CREATIVE,
            extra = {
                    "When false, placed blocks skip onAdded/onRemoved and neighbor/observer updates",
                    "/clone doesn't copy scheduled ticks",
                    "/fill destroy and /clone move still send neighbor updates",
            })
    public static boolean fillUpdates = true;

    @Rule(desc = "Controls the circumstances in which hoppers don't consume items when transferring out",
            categories = CREATIVE,
            options = {"off", "wool", "all"})
    public static String hopperNoItemCost = "off";

    @Rule(desc = "/tp will teleport the players across dimensions", categories = CREATIVE)
    public static boolean tpAcrossDimensions = false;

    @Rule(
            desc = "Powered emerald ore throws an exception on block update",
            categories = CREATIVE,
            strict = true,
            options = {"false", "true", "StackOverflowError", "ClassCastException"}
    )
    public static String oreUpdateSuppressor = "false";

    @Rule(
            desc = "Players can flip and rotate blocks when holding cactus",
            extra = {
                    "Placing block while holding cactus offhand will flip block rotation",
                    "Doesn't cause block updates when rotated/flipped",
                    "Applies to pistons, observers, droppers, repeaters, stairs, glazed terracotta etc...",
            },
            categories = {CREATIVE, SURVIVAL, FEATURE}
    )
    public static boolean flippinCactus = false;

    @Rule(desc = "Changes the view distance of the server.",
            extra = "Set to 0 to not override the value in server settings",
            categories = CREATIVE,
            options = {"0", "10", "12", "16", "32", "64"},
            validators = ViewDistanceValidator.class
    )
    public static int viewDistance = 0;

    @Rule(
            desc = "Allows players to place blocks inside entity's.",
            categories = CREATIVE
    )
    public static boolean ignoreEntityWhenPlacing = false;

    @Rule(
            desc = "Changes size of spawn chunks",
            extra = {
                    "Defines new spawn chunk radius",
                    "setting it to 0 - disables spawn chunks"
            },
            categories = CREATIVE,
            options = {"0", "8"},
            validators = Validators.NonNegativeNumber.class
    )
    public static int spawnChunksSize = 8;


    /*
         _____                         _
        |_   _|__      __  ___   __ _ | | __
          | |  \ \ /\ / / / _ \ / _` || |/ /
          | |   \ V  V / |  __/| (_| ||   <
          |_|    \_/\_/   \___| \__,_||_|\_\
     */
    // TWEAK - This section contains fixes to unintuitive/inconvenient vanilla features
    //         that may be somewhat survival-oriented
    @Rule(desc = "Flexible/accurate block placement places blocks in a precise direction", categories = FEATURE)
    public static boolean accurateBlockPlacement = false;

    @Rule(desc = "Clicking on a cake always eats a slice",
            categories = TWEAK)
    public static boolean cakeAlwaysEat = false;

    @Rule(desc = "Whether observers pulse once when placed by a player",
            categories = {SURVIVAL, TWEAK})
    public static boolean observerInitialPulse = true;

    @Rule(desc = "Parrots don't get of your shoulders until you receive proper damage",
            categories = {SURVIVAL, TWEAK})
    public static boolean persistentParrots = false;

    @Rule(desc = "Allow placing of pumpkins and fence gates mid-air",
            categories = {SURVIVAL, TWEAK})
    public static boolean relaxedBlockPlacement = false;

	/*
		__   __             _
		\ \ / /  ___   ___ | |_
		 \ V /  / _ \ / _ \| __|
		  | |  |  __/|  __/| |_
		  |_|   \___| \___| \__|
	 */
    // YEET - Radical changes often totally disabling certain important features from the game,
    //        oriented for debugging purposes that should only be set to a non-default value
    //        for short intervals

    @Rule(desc = "Rule controlling quasi-connectivity", categories = YEET)
    public static boolean quasiConnectivity = true;

    @Rule(desc = "Prevents all onRemoved() calls", categories = YEET, extra = {
            "Containers don't drop items, redstone doesn't depower neighbors, piston heads don't break their base",
            "Block entities are left behind and can crash the server (CCE)",
    })
    public static boolean yeetRemovalUpdates = false;

    @Rule(desc = "Prevents all onAdded() calls", categories = YEET, extra = {
            "Redstone wire doesn't update neighbors, pistons don't check for power, sand doesn't fall",
    })
    public static boolean yeetInitialUpdates = false;

    @Rule(desc = "Prevents all comparator updates", categories = YEET)
    public static boolean yeetComparatorUpdates = false;

    @Rule(desc = "Prevents all neighbor updates", categories = YEET)
    public static boolean yeetNeighborUpdates = false;

    @Rule(desc = "Prevents all observer updates", categories = YEET)
    public static boolean yeetObserverUpdates = false;

	/*
		 _____               _
		|  ___|  ___   __ _ | |_  _   _  _ __   ___
		| |_    / _ \ / _` || __|| | | || '__| / _ \
		|  _|  |  __/| (_| || |_ | |_| || |   |  __/
		|_|     \___| \__,_| \__| \__,_||_|    \___|
	 */
    // FEATURE - This section contains added non-vanilla features that does not belong to a preceding category

    @Rule(desc = "Note blocks have exact 1.13 behavior", categories = FEATURE)
    public static boolean flattenedNoteBlocks = false;

    @Rule(desc = "Block entities can be pushed or pulled by pistons", categories = FEATURE)
    public static boolean movableBlockEntities = false;

    @Rule(desc = "Players absorb XP instantly, without delay", categories = FEATURE)
    public static boolean xpNoCooldown = false;

    @Rule(desc = "Gbhs sgnf sadsgras fhskdpri!!!", categories = EXPERIMENTAL)
    public static boolean superSecretSetting = false;

    @Rule(desc = "Fixes the elytra check like in 1.15, players don't have to fall to deploy elytra", categories = BUGFIX, extra = {
            "Requires matching client fix, vanilla client still only deploys elytra while falling",
    })
    public static boolean elytraCheckFix = false;

    @Rule(desc = "Fix client-side ghost blocks when instant mining, like in 1.13", categories = BUGFIX)
    public static boolean miningGhostBlocksFix = false;

    @Rule(desc = "Prevents players from rubberbanding when moving too fast", categories = SURVIVAL)
    public static boolean antiCheatSpeed = false;

    @Rule(
            desc = "hoppers pointing to wool will count items passing through them",
            extra = {
                    "Enables /counter command, and actions while placing red and green carpets on wool blocks",
                    "Use /counter <color?> reset to reset the counter, and /counter <color?> to query",
                    "In survival, place green carpet on same color wool to query, red to reset the counters",
                    "Counters are global and shared between players, 16 channels available",
                    "Items counted are destroyed, count up to one stack per tick per hopper"
            },
            categories = {COMMAND, CREATIVE, FEATURE}
    )
    public static boolean hopperCounters = false;

    @Rule(desc = "Items thrown into a cactus will count items that are destroyed in them.", categories = {CREATIVE})
    public static boolean cactusCounter = false;

    @Rule(
            desc = "HUD update interval",
            categories = FEATURE,
            options = {"1", "5", "20", "100"},
            validators = Validators.PositiveIn10Bits.class
    )
    public static int hudUpdateInterval = 20;

    @Rule(desc = "Mining blocks while sneaking and subscribed to /log carefulBreak will place them in your inventory ", categories = FEATURE)
    public static boolean carefulBreak = false;

    @Rule(desc = "Pickaxe mines Piston and Glass faster, hoe mines Sponge, Hay Bale, Leaves, Nether Wart blocks faster and takes damage.",
        extra = {
            "Pickaxes are effective on pistons in 1.16",
            "Hoes are tool items in 1.16",
        },
        categories = {SURVIVAL, FEATURE})
    public static boolean missingTools = false;

    @Rule(
            desc = "Removes the dimension loading where after 300 gameticks all entitys freeze without players.",
            categories = FEATURE
    )
    public static boolean dimensionLoading = false;

    @Rule(
            desc = "Halve the delay of redstone repeaters upon a redstone ore",
            categories = FEATURE
    )
    public static boolean repeaterHalfDelay = false;

    @Rule(
            desc = "Fixes updates suppression causing server crashes.",
            categories = FEATURE
    )
    public static boolean updateSuppressionCrashFix = false;

    @Rule(
            desc = "Replace player triggered update suppression stack trace with single line error message.",
            categories = FEATURE
    )
    public static boolean updateSuppressionStackTrace = true;

    @Rule(
            desc = "Init the CrashReport class to avoid crash by crash report.",
            extra = "Enabled by default.",
            categories = BUGFIX
    )
    public static boolean crashReportFix = true;

    /*
       ____                                          _
      / ___|___  _ __ ___  _ __ ___   __ _ _ __   __| |
     | |   / _ \| '_ ` _ \| '_ ` _ \ / _` | '_ \ / _` |
     | |__| (_) | | | | | | | | | | | (_| | | | | (_| |
      \____\___/|_| |_| |_|_| |_| |_|\__,_|_| |_|\__,_|
     */
    // COMMAND
    @Rule(
            desc = "Enables /chunk command",
            extra = {
                    "chunk info command"
            },
            categories = {COMMAND, CREATIVE, FEATURE, POPULATION},
            validators = CarpetPermissionLevel.class,
            options = {"true", "false", "ops", "0", "2", "4"}
    )
    public static String commandChunk = "false";

    @Rule(
            desc = "Enables /tick command to control game clocks",
            categories = {CREATIVE, COMMAND},
            validators = CarpetPermissionLevel.class,
            options = {"ops", "0", "2", "4"}
    )
    public static String commandTick = "ops";

    @Rule(
            desc = "Enables /profile command to monitor game performance",
            extra = {
                    "subset of /tick command capabilities",
                    "can use different permission level then /tick",
                    "enabled to everyone by default"
            },
            categories = COMMAND,
            validators = CarpetPermissionLevel.class,
            options = {"ops", "0", "2", "4"}
    )
    public static String commandProfile = "0";

    @Rule(desc = "Enables /log command to monitor events via chat and overlays", categories = COMMAND)
    public static String commandLog = "true";

    @Rule(
            desc = "Enables /player command to control/spawn players",
            categories = {COMMAND, CREATIVE, FEATURE},
            validators = CarpetPermissionLevel.class,
            options = {"ops", "0", "2", "4"}
    )
    public static String commandPlayer = "ops";

    @Rule(desc = "Removes skins from fake players", categories = {CREATIVE, SURVIVAL})
    public static boolean removeFakePlayerSkins = false;

    @Rule(desc = "Reloads fake players on server startup that were loaded before server shutdown.", categories = FEATURE)
    public static boolean reloadFakePlayers = false;

    @Rule(desc = "Allows fake players to gain stats.", categories = FEATURE)
    public static boolean fakePlayerStats = false;
}
