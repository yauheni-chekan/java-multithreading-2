# Configuration System Guide

## Overview

The application uses an externalized configuration system where all settings are stored in `application.properties` in the resources folder. This follows best practices for production applications by separating configuration from code.

## Architecture

### Files Created

1. **`src/main/resources/application.properties`**
   - Central configuration file
   - Standard Java properties format
   - Well-commented with descriptions

2. **`src/main/java/com/lockfree/AppConfiguration.java`**
   - Configuration manager class
   - Singleton pattern for global access
   - Type-safe property accessors
   - Automatic loading at startup
   - Comprehensive error handling

### Design Pattern

The configuration system uses the **Singleton pattern** to ensure:
- Only one configuration instance exists
- Configuration is loaded once at startup
- Global access from anywhere in the application
- Thread-safe initialization

## Configuration Properties

### Thread Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `demo.producer.threads` | 5 | Number of threads generating invoices |
| `demo.consumer.threads` | 3 | Number of threads processing invoices |
| `demo.invoices.per.producer` | 20 | How many invoices each producer generates |
| `demo.producer.delay.max` | 50 | Maximum random delay (ms) for producers |
| `demo.consumer.delay.max` | 30 | Maximum random delay (ms) for consumers |

### Performance Test Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `performance.thread.count` | 10 | Number of threads in performance test |
| `performance.operations.per.thread` | 10000 | Operations each thread performs |

### Invoice Generation

| Property | Default | Description |
|----------|---------|-------------|
| `invoice.amount.min` | 100.00 | Minimum invoice amount in dollars |
| `invoice.amount.max` | 10000.00 | Maximum invoice amount in dollars |
| `invoice.max.age.days` | 365 | Maximum age for randomly generated dates |

### Application Settings

| Property | Default | Description |
|----------|---------|-------------|
| `demo.consumer.timeout.seconds` | 30 | How long to wait for consumers to finish |

**Note:** Debug logging is controlled via `logback.xml`, not application properties. See [LOGGING_CONTROL.md](LOGGING_CONTROL.md) for details.

## Usage

### Accessing Configuration

```java
// Get the singleton instance
AppConfiguration config = AppConfiguration.getInstance();

// Access properties using type-safe methods
int producerThreads = config.getProducerThreads();
int consumerThreads = config.getConsumerThreads();
int timeoutSeconds = config.getConsumerTimeoutSeconds();
double minAmount = config.getInvoiceMinAmount();
```

### Configuration Loading

The configuration is loaded automatically when `AppConfiguration.getInstance()` is first called:

```
18:12:04.625 [main] INFO  com.lockfree.AppConfiguration - Configuration loaded successfully from application.properties
18:12:04.627 [main] DEBUG com.lockfree.AppConfiguration - Loaded 11 properties
```

### Configuration Display

At application startup, all configuration values are logged:

```
18:12:04.627 [main] INFO  com.lockfree.AppConfiguration - Current Configuration:
18:12:04.627 [main] INFO  com.lockfree.AppConfiguration -   Producer Threads: 5
18:12:04.627 [main] INFO  com.lockfree.AppConfiguration -   Consumer Threads: 3
18:12:04.627 [main] INFO  com.lockfree.AppConfiguration -   Invoices Per Producer: 20
...
```

## Customization

### Modifying Configuration

1. **Edit the properties file:**
   ```bash
   # Open the file
   notepad src/main/resources/application.properties
   
   # Change values as needed
   demo.producer.threads=10
   demo.consumer.threads=5
   ```

2. **Rebuild and run:**
   ```bash
   mvn clean compile
   mvn exec:java "-Dexec.mainClass=com.lockfree.DemoApplication"
   ```

3. **Verify changes:**
   Check the startup log to confirm your changes are loaded.

### Example Customizations

#### Increase Concurrency
```properties
demo.producer.threads=10
demo.consumer.threads=5
demo.invoices.per.producer=50
```

#### Higher Performance Test
```properties
performance.thread.count=20
performance.operations.per.thread=50000
```

#### Larger Invoice Amounts
```properties
invoice.amount.min=1000.00
invoice.amount.max=100000.00
```

#### Control Debug Logging
Debug logging is controlled through `src/main/resources/logback.xml`:
```xml
<!-- For detailed logs -->
<logger name="com.lockfree" level="DEBUG" />

<!-- For production (less verbose) -->
<logger name="com.lockfree" level="INFO" />
```

See [LOGGING_CONTROL.md](LOGGING_CONTROL.md) for more details.

## Features

### Type Safety

All properties have type-safe accessors:
- `getInt()` / `getInt(key, default)` - for integers
- `getDouble()` / `getDouble(key, default)` - for decimals
- `getString()` / `getString(key, default)` - for strings

Example:
```java
int threads = config.getProducerThreads();           // Uses configured or default value
int custom = config.getInt("custom.value", 100);     // Uses default if not found
double amount = config.getDouble("amount", 0.0);     // With fallback
```

### Error Handling

The configuration system includes comprehensive error handling:

```java
// Throws exception if property not found or invalid
int value = config.getInt("missing.property");

// Returns default value if property not found or invalid
int value = config.getInt("missing.property", 10);
```

### Configuration Logging

All configuration operations are logged:
- **INFO**: Configuration loaded successfully
- **DEBUG**: Number of properties loaded
- **WARN**: Invalid property values (falls back to default)
- **ERROR**: Configuration file not found or loading errors

**Note:** This refers to logging about the configuration system itself. To control application debug logging (detailed operation logs), see [LOGGING_CONTROL.md](LOGGING_CONTROL.md).

### Reload Capability

Configuration can be reloaded at runtime:

```java
config.reload(); // Re-reads application.properties
```

## Benefits

### 1. **Separation of Concerns**
   - Configuration separated from code
   - Easy to modify without recompilation
   - Different settings for different environments

### 2. **Type Safety**
   - Type-safe accessors prevent runtime errors
   - Compile-time checking for method calls
   - Clear API for accessing properties

### 3. **Default Values**
   - Graceful fallback to defaults
   - Application continues even with missing properties
   - Warnings logged for invalid values

### 4. **Transparency**
   - All settings logged at startup
   - Easy to verify configuration
   - Audit trail for troubleshooting

### 5. **Maintainability**
   - Single location for all settings
   - Well-documented properties file
   - Easy to understand and modify


## Best Practices

### 1. **Environment-Specific Configuration**
For different environments, consider:
```
src/main/resources/
  ├── application.properties         # Default/development
  ├── application-test.properties    # Test environment
  └── application-prod.properties    # Production
```

### 2. **Sensitive Data**
Never store sensitive data (passwords, API keys) in properties files committed to version control. Use:
- Environment variables
- Secure configuration services (Vault, AWS Secrets Manager)
- Encrypted property files

### 3. **Documentation**
Always document property purposes in the properties file:
```properties
# Number of concurrent threads processing invoices
# Higher values increase throughput but use more resources
# Recommended: 3-10 depending on available CPU cores
demo.consumer.threads=3
```

### 4. **Validation**
Add validation for critical properties:
```java
public int getProducerThreads() {
    int value = getInt("demo.producer.threads", 5);
    if (value < 1 || value > 100) {
        logger.warn("Invalid producer threads: {}, using default: 5", value);
        return 5;
    }
    return value;
}
```

## Troubleshooting

### Configuration Not Loading

**Symptom:** Application uses default values instead of configured values

**Solutions:**
1. Verify file location: `src/main/resources/application.properties`
2. Check file name spelling (case-sensitive)
3. Rebuild project: `mvn clean compile`
4. Check logs for loading errors

### Invalid Property Values

**Symptom:** Warning logs about invalid values

**Solutions:**
1. Check property syntax (no spaces around `=`)
2. Verify numeric values are valid numbers
3. Check boolean values are `true` or `false`
4. Remove any extra whitespace

### Properties Not Found

**Symptom:** Exception about missing properties

**Solutions:**
1. Use default value variants: `getInt(key, default)`
2. Add missing properties to file
3. Check property key spelling

## Testing Configuration

### Unit Test Example

```java
@Test
void testConfigurationLoading() {
    AppConfiguration config = AppConfiguration.getInstance();
    
    // Verify defaults or configured values
    assertTrue(config.getProducerThreads() > 0);
    assertTrue(config.getConsumerThreads() > 0);
    assertTrue(config.getInvoiceMinAmount() < config.getInvoiceMaxAmount());
}
```

### Integration Test

```bash
# Test with custom configuration
mvn test -Dconfig.file=test-config.properties
```

## Summary

The configuration system provides:
- Externalized, maintainable configuration
- Type-safe, error-resistant property access
- Comprehensive logging and transparency
- Graceful error handling with defaults
- Production-ready design patterns
- Easy customization and testing

All application behavior can now be controlled through the simple properties file, making the application flexible and production-ready.
