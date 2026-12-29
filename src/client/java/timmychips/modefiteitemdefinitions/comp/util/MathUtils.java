package timmychips.modefiteitemdefinitions.comp.util;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MathUtils {
    @Nullable
    public static BlockPos getPos(@Nullable GlobalPos globalPos) {
        return globalPos != null ? globalPos.getPos() : null;
    }

    @Nullable
    public static RegistryKey<World> getDimension(@Nullable GlobalPos globalPos) {
        return globalPos != null ? globalPos.getDimension() : null;
    }

    public static boolean isSameDimension(@Nullable GlobalPos pos1, @Nullable GlobalPos pos2, @Nullable RegistryKey<World> dimension2) {
        if (pos1 == null) return false;

        RegistryKey<World> dim1 = getDimension(pos1);
        RegistryKey<World> dim2 = pos2 != null ? getDimension(pos2) : dimension2;

        return dim1 != null && dim1.equals(dim2);
    }

    public static boolean isValid(@Nullable GlobalPos globalPos) {
        return globalPos != null && getDimension(globalPos) != null && getPos(globalPos) != null;
    }

    // Since Java 21 added Math.clamp; compat with Java 17
    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }
}
