package carpet.helpers;


import carpet.utils.Messenger;
import carpet.utils.TickPhase;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface ThrowableSuppression {

    Text getSuppressionMessage();

    String getExceptionName();

    TickPhase getTickPhase();

    class StackOverflowSuppression extends StackOverflowError implements ThrowableSuppression {
        public World world;
        public BlockPos pos;
        public TickPhase crashedPhase;

        public StackOverflowSuppression(String message, World world, BlockPos pos) {
            super(message);
            this.world = world;
            this.pos = pos;
            this.crashedPhase = TickPhase.current();
        }

        @Override
        public Text getSuppressionMessage() {
            return buildMessage(this, world, pos);
        }

        @Override
        public String getExceptionName() {
            return "StackOverflowError";
        }

        @Override
        public TickPhase getTickPhase() {
            return crashedPhase;
        }
    }

    class ClassCastSuppression extends ClassCastException implements ThrowableSuppression {
        public World world;
        public BlockPos pos;
        public TickPhase crashedPhase;

        public ClassCastSuppression(String message, World world, BlockPos pos) {
            super(message);
            this.world = world;
            this.pos = pos;
            this.crashedPhase = TickPhase.current();
        }

        @Override
        public Text getSuppressionMessage() {
            return buildMessage(this, world, pos);
        }

        @Override
        public String getExceptionName() {
            return "ClassCastException";
        }

        @Override
        public TickPhase getTickPhase() {
            return crashedPhase;
        }
    }

    static Text buildMessage(ThrowableSuppression e, World world, BlockPos pos) {
        String exceptionName = e.getExceptionName();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        String dimension = world.dimension.getType().getKey();
        String block = world.getBlockState(pos).getBlock().getName();
        TickPhase phase = e.getTickPhase();
        return Messenger.c(
                "ig You just caused a server crash: ",
                String.format("br %s ", exceptionName),
                String.format("^w %s: %s", exceptionName, e),
                "ig in ",
                Messenger.c(String.format("q %s [%d,%d,%d] ", dimension, x, y, z)),
                String.format("^w Click to teleport to [%d, %d, %d] \nDimension: %s", x, y, z, dimension),
                String.format("?/tp %d %d %d", x, y, z),
                String.format("ig during %s", phase.name),
                String.format("^w Block: %s \n%s: %s", block, phase.name, phase.description)
        );
    }
}
