# Lock-Free Stack - Thread-Safe Stack Implementation

A high-performance, thread-safe lock-free stack implementation in Java using atomic operations and Compare-And-Swap (CAS) technique. This project demonstrates concurrent data structures suitable for multi-threaded environments without traditional locking mechanisms.

## Overview

This implementation provides a generic lock-free stack that supports concurrent `push` and `pop` operations from multiple threads. The stack uses `AtomicReference` and CAS operations to ensure thread safety without locks, making it highly efficient for concurrent scenarios.

## Features

- **Lock-Free**: No blocking operations - threads always make progress
- **Thread-Safe**: Safe concurrent access from multiple threads
- **Generic**: Works with any object type
- **High Performance**: Uses atomic operations instead of locks
- **Well-Tested**: Comprehensive unit tests including concurrency tests
- **Production-Ready**: Includes proper error handling and edge case coverage
- **Modern Logging**: Uses SLF4J with Logback for structured, configurable logging

## Architecture

The project is organized into two main packages for clear separation of concerns:

### Core Stack Library (`com.lockfree.stack`)

1. **LockFreeStack\<T\>** - Main stack implementation
   - Uses `AtomicReference<Node<T>>` for the top pointer
   - Implements CAS-based push and pop operations
   - Thread-safe without explicit locking
   - Generic and reusable

2. **Node\<T\>** - Stack node structure
   - Immutable node containing value and next reference
   - Package-private to ensure encapsulation
   - Used internally by the stack

### Demo Application (`com.lockfree.demo`)

3. **DemoApplication** - Demonstration application
   - Showcases stack capabilities
   - Three demo scenarios: basic, concurrent, and performance
   - Production-grade example usage

4. **AppConfiguration** - Configuration manager
   - Loads settings from `application.properties`
   - Singleton pattern for global access
   - Type-safe property accessors

5. **Invoice** - Sample domain class
   - Demonstrates stack usage with real-world objects
   - Used in demo application

This separation allows the core stack library to be used independently of the demo code.

### Project Structure

```
lock-free-stack/
├── docs/
│   ├── CONFIGURATION_GUIDE.md    # Configuration guide
│   └── LOGGING_CONTROL.md        # Logging control guide
├── src/
│   ├── main/
│   │   ├── java/com/lockfree/
│   │   │   ├── stack/                     # Core Stack Library
│   │   │   │   ├── LockFreeStack.java    # Main stack implementation
│   │   │   │   └── Node.java             # Stack node (package-private)
│   │   │   └── demo/                     # Demo Application
│   │   │       ├── DemoApplication.java  # Demo runner
│   │   │       ├── Invoice.java          # Sample domain object
│   │   │       └── AppConfiguration.java # Configuration manager
│   │   └── resources/
│   │       ├── application.properties    # Application settings
│   │       └── logback.xml              # Logging configuration
│   └── test/
│       └── java/com/lockfree/
│           └── stack/
│               └── LockFreeStackTest.java # Unit tests
├── pom.xml
├── README.md
```

## Getting Started

### Prerequisites

- **Java**: Version 21 or higher (tested with Java 25)
- **Maven**: Version 3.6 or higher

### Key Dependencies

- **SLF4J 2.0.9**: Modern logging facade
- **Logback 1.4.14**: High-performance logging implementation
- **JUnit 5.10.1**: For comprehensive unit testing

### Java Configuration

If you have Java 25 installed, ensure your `JAVA_HOME` environment variable is set:

**Windows (PowerShell):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
```

**Windows (Command Prompt):**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-25
```

**Linux/Mac:**
```bash
export JAVA_HOME=/path/to/java-25
```

Verify your Java installation:
```bash
java -version
```

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd java-multithreading-2
```

2. Build the project:
```bash
mvn clean compile
```

3. Run tests:
```bash
mvn test
```

4. Run the demo application:
```bash
mvn exec:java "-Dexec.mainClass=com.lockfree.demo.DemoApplication"
```

## Usage

### Basic Example

```java
import com.lockfree.stack.LockFreeStack;

// Create a stack
LockFreeStack<Integer> stack = new LockFreeStack<>();

// Push elements
stack.push(1);
stack.push(2);
stack.push(3);

// Pop elements (LIFO order)
Integer value = stack.pop(); // Returns 3
value = stack.pop();         // Returns 2
value = stack.pop();         // Returns 1

// Check if empty
boolean isEmpty = stack.isEmpty(); // true
```

### Concurrent Usage

```java
LockFreeStack<String> stack = new LockFreeStack<>();
ExecutorService executor = Executors.newFixedThreadPool(10);

// Multiple threads pushing concurrently
for (int i = 0; i < 10; i++) {
    final int threadId = i;
    executor.submit(() -> {
        for (int j = 0; j < 1000; j++) {
            stack.push("Thread-" + threadId + "-Item-" + j);
        }
    });
}

// Multiple threads popping concurrently
for (int i = 0; i < 5; i++) {
    executor.submit(() -> {
        String item;
        while ((item = stack.pop()) != null) {
            // Process item
            System.out.println("Processing: " + item);
        }
    });
}

executor.shutdown();
```

### Using with Custom Objects

```java
import com.lockfree.stack.LockFreeStack;
import com.lockfree.demo.Invoice;
import java.time.LocalDate;

LockFreeStack<Invoice> invoiceStack = new LockFreeStack<>();

// Create and push invoices
Invoice invoice1 = new Invoice("INV001", "Customer A", 1500.00, LocalDate.now());
Invoice invoice2 = new Invoice("INV002", "Customer B", 2500.00, LocalDate.now());

invoiceStack.push(invoice1);
invoiceStack.push(invoice2);

// Process invoices
Invoice inv = invoiceStack.pop();
System.out.println("Processing: " + inv);
```

## API Reference

### LockFreeStack\<T\>

#### Methods

- `void push(T value)` - Pushes an element onto the stack
  - Throws `NullPointerException` if value is null
  - Thread-safe, lock-free operation

- `T pop()` - Removes and returns the top element
  - Returns `null` if stack is empty
  - Thread-safe, lock-free operation

- `T peek()` - Returns the top element without removing it
  - Returns `null` if stack is empty
  - Non-destructive operation

- `boolean isEmpty()` - Checks if the stack is empty
  - Returns `true` if empty, `false` otherwise

- `int size()` - Returns the number of elements
  - Note: May be approximate in highly concurrent scenarios

- `void clear()` - Removes all elements from the stack

## Testing

The project includes comprehensive unit tests:

```bash
# Run all tests
mvn test

# Run with verbose output
mvn test -X

# Run specific test class
mvn test -Dtest=LockFreeStackTest
```

### Test Coverage

- Basic operations (push, pop, peek, isEmpty)
- Edge cases (empty stack, null values)
- LIFO ordering verification
- Concurrent push operations
- Concurrent pop operations
- Mixed concurrent operations
- Stress tests with high thread counts
- Data integrity verification
- Custom object handling

## Demo Application

The demo application showcases three scenarios:

1. **Basic Operations** - Simple push/pop examples
2. **Concurrent Operations** - Multiple producers and consumers
3. **Performance Test** - Stress test with metrics

Run the demo:
```bash
mvn exec:java "-Dexec.mainClass=com.lockfree.demo.DemoApplication"
```

Expected output includes:
- Visual demonstration of concurrent operations
- Performance metrics (operations per second)
- Data integrity verification

## Build Commands

```bash
# Clean build artifacts
mvn clean

# Compile source code
mvn compile

# Run tests
mvn test

# Package as JAR
mvn package

# Run demo
mvn exec:java "-Dexec.mainClass=com.lockfree.demo.DemoApplication"

# Generate test reports
mvn surefire-report:report
```

## Performance

The lock-free stack provides excellent performance characteristics:

- **No Lock Contention**: Threads never block waiting for locks
- **CAS Efficiency**: Hardware-level atomic operations
- **Scalability**: Performance scales with thread count
- **Low Latency**: Minimal overhead per operation

Typical performance (on modern hardware):
- 1M+ operations per second (single-threaded)
- Scales well with multiple threads due to lock-free design

## Configuration

For configuration options, see [CONFIGURATION_GUIDE.md](docs/CONFIGURATION_GUIDE.md).

## Logging

The application uses **SLF4J with Logback** for professional-grade logging:

### Log Levels
- **DEBUG**: Detailed operations (individual push/pop operations)
- **INFO**: Key events (thread completion, test results)
- **WARN**: Warning conditions (thread interruptions)
- **ERROR**: Error conditions (data integrity failures)

**Note:** Debug logging is controlled by the log level in `logback.xml`, not by application configuration.

For logging options, see [LOGGING_CONTROL.md](docs/LOGGING_CONTROL.md).

## How It Works

### Compare-And-Swap (CAS)

The stack uses CAS operations to atomically update the top pointer:

```java
do {
    oldTop = top.get();
    newNode = new Node<>(value, oldTop);
} while (!top.compareAndSet(oldTop, newNode));
```

**CAS Logic:**
1. Read current top value
2. Create new node pointing to current top
3. Attempt to update top to new node
4. If top changed (by another thread), retry
5. Success when top is successfully updated

### Thread Safety Without Locks

- **AtomicReference**: Provides atomic read/write operations
- **CAS Retry Loop**: Handles concurrent modifications
- **Immutable Nodes**: Prevents shared state issues
- **No Blocking**: Threads always make progress

## Known Limitations

1. **Size Accuracy**: `size()` may be approximate under high concurrency
2. **Memory**: Nodes are not reused (relies on garbage collection)
3. **ABA Problem**: Not an issue for this implementation but worth noting for modifications

## License

This project is licensed under the terms specified in the LICENSE file.

## Further Reading

- [Java Concurrency in Practice](https://jcip.net/)
- [AtomicReference Documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/AtomicReference.html)
- [Lock-Free Data Structures](https://en.wikipedia.org/wiki/Non-blocking_algorithm)
- [Compare-and-Swap](https://en.wikipedia.org/wiki/Compare-and-swap)

## Use Cases

Suitable for:
- High-concurrency task queues
- Event processing systems
- Invoice/order processing pipelines
- Work-stealing algorithms
- Actor model implementations
- Real-time data processing
