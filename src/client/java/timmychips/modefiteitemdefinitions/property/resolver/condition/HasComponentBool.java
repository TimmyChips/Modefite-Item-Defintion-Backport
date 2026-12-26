package timmychips.modefiteitemdefinitions.property.resolver.condition;

import com.mojang.logging.LogUtils;
//import net.minecraft.component.ComponentChanges;
//import net.minecraft.component.ComponentType;
import net.minecraft.nbt.NbtCompound;
import timmychips.modefiteitemdefinitions.comp.ComponentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import timmychips.modefiteitemdefinitions.property.handler.ConditionPropertyHandler;
import timmychips.modefiteitemdefinitions.property.resolver.ResolveRecursive;
import timmychips.modefiteitemdefinitions.property.type.codec.ConditionDefinition;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Returns if component item sub predicate value matches specified value
public class HasComponentBool implements ConditionPropertyHandler {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> WARNED_MODELS = ResolveRecursive.WARNED_MODELS;
    private static final Map<String, ComponentType<?>> COMPONENT_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> INVALID_COMPONENTS = ConcurrentHashMap.newKeySet();

    private static boolean hasComponent(ItemStack stack, ComponentType<?> componentType) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && componentType.isIn(nbt);
    }

    @Override
    public boolean getValue(ItemStack stack, LivingEntity entity, ConditionDefinition definition) {
        String component = definition.component(); // Specified component string from items definition
        if (component == null) return false;

        ComponentType<?> componentType = COMPONENT_CACHE.get(component);
        if (componentType == null) {
            if (INVALID_COMPONENTS.contains(component)) return false;

            Identifier componentId = Identifier.tryParse(component);
            if (componentId == null) {
                INVALID_COMPONENTS.add(component);
                String key = stack.getItem().toString() + "|" + "minecraft:has_component";
                if (WARNED_MODELS.add(key)) LOGGER.warn("Invalid component predicate ID '{}'", component);
                return false;
            }

            componentType = ComponentType.get(componentId);
            if (componentType == null) {
                INVALID_COMPONENTS.add(component);
                String key = stack.getItem().toString() + "|" + "minecraft:has_component";
                if (WARNED_MODELS.add(key)) LOGGER.warn("Unknown component predicate componentType '{}'", componentId);
                return false;
            }
            COMPONENT_CACHE.put(component, componentType);
        }

        // In 1.20.1, all NBT entries present on an ItemStack are non-default additions;
        // checking componentType.isIn(nbt) directly avoids deep-copying the entire NBT every frame.
        return hasComponent(stack, componentType);
    }
}
//aaa