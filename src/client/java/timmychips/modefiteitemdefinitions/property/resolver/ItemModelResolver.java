package timmychips.modefiteitemdefinitions.property.resolver;

import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import timmychips.modefiteitemdefinitions.property.type.ItemModelTypes;
import timmychips.modefiteitemdefinitions.property.type.codec.ItemModelDefinition;

import java.util.Optional;

    public class ItemModelResolver {
        public static Optional<BakedModel> resolveModel(Identifier itemId, ModelTransformationMode renderMode, ItemStack stack, LivingEntity entity) {
            return Optional.ofNullable(resolveModelRaw(itemId, renderMode, stack, entity));
        }

        @Nullable
        public static BakedModel resolveModelRaw(Identifier itemId, ModelTransformationMode renderMode, ItemStack stack, LivingEntity entity) {
            ItemModelDefinition def = ItemModelTypes.Registry.get(itemId);
            if (def == null) return null;

            return ResolveRecursive.resolveRaw(def, renderMode, stack, entity);
        }
    }
