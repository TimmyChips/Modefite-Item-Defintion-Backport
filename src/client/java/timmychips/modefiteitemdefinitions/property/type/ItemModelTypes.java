package timmychips.modefiteitemdefinitions.property.type;

import com.mojang.serialization.Codec;
import net.minecraft.util.Identifier;
import timmychips.modefiteitemdefinitions.ClientInitializer;
import timmychips.modefiteitemdefinitions.comp.CodecHelper;
import timmychips.modefiteitemdefinitions.property.helper.DefinitionIdMapper;
import timmychips.modefiteitemdefinitions.property.type.codec.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ItemModelTypes {
    public static final DefinitionIdMapper ID_MAPPER = new DefinitionIdMapper();
    public static final Codec<ItemModelDefinition> CODEC = CodecHelper.lazyInitialized(() -> ID_MAPPER.getCodec(Identifier.CODEC));

    static {
        // Place all items model types into mapper to register the codec types
        ID_MAPPER.put(ModelDefinition.TYPE,                    ModelDefinition.CODEC);
        ID_MAPPER.put(ConditionDefinition.TYPE,                ConditionDefinition.codec(CODEC));
        ID_MAPPER.put(SelectDefinition.Definition.TYPE,        SelectDefinition.Definition.codec(CODEC));
        ID_MAPPER.put(RangeDispatchDefinition.Definition.TYPE, RangeDispatchDefinition.Definition.codec(CODEC));
        ID_MAPPER.put(CompositeModelDefinition.TYPE,           CompositeModelDefinition.CODEC);
        ID_MAPPER.put(EmptyModelDefinition.TYPE,               EmptyModelDefinition.CODEC);
    }

    /**
     * Class that handles registering item identifier to definition codec
     */
    public static class Registry {
        private static final Map<Identifier, ItemModelDefinition> definitions = new HashMap<>();
        private static final Map<Identifier, ItemModelRootDefinition> rootDefinitions = new HashMap<>();

        public static final Set<Identifier> INVALID_MODEL_TYPES = new HashSet<>();

        public static void putRoot(Identifier id, ItemModelRootDefinition root) {
            if (root.model() != null && validateType(id, root.model())) {
                definitions.put(id, root.model()); // Put the id of the item and the ItemModelDefinition into Map
                rootDefinitions.put(id, root);
            }
        }

        // For retrieving the item's root json fields (get_animation_swap, etc.)
        public static ItemModelRootDefinition getRoot(Identifier id) {
            return rootDefinitions.get(id);
        }

        /**
         *
         * @param id Item identifier
         * @param definition The item model definition object associated with the item to verify
         * @return True if the definition's actual type matches what it's expecting
         */
        public static boolean validateType(Identifier id, ItemModelDefinition definition) {
            if (!definition.type().equals(definition.expectedType())) {
                INVALID_MODEL_TYPES.add(id);
                ClientInitializer.LOGGER.error("Couldn't parse item '{}': Unknown item model type id: {}", id, definition.type());
                return false;
            }
            return true;
        }

        public static ItemModelDefinition get(Identifier id) {
            return definitions.get(id);
        }

        public static boolean hasDefinition(Identifier id) {
            return definitions.containsKey(id);
        }

        public static boolean isInvalid(Identifier id) {
            return !INVALID_MODEL_TYPES.isEmpty() && INVALID_MODEL_TYPES.contains(id);
        }

        public static void clear() {
            INVALID_MODEL_TYPES.clear();
            definitions.clear();
            rootDefinitions.clear();
        }

        public static Set<Identifier> getAllModelDependencies() {
            Set<Identifier> dependencies = new HashSet<>();
            for (ItemModelDefinition definition : definitions.values()) {
                collectModelsFromDefinition(definition, dependencies);
            }
            return dependencies;
        }

        /**
         * Collect models recursively from definitions
         * @param def The model definition to collect models from
         * @param out The set of item identifiers to load models for
         */
        private static void collectModelsFromDefinition(ItemModelDefinition def, Set<Identifier> out) {
            if (def instanceof ModelDefinition model) {
                out.add(model.model());

            } else if (def instanceof SelectDefinition.Definition select) {
                for (SelectDefinition.Case<String> c : select.cases()) {
                    collectModelsFromDefinition(c.model(), out);
                }

                collectModelsFromDefinition(select.fallback(), out);
            } else if (def instanceof ConditionDefinition condition) {
                collectModelsFromDefinition(condition.on_true(), out);
                collectModelsFromDefinition(condition.on_false(), out);

            } else if (def instanceof RangeDispatchDefinition.Definition range) {
                for (RangeDispatchDefinition.ThresholdEntry entry : range.entries()) {
                    collectModelsFromDefinition(entry.model(), out);
                }
                collectModelsFromDefinition(range.fallback(), out);

            } else if (def instanceof CompositeModelDefinition composite) {
                for (ItemModelDefinition defPart : composite.models()) {
                    collectModelsFromDefinition(defPart, out);
                }
            }
            // Extend here for other custom model types if needed
        }
    }
}
