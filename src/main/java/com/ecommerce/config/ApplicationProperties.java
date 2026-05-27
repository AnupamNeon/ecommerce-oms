package com.ecommerce.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton loader for application.properties.
 * Externalizes all configuration from code.
 */
public final class ApplicationProperties {

    private static final String PROPS_FILE = "application.properties";
    private static volatile ApplicationProperties instance;
    private final Properties properties;

    private ApplicationProperties() {
        properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(PROPS_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Cannot find " + PROPS_FILE + " on classpath");
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + PROPS_FILE, e);
        }
    }

    public static ApplicationProperties getInstance() {
        if (instance == null) {
            synchronized (ApplicationProperties.class) {
                if (instance == null) {
                    instance = new ApplicationProperties();
                }
            }
        }
        return instance;
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String val = properties.getProperty(key);
        return val != null ? Integer.parseInt(val) : defaultValue;
    }

    public long getLong(String key, long defaultValue) {
        String val = properties.getProperty(key);
        return val != null ? Long.parseLong(val) : defaultValue;
    }
}