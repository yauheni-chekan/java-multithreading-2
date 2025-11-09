package com.lockfree.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Application configuration manager for the demo application.
 * Loads and provides access to configuration properties from application.properties.
 */
public class AppConfiguration {
    private static final Logger logger = LoggerFactory.getLogger(AppConfiguration.class);
    private static final String CONFIG_FILE = "application.properties";
    
    private final Properties properties;
    
    // Singleton instance
    private static AppConfiguration instance;
    
    /**
     * Private constructor for singleton pattern.
     */
    private AppConfiguration() {
        properties = new Properties();
        loadProperties();
    }
    
    /**
     * Get the singleton instance of AppConfiguration.
     *
     * @return the configuration instance
     */
    public static synchronized AppConfiguration getInstance() {
        if (instance == null) {
            instance = new AppConfiguration();
        }
        return instance;
    }
    
    /**
     * Load properties from the configuration file.
     */
    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                logger.error("Unable to find {}", CONFIG_FILE);
                throw new RuntimeException("Configuration file not found: " + CONFIG_FILE);
            }
            
            properties.load(input);
            logger.info("Configuration loaded successfully from {}", CONFIG_FILE);
            logger.debug("Loaded {} properties", properties.size());
            
        } catch (IOException e) {
            logger.error("Error loading configuration file", e);
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    /**
     * Get a string property value.
     *
     * @param key the property key
     * @return the property value, or null if not found
     */
    public String getString(String key) {
        return properties.getProperty(key);
    }
    
    /**
     * Get a string property value with a default.
     *
     * @param key          the property key
     * @param defaultValue the default value if property not found
     * @return the property value or default
     */
    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    /**
     * Get an integer property value.
     *
     * @param key the property key
     * @return the property value as integer
     * @throws NumberFormatException if the value is not a valid integer
     */
    public int getInt(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Property not found: " + key);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid integer value for property {}: {}", key, value);
            throw e;
        }
    }
    
    /**
     * Get an integer property value with a default.
     *
     * @param key          the property key
     * @param defaultValue the default value if property not found or invalid
     * @return the property value as integer or default
     */
    public int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property {}: {}, using default: {}", 
                       key, value, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Get a double property value.
     *
     * @param key the property key
     * @return the property value as double
     * @throws NumberFormatException if the value is not a valid double
     */
    public double getDouble(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Property not found: " + key);
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid double value for property {}: {}", key, value);
            throw e;
        }
    }
    
    /**
     * Get a double property value with a default.
     *
     * @param key          the property key
     * @param defaultValue the default value if property not found or invalid
     * @return the property value as double or default
     */
    public double getDouble(String key, double defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid double value for property {}: {}, using default: {}", 
                       key, value, defaultValue);
            return defaultValue;
        }
    }
    
    // Convenience methods for specific configuration values
    
    public int getProducerThreads() {
        return getInt("demo.producer.threads", 5);
    }
    
    public int getConsumerThreads() {
        return getInt("demo.consumer.threads", 3);
    }
    
    public int getInvoicesPerProducer() {
        return getInt("demo.invoices.per.producer", 20);
    }
    
    public int getProducerMaxDelay() {
        return getInt("demo.producer.delay.max", 50);
    }
    
    public int getConsumerMaxDelay() {
        return getInt("demo.consumer.delay.max", 30);
    }
    
    public int getPerformanceThreadCount() {
        return getInt("performance.thread.count", 10);
    }
    
    public int getPerformanceOperationsPerThread() {
        return getInt("performance.operations.per.thread", 10000);
    }
    
    public double getInvoiceMinAmount() {
        return getDouble("invoice.amount.min", 100.0);
    }
    
    public double getInvoiceMaxAmount() {
        return getDouble("invoice.amount.max", 10000.0);
    }
    
    public int getInvoiceMaxAgeDays() {
        return getInt("invoice.max.age.days", 365);
    }
    
    public int getConsumerTimeoutSeconds() {
        return getInt("demo.consumer.timeout.seconds", 30);
    }
    
    /**
     * Reload the configuration from the file.
     * Useful for dynamic configuration updates.
     */
    public synchronized void reload() {
        logger.info("Reloading configuration...");
        properties.clear();
        loadProperties();
    }
    
    /**
     * Log all configuration values (for debugging).
     */
    public void logConfiguration() {
        logger.info("Current Configuration:");
        logger.info("  Producer Threads: {}", getProducerThreads());
        logger.info("  Consumer Threads: {}", getConsumerThreads());
        logger.info("  Invoices Per Producer: {}", getInvoicesPerProducer());
        logger.info("  Producer Max Delay: {}ms", getProducerMaxDelay());
        logger.info("  Consumer Max Delay: {}ms", getConsumerMaxDelay());
        logger.info("  Performance Thread Count: {}", getPerformanceThreadCount());
        logger.info("  Performance Operations Per Thread: {}", getPerformanceOperationsPerThread());
        logger.info("  Invoice Amount Range: ${} - ${}", 
                   String.format("%.2f", getInvoiceMinAmount()), 
                   String.format("%.2f", getInvoiceMaxAmount()));
        logger.info("  Invoice Max Age: {} days", getInvoiceMaxAgeDays());
        logger.info("  Consumer Timeout: {}s", getConsumerTimeoutSeconds());
    }
}
