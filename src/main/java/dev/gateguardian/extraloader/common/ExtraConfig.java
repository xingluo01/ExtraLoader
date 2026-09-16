package dev.gateguardian.extraloader.common;

import lombok.experimental.UtilityClass;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

@UtilityClass
public class ExtraConfig {

    public final Common COMMON;
    public final Client CLIENT;
    final ModConfigSpec commonSpec;
    final ModConfigSpec clientSpec;

    /**
     * Own logger instance: referring to {@code ExtraLoader.LOGGER} would trigger the static
     * initialisation of {@code ExtraLoader} (which reads {@code FMLPaths} / {@code FMLLoader})
     * from the very early client path this class is trying to make failure-tolerant.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ExtraLoader.MOD_NAME);

    static {
        final Pair<Common, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Common::new);
        commonSpec = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    static {
        final Pair<Client, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Client::new);
        clientSpec = specPair.getRight();
        CLIENT = specPair.getLeft();
    }

    /**
     * Load configuration early (before Forge configuration initialization)
     * <p>
     * In NeoForge 1.21.1, configurations are automatically loaded by the framework
     * after being registered via {@code ModContainer.registerConfig()}.
     * This method is kept for forward compatibility and early-access scenarios.
     */
    public static void loadConfigEarly(ModConfig.Type type) {
        // Configs are auto-loaded by the framework in 1.21.1+
        // The config values (ConfigValue<?>) will have their data available
        // once the ModConfigEvent.Loading event has completed.
    }

    /**
     * Whether the {@code COMMON} spec has loaded its values.
     */
    public static boolean isCommonLoaded() {
        return commonSpec.isLoaded();
    }

    /**
     * Whether the {@code CLIENT} spec has loaded its values.
     */
    public static boolean isClientLoaded() {
        return clientSpec.isLoaded();
    }

    /**
     * Reads {@code enableSystemGlobalPacks}, falling back to its default value while the
     * {@code COMMON} spec has not been loaded yet.
     * <p>
     * When another mod fails during mod loading, NeoForge aborts the loading process and
     * {@code ModConfigEvent.Loading} never fires. Callers reached during client start-up (pack
     * finders, {@code Options}) must not read raw config values in that state, otherwise the
     * real failure is hidden behind a misleading "config is not loaded" crash.
     */
    public static boolean enableSystemGlobalPacks() {
        final ModConfigSpec.BooleanValue value = COMMON.enableSystemGlobalPacks;
        return commonSpec.isLoaded() ? value.get() : value.getDefault();
    }

    /**
     * Reads {@code disabledResourcePacks}, falling back to its default (empty) value while the
     * {@code CLIENT} spec has not been loaded yet.
     */
    public static List<? extends String> disabledResourcePacks() {
        final ModConfigSpec.ConfigValue<List<? extends String>> value = CLIENT.disabledResourcePacks;
        return clientSpec.isLoaded() ? value.get() : value.getDefault();
    }

    /**
     * Writes {@code disabledResourcePacks}. Ignored while the {@code CLIENT} spec has not been
     * loaded yet, since NeoForge rejects writes to an unloaded spec.
     */
    public static void setDisabledResourcePacks(List<? extends String> packs) {
        if (clientSpec.isLoaded()) {
            CLIENT.disabledResourcePacks.set(packs);
            return;
        }
        LOGGER.debug(
                "Skipping disabledResourcePacks write: the CLIENT config has not been loaded yet, " +
                        "the player's disabled pack list is not persisted"
        );
    }

    public final class Common {

        public final ModConfigSpec.BooleanValue enableSystemGlobalPacks;

        public Common(ModConfigSpec.Builder enableSystemGlobalPacks) {
            enableSystemGlobalPacks
                    .comment("Extra Loader Configuration")
                    .comment("Convention over configuration:")
                    .comment("  - Place packs in 'required' folder: auto-enabled, cannot be disabled (red)")
                    .comment("  - Place packs in 'optional' folder: disabled by default, can be enabled (aqua)")
                    .comment("  - Place packs in 'default' folder or no folder: enabled by default, can be disabled (green)")
                    .comment("Pack type is automatically detected:")
                    .comment("  - Packs with 'assets' folder are loaded as resource packs")
                    .comment("  - Packs with 'data' folder are loaded as data packs");

            this.enableSystemGlobalPacks = enableSystemGlobalPacks
                    .translation("config.extraloader.enableSystemGlobalPacks")
                    .comment("Whether system-global packs are enabled.")
                    .comment("If disabled, packs located in the system-global directory will be ignored.")
                    .define("enableSystemGlobalPacks", true);
        }
    }

    public final class Client {

        public final ModConfigSpec.ConfigValue<List<? extends String>> disabledResourcePacks;

        public Client(ModConfigSpec.Builder builder) {
            disabledResourcePacks = builder
                    .translation("config.extraloader.disabledResourcePacks")
                    .comment("List of disabled resource packs.")
                    .comment("Entries should match the pack id.")
                    .defineListAllowEmpty(
                            "disabledResourcePacks",
                            Collections::emptyList,
                            o -> o instanceof String s && !s.isBlank()
                    );
        }
    }
}
