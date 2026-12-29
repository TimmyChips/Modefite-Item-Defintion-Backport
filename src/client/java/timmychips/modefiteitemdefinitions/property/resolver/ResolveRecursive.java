package timmychips.modefiteitemdefinitions.property.resolver;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import timmychips.modefiteitemdefinitions.bakedmodels.CompositeItemModel;
import timmychips.modefiteitemdefinitions.bakedmodels.EmptyItemModel;
import timmychips.modefiteitemdefinitions.property.type.codec.*;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ResolveRecursive {

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Set<String> WARNED_MODELS = ConcurrentHashMap.newKeySet();

    /** Lazily fetch the baked model manager */
    private static FabricBakedModelManager getBakedModelManager() {
        return MinecraftClient.getInstance().getBakedModelManager();
    }

    /** Fetch missing model safely */
    public static BakedModel getMissingModel() {
        return MinecraftClient.getInstance().getBakedModelManager().getMissingModel();
    }

    /**
     * Resolves a definition recursively into a baked model.
     */
    public static Optional<BakedModel> resolve(ItemModelDefinition def, ModelTransformationMode renderMode, ItemStack stack, LivingEntity entity) {
        return Optional.ofNullable(resolveRaw(def, renderMode, stack, entity));
    }

    /**
     * Allocation-free recursive resolution returning BakedModel directly or null.
     */
    @Nullable
    public static BakedModel resolveRaw(ItemModelDefinition def, ModelTransformationMode renderMode, ItemStack stack, LivingEntity entity) {
        if (def == null) return null;
        if (renderMode == null) renderMode = ModelTransformationMode.GUI;

        if (def instanceof ModelDefinition model) {
            return getBakedModelManager().getModel(model.model());

        } else if (def instanceof EmptyModelDefinition) {
            return EmptyItemModel.INSTANCE;

        } else if (def instanceof CompositeModelDefinition composite) {
            if (composite.models().isEmpty()) return missingFallbackModelRaw(stack, null, composite.type());
            return new CompositeItemModel(composite.models(), renderMode, stack, entity);

        } else if (def instanceof SelectDefinition.Definition select) {
            String propertyValue = SelectValueResolver.evaluate(select.property(), renderMode, select, stack, entity);

            if (propertyValue != null) {
                var cases = select.cases();
                for (int i = 0; i < cases.size(); i++) {
                    SelectDefinition.Case<String> c = cases.get(i);
                    if (c.when().contains(propertyValue)) {
                        return resolveRaw(c.model(), renderMode, stack, entity);
                    }
                }
            }

            return select.fallback() != null
                    ? resolveRaw(select.fallback(), renderMode, stack, entity)
                    : missingFallbackModelRaw(stack, select.property(), select.type());

        } else if (def instanceof ConditionDefinition cond) {
            boolean result = ConditionValueResolver.evaluate(cond.property(), stack, entity, cond);
            return result
                    ? resolveRaw(cond.on_true(), renderMode, stack, entity)
                    : resolveRaw(cond.on_false(), renderMode, stack, entity);

        } else if (def instanceof RangeDispatchDefinition.Definition range) {
            float value = RangeDispatchValueResolver.evaluate(range.property(), range.scale(), stack, entity, range);

            var entries = range.entries();
            RangeDispatchDefinition.ThresholdEntry best = null;
            for (int i = 0; i < entries.size(); i++) {
                RangeDispatchDefinition.ThresholdEntry entry = entries.get(i);
                if (value >= entry.threshold() && (best == null || entry.threshold() > best.threshold())) {
                    best = entry;
                }
            }

            if (best != null) {
                return resolveRaw(best.model(), renderMode, stack, entity);
            }
            return range.fallback() != null
                    ? resolveRaw(range.fallback(), renderMode, stack, entity)
                    : missingFallbackModelRaw(stack, range.property(), range.type());
        }

        return null;
    }

    /** Warn once and return missing model if no match found */
    private static BakedModel missingFallbackModelRaw(ItemStack stack, Identifier property, @Nullable Identifier type) {
        /// For properties of condition, select, range_dispatch types
        if (property != null) {
            String key = stack.getItem().toString() + "|" + property;
            if (WARNED_MODELS.add(key)) {
                LOGGER.warn("No matching model found for property '{}', item: '{}'", property, stack.getItem());
            }
        }

        ///  For composite model type
        if (type != null && type.getPath().equals("composite")) {
            String key = stack.getItem().toString() + "|" + type;
            if (WARNED_MODELS.add(key)) {
                LOGGER.warn("Composite model has no valid models defined '{}', item: '{}'", type, stack.getItem());
            }
        }
        return getMissingModel();
    }

//    private static Optional<BakedModel> nullCompositeModel(ItemStack stack, )
}
