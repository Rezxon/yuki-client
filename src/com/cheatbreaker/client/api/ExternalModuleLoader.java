package com.cheatbreaker.client.api;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleManager;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashSet;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads authorized external Yuki integrations from <gameDir>/yuki-modules.
 * This is intended for software the user owns or has permission to integrate.
 */
public final class ExternalModuleLoader {
    private static final Logger LOG = Logger.getLogger("YukiExternalModules");
    private static final Set<String> LOADED_IDS = new HashSet<String>();

    private ExternalModuleLoader() {
    }

    public static void load(final CheatBreaker cb, final File gameDir) {
        if (cb == null || gameDir == null) {
            return;
        }
        File dir = new File(gameDir, "yuki-modules");
        if (!dir.exists() && !dir.mkdirs()) {
            LOG.warning("[YukiAPI] Could not create external modules directory: " + dir.getAbsolutePath());
            return;
        }
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }

        final YukiApi api = new YukiApi() {
            public ModuleManager getModuleManager() {
                return cb.getModuleManager();
            }

            public EventBus getEventBus() {
                return cb.getEventBus();
            }

            public File getGameDirectory() {
                return gameDir;
            }

            public Logger getLogger() {
                return LOG;
            }

            public boolean registerModule(AbstractModule module) {
                boolean ok = cb.getModuleManager().registerExternalModule(module);
                if (ok) {
                    LOG.info("[YukiAPI] Registered external module: " + module.getName() + " (" + module.getClass().getName() + ")");
                } else {
                    LOG.warning("[YukiAPI] Rejected external module (null/duplicate): " + (module == null ? "null" : module.getClass().getName()));
                }
                return ok;
            }
        };

        for (File file : files) {
            if (file == null || !file.isFile() || !file.getName().toLowerCase().endsWith(".jar")) {
                continue;
            }
            loadJar(file, api);
        }
    }

    private static void loadJar(File file, YukiApi api) {
        JarFile jar = null;
        URLClassLoader loader = null;
        try {
            jar = new JarFile(file);
            loader = new URLClassLoader(new URL[]{file.toURI().toURL()}, ExternalModuleLoader.class.getClassLoader());

            boolean found = false;

            // Manifest attribute: Yuki-Plugin: fqcn
            Attributes attrs = jar.getManifest() == null ? null : jar.getManifest().getMainAttributes();
            String manifestClass = attrs == null ? null : attrs.getValue("Yuki-Plugin");
            if (manifestClass != null && manifestClass.trim().length() > 0) {
                found = loadPluginClass(manifestClass.trim(), loader, file, api) || found;
            }

            // ServiceLoader discovery
            ServiceLoader<YukiPlugin> services = ServiceLoader.load(YukiPlugin.class, loader);
            for (YukiPlugin plugin : services) {
                found = invokePlugin(plugin, file, api) || found;
            }

            if (!found) {
                LOG.info("[YukiAPI] No Yuki plugin entrypoint found in " + file.getName());
            }
        } catch (Throwable t) {
            LOG.log(Level.WARNING, "[YukiAPI] Failed to load external module jar: " + file.getName(), t);
        } finally {
            try {
                if (jar != null) jar.close();
            } catch (Throwable ignored) {
            }
            // Intentionally do not close loader: plugins may need classes/resources later.
        }
    }

    private static boolean loadPluginClass(String className, ClassLoader loader, File file, YukiApi api) {
        try {
            Class<?> cls = Class.forName(className, true, loader);
            if (!YukiPlugin.class.isAssignableFrom(cls)) {
                LOG.warning("[YukiAPI] Manifest Yuki-Plugin does not implement YukiPlugin: " + className + " (" + file.getName() + ")");
                return false;
            }
            YukiPlugin plugin = (YukiPlugin) cls.newInstance();
            return invokePlugin(plugin, file, api);
        } catch (Throwable t) {
            LOG.log(Level.WARNING, "[YukiAPI] Failed to instantiate plugin " + className + " from " + file.getName(), t);
            return false;
        }
    }

    private static boolean invokePlugin(YukiPlugin plugin, File file, YukiApi api) {
        if (plugin == null) {
            return false;
        }
        String id = plugin.getId();
        if (id == null || id.trim().length() == 0) {
            LOG.warning("[YukiAPI] Skipping plugin with empty id from " + file.getName());
            return false;
        }
        String key = id.trim().toLowerCase();
        synchronized (LOADED_IDS) {
            if (LOADED_IDS.contains(key)) {
                LOG.warning("[YukiAPI] Duplicate plugin id ignored: " + id + " (" + file.getName() + ")");
                return false;
            }
            LOADED_IDS.add(key);
        }
        try {
            LOG.info("[YukiAPI] Loading plugin " + plugin.getName() + " [" + id + "] from " + file.getName());
            plugin.onLoad(api);
            LOG.info("[YukiAPI] Loaded plugin " + plugin.getName() + " [" + id + "]");
            return true;
        } catch (Throwable t) {
            LOG.log(Level.WARNING, "[YukiAPI] Plugin failed: " + id + " (" + file.getName() + ")", t);
            return false;
        }
    }
}
