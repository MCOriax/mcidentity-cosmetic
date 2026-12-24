package io.github.mcoriax.mcidentitycosmetic.bukkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that the plugin class recognises an MCIdentity that is too old, and loads
 * on one.
 *
 * <p>The enable-time check can only refuse an old core with a clear message if the
 * plugin class gets as far as {@code onEnable}. A class that names a core type in
 * a way the JVM has to resolve while verifying it fails earlier, with a bare
 * class-loading error. This test loads the plugin class in a loader that hides
 * every core class and asserts it links.</p>
 */
class PluginLinkingTest {

    private static final String CORE_PREFIX = "io.github.mcoriax.mcidentity.";
    private static final String ADDON_PREFIX = "io.github.mcoriax.mcidentitycosmetic.";

    @Test
    @DisplayName("The plugin class links without the core, and the core is reported as too old")
    void testPluginLinksWithoutTheCore() {
        ClassLoader loader = new CoreHidingLoader(getClass().getClassLoader());

        assertThrows(ClassNotFoundException.class, () -> Class.forName(
                CORE_PREFIX + "bukkit.storage.StorageRetry", false, loader),
                "the loader must really hide the core");

        Class<?> plugin = assertDoesNotThrow(() -> Class.forName(
                ADDON_PREFIX + "bukkit.MCIdentityCosmeticPlugin", true, loader));
        assertDoesNotThrow(() -> Class.forName(ADDON_PREFIX + "bukkit.MCIdentityCosmeticLifecycle", true, loader));
        assertSame(loader, plugin.getClassLoader());
        assertFalse(MCIdentityCosmeticLifecycle.supportedCore(loader));
    }

    @Test
    @DisplayName("The core this add-on is built for is accepted")
    void testCurrentCoreIsSupported() {
        assertTrue(MCIdentityCosmeticLifecycle.supportedCore(getClass().getClassLoader()));
    }

    /**
     * Defines this add-on's classes itself, so their references resolve through
     * it, and refuses every core class.
     */
    private static final class CoreHidingLoader extends ClassLoader {

        CoreHidingLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.startsWith(CORE_PREFIX)) {
                throw new ClassNotFoundException(name);
            }
            if (!name.startsWith(ADDON_PREFIX)) {
                return super.loadClass(name, resolve);
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null) {
                    loaded = define(name);
                }
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }
        }

        private Class<?> define(String name) throws ClassNotFoundException {
            try (InputStream in = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                if (in == null) {
                    throw new ClassNotFoundException(name);
                }
                byte[] bytes = in.readAllBytes();
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }
}
