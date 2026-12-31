package carpet.helpers.profiler;

import net.minecraft.world.World;

import java.util.Objects;


public class ProfilerToken {
    public final CarpetProfiler.TYPE type;
    public final Object section;
    public final long start;
    public final World world;

    public ProfilerToken(CarpetProfiler.TYPE type, Object section, long start, World world) {
        this.type = type;
        this.section = section;
        this.start = start;
        this.world = world;
    }

    public ProfilerToken(CarpetProfiler.TYPE type, Object section, World world) {
        this(type, section, System.nanoTime(), world);
    }

    public CarpetProfiler.TYPE type() {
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
