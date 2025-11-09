# Controlling Debug Logging

## Overview

Debug logging is controlled through the Logback configuration file (`src/main/resources/logback.xml`), not through application properties. This is the standard, recommended approach as it:

- Leverages the logging framework's built-in capabilities
- Eliminates redundant conditional checks in code
- Provides better performance (logger checks level internally)
- Follows industry best practices

## How to Control Log Levels

### Option 1: Edit logback.xml (Recommended)

Edit `src/main/resources/logback.xml` and change the log level:

```xml
<!-- For DEBUG logging (detailed, all operations) -->
<logger name="com.lockfree" level="DEBUG" additivity="false">
    <appender-ref ref="CONSOLE" />
    <appender-ref ref="ASYNC" />
</logger>

<!-- For INFO logging (summary only, recommended for production) -->
<logger name="com.lockfree" level="INFO" additivity="false">
    <appender-ref ref="CONSOLE" />
    <appender-ref ref="ASYNC" />
</logger>
```

Then rebuild:
```bash
mvn clean compile
```

### Option 2: Runtime System Property

Override log level without changing files:

```bash
# Set to INFO level
mvn exec:java "-Dexec.mainClass=com.lockfree.DemoApplication" "-Dlogback.configurationFile=logback-info.xml"

# Or use JVM system property
java -Dcom.lockfree.level=INFO -jar target/lock-free-stack-1.0.0.jar
```

### Option 3: Environment-Specific Configuration Files

Create multiple logback configuration files:

```
src/main/resources/
  ├── logback.xml           # Default (DEBUG)
  ├── logback-dev.xml       # Development (DEBUG)
  ├── logback-test.xml      # Testing (INFO)
  └── logback-prod.xml      # Production (WARN)
```

Specify which to use:
```bash
mvn exec:java "-Dlogback.configurationFile=logback-prod.xml"
```

## Log Level Comparison

### DEBUG Level (Detailed)
```
18:12:04.632 [pool-1-thread-1] DEBUG com.lockfree.DemoApplication - [Producer-1] Generated and pushed: INV00001
18:12:04.632 [pool-1-thread-3] DEBUG com.lockfree.DemoApplication - [Producer-3] Generated and pushed: INV00003
18:12:04.632 [pool-1-thread-5] DEBUG com.lockfree.DemoApplication - [Producer-5] Generated and pushed: INV00005
...hundreds of debug lines...
18:12:05.196 [pool-1-thread-6] DEBUG com.lockfree.DemoApplication - Consumer-1 started processing
18:12:05.196 [pool-1-thread-7] DEBUG com.lockfree.DemoApplication - [Consumer-2] Processing: INV00099 - Amount: $3682.23
```

### INFO Level (Summary)
```
18:12:04.627 [main] INFO  com.lockfree.DemoApplication - Lock-Free Stack Demo - Invoice Processing System
18:12:04.630 [main] INFO  com.lockfree.DemoApplication - Demo 1: Basic Operations
18:12:04.630 [main] INFO  com.lockfree.DemoApplication - Pushing invoices onto the stack...
18:12:04.630 [main] INFO  com.lockfree.DemoApplication - Stack size: 3
18:12:05.059 [pool-1-thread-4] INFO  com.lockfree.DemoApplication - Producer-4 completed: 20 invoices generated
18:12:05.679 [main] INFO  com.lockfree.DemoApplication -   Data integrity: ✓ PASSED
```

## Performance Impact

The logging framework is highly optimized and checks the log level **before** constructing log messages:

```java
// This is efficient - message only constructed if DEBUG enabled
logger.debug("[Producer-{}] Generated: {}", id, invoice);

### Why Manual Checks Are Unnecessary

1. **SLF4J is lazy**: Parameters are only evaluated if the log level is enabled
2. **Parameterized logging**: `{}` placeholders prevent string concatenation
3. **Level checking**: Logger internally checks `isDebugEnabled()` automatically
4. **Compiled out**: Some JVMs can optimize away disabled log calls

## Recommended Settings

| Environment | Level | Reason |
|-------------|-------|--------|
| **Development** | DEBUG | See all operations for debugging |
| **Testing** | INFO | Reduce noise, focus on results |
| **Staging** | INFO | Production-like, but verbose enough to troubleshoot |
| **Production** | WARN | Only warnings and errors for performance |

## Example: Switching to INFO Level

**Before (DEBUG - verbose):**
```
18:12:04.632 [pool-1-thread-1] DEBUG - [Producer-1] Generated and pushed: INV00001
18:12:04.632 [pool-1-thread-2] DEBUG - [Producer-2] Generated and pushed: INV00002
18:12:04.632 [pool-1-thread-3] DEBUG - [Producer-3] Generated and pushed: INV00003
... (100 more lines) ...
18:12:05.059 [pool-1-thread-4] INFO  - Producer-4 completed: 20 invoices generated
```

**After (INFO - concise):**
```
18:12:04.627 [main] INFO - Starting 5 producer threads and 3 consumer threads...
18:12:05.059 [pool-1-thread-1] INFO - Producer-1 completed: 20 invoices generated
18:12:05.105 [pool-1-thread-5] INFO - Producer-5 completed: 20 invoices generated
18:12:05.679 [main] INFO - Data integrity: ✓ PASSED
```

## Quick Reference

```xml
<!-- src/main/resources/logback.xml -->

<!-- Show everything (development) -->
<logger name="com.lockfree" level="DEBUG" />

<!-- Show summaries only (production) -->
<logger name="com.lockfree" level="INFO" />

<!-- Show only warnings and errors (strict production) -->
<logger name="com.lockfree" level="WARN" />

<!-- Show only errors (troubleshooting) -->
<logger name="com.lockfree" level="ERROR" />
```

## Summary

Debug logging is properly controlled through `logback.xml` where it belongs. Simply change the log level in the configuration file and rebuild - no application configuration or code changes needed!
