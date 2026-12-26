package timmychips.modefiteitemdefinitions.bakedmodels;

import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;
import timmychips.modefiteitemdefinitions.property.resolver.ResolveRecursive;
import timmychips.modefiteitemdefinitions.property.type.codec.ItemModelDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CompositeItemModel implements BakedModel {

    private final List<BakedModel> resolvedModels;

    public CompositeItemModel(List<ItemModelDefinition> modelDefinitions, ModelTransformationMode renderMode, ItemStack stack, LivingEntity entity) {
        List<BakedModel> list = new ArrayList<>(modelDefinitions.size());
        BakedModel missing = null;
        for (int i = 0; i < modelDefinitions.size(); i++) {
            BakedModel resolved = ResolveRecursive.resolveRaw(modelDefinitions.get(i), renderMode, stack, entity);
            if (resolved == null) {
                if (missing == null) missing = ResolveRecursive.getMissingModel();
                resolved = missing;
            }
            list.add(resolved);
        }
        this.resolvedModels = list;
    }

    // Return cached list of models from this instance
    public List<BakedModel> getModels() {
        return this.resolvedModels;
    }

    // Get quads for each model part
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, Random random) {
        List<BakedQuad> out = new ArrayList<>();
        for (int i = 0; i < resolvedModels.size(); i++) {
            out.addAll(resolvedModels.get(i).getQuads(state, face, random));
        }
        return out;
    }

    @Override
    public boolean useAmbientOcclusion() {
        for (int i = 0; i < resolvedModels.size(); i++) {
            if (resolvedModels.get(i).useAmbientOcclusion()) return true;
        }
        return false;
    }

    @Override
    public boolean hasDepth() {
        for (int i = 0; i < resolvedModels.size(); i++) {
            if (resolvedModels.get(i).hasDepth()) return true;
        }
        return false;
    }

    @Override
    public boolean isSideLit() {
        for (int i = 0; i < resolvedModels.size(); i++) {
            if (resolvedModels.get(i).isSideLit()) return true;
        }
        return false;
    }

    @Override
    public boolean isBuiltin() {
        for (int i = 0; i < resolvedModels.size(); i++) {
            if (resolvedModels.get(i).isBuiltin()) return true;
        }
        return false;
    }

    @Override
    public Sprite getParticleSprite() {
        if (!resolvedModels.isEmpty()) {
            return resolvedModels.get(0).getParticleSprite();
        }
        return MinecraftClient.getInstance().getBakedModelManager().getMissingModel().getParticleSprite();
    }

    @Override
    public ModelTransformation getTransformation() {
        if (!resolvedModels.isEmpty()) {
            return resolvedModels.get(0).getTransformation();
        }
        return ModelTransformation.NONE;
    }

    // Get item overrides; doesn't matter too much though since we're replacing the item override system
    @Override
    public ModelOverrideList getOverrides() {
        if (!resolvedModels.isEmpty()) {
            return resolvedModels.get(0).getOverrides();
        }
        return ModelOverrideList.EMPTY;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false; // False to trigger FabricBakedModel rendering
    }

    // Emit item quads for each model part
    @Override
    public void emitItemQuads(ItemStack stack, Supplier<Random> randomSupplier, RenderContext context) {
        for (int i = 0; i < resolvedModels.size(); i++) {
            resolvedModels.get(i).emitItemQuads(stack, randomSupplier, context);
        }
    }
}
