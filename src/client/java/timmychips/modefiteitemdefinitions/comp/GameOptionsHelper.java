package timmychips.modefiteitemdefinitions.comp;

import net.minecraft.client.option.GameOptions;
import net.minecraft.util.Arm;

public class GameOptionsHelper {
    public static Arm getMainArm(GameOptions options) {
        if (options == null) return Arm.RIGHT;
        Arm arm = options.getMainArm().getValue();
        return arm != null ? arm : Arm.RIGHT;
    }
}
