package timmychips.modefiteitemdefinitions.property.resolver.selectcase;

import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import timmychips.modefiteitemdefinitions.property.handler.SelectPropertyHandler;
import timmychips.modefiteitemdefinitions.property.type.codec.SelectDefinition;

import java.util.Locale;

/**
 * Return current item model transformation mode as lower case string
 */
public class DisplayContextCase implements SelectPropertyHandler {
    private static final String[] MODE_NAMES;

    static {
        ModelTransformationMode[] values = ModelTransformationMode.values();
        MODE_NAMES = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            MODE_NAMES[i] = values[i].asString().toLowerCase(Locale.ROOT);
        }
    }

    @Override
    public String getValue(ItemStack stack, LivingEntity entity, ModelTransformationMode mode, SelectDefinition.Definition definition) {
        return MODE_NAMES[mode.ordinal()];
    }
}
