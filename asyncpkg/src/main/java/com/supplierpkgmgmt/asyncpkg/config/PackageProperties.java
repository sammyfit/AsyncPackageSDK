package com.supplierpkgmgmt.asyncpkg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Holds runtime configuration loaded from an external {@code config.properties}.
 *
 * <p>The file location is resolved at runtime from the {@code config.file.path} property, which can
 * be supplied as a JVM system property ({@code -Dconfig.file.path=/path/to/config.properties}), an
 * environment variable ({@code CONFIG_FILE_PATH}), or in {@code application.yaml}. When unset it
 * falls back to {@code ./config.properties} next to the running application.
 */
@Configuration
@PropertySource(
        value = "file:${config.file.path:./config.properties}",
        ignoreResourceNotFound = true)
public class PackageProperties {

    /** Root directory under which each {@code <requestId>} folder is created. */
    @Value("${package.base-directory:./packages}")
    private String baseDirectory;

    public String getBaseDirectory() {
        return baseDirectory;
    }
}
