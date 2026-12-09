package com.cheatbreaker.client.api;

/**
 * Entry point for authorized external Yuki Client integrations.
 * Implementations can be discovered via:
 *  - META-INF/services/com.cheatbreaker.client.api.YukiPlugin
 *  - Jar manifest attribute: Yuki-Plugin: fully.qualified.ClassName
 */
public interface YukiPlugin {
    /**
     * Stable plugin identifier. Used for duplicate detection.
     */
    String getId();

    /**
     * Human-readable name.
     */
    default String getName() {
        return getId();
    }

    /**
     * Called during client initialization. Implementations should be defensive.
     */
    void onLoad(YukiApi api) throws Exception;
}
