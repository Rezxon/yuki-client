package com.cheatbreaker.client.api;

import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleManager;
import java.io.File;
import java.util.logging.Logger;

/**
 * Minimal integration API for authorized Yuki Client extensions.
 * This API is intended for software the user owns or has permission to integrate.
 */
public interface YukiApi {
    ModuleManager getModuleManager();

    EventBus getEventBus();

    File getGameDirectory();

    Logger getLogger();

    /**
     * Registers an external module. Duplicate modules are ignored.
     * @return true if registered, false if rejected/duplicate.
     */
    boolean registerModule(AbstractModule module);
}
