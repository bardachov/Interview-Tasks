# Task 1: Connection Pool Implementation

## Problem Description

Implement a Connection Pool class that manages a pool of database connections. The connection pool should efficiently manage a fixed number of connections that can be acquired and released by multiple threads.

## Key Concepts

A **Connection Pool** is a cache of database connections maintained so that connections can be reused when needed. Creating new database connections is expensive, so connection pools help improve performance by:

1. Reducing the overhead of creating new connections
2. Limiting the number of concurrent connections to the database
3. Providing a mechanism for connection reuse

## Requirements

The connection pool should provide:

1. **Initialization** - Create a pool with a specified number of connections
2. **Acquire Connection** - Get an available connection from the pool (blocking if none available)
3. **Release Connection** - Return a connection back to the pool
4. **Shutdown** - Clean up all connections when the pool is no longer needed
5. **Thread Safety** - Support concurrent access from multiple threads

## Solution

### Classes

- **Connection.java** - A mock connection class representing a database connection
- **ConnectionPool.java** - The main connection pool implementation
- **ConnectionPoolDemo.java** - A demonstration of how to use the connection pool

### Key Methods

```java
// Create a pool with 5 connections
ConnectionPool pool = new ConnectionPool(5);

// Get a connection (blocks if none available)
Connection conn = pool.getConnection();

// Get a connection with timeout
Connection conn = pool.getConnection(5, TimeUnit.SECONDS);

// Release connection back to pool
pool.releaseConnection(conn);

// Get pool statistics
int available = pool.getAvailableConnectionCount();
int total = pool.getPoolSize();

// Shutdown the pool
pool.shutdown();
```

## How to Run

```bash
# Compile
javac src/*.java -d out

# Run the demo
java -cp out ConnectionPoolDemo
```

## Interview Discussion Points

1. **Why use BlockingQueue?**
   - Provides thread-safe operations
   - Has built-in blocking semantics for when pool is empty

2. **Why volatile for isShutdown?**
   - Ensures visibility across threads
   - Prevents threads from acquiring connections after shutdown

3. **What about connection validation?**
   - In real implementations, you'd validate connections before returning them
   - Could add a `validateConnection()` method

4. **How to handle connection timeouts?**
   - The pool supports timeout-based acquisition
   - Real connections would also need idle timeout handling

5. **What about connection leaks?**
   - Could implement a timer to reclaim long-held connections
   - Could track which thread acquired each connection
