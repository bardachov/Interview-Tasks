import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A simple Connection Pool implementation.
 * 
 * This class manages a pool of database connections (mock) that can be
 * acquired and released by clients. It provides thread-safe operations
 * for getting and releasing connections.
 * 
 * Key features:
 * - Fixed pool size specified at creation
 * - Thread-safe connection acquisition and release
 * - Timeout support for acquiring connections
 * - Proper shutdown mechanism
 */
public class ConnectionPool {
    private final int poolSize;
    private final BlockingQueue<Connection> availableConnections;
    private final Set<Connection> allConnections;
    private final ReentrantLock shutdownLock;
    private volatile boolean isShutdown;

    /**
     * Creates a new connection pool with the specified size.
     * 
     * @param poolSize the number of connections to create in the pool
     * @throws IllegalArgumentException if poolSize is less than 1
     */
    public ConnectionPool(int poolSize) {
        if (poolSize < 1) {
            throw new IllegalArgumentException("Pool size must be at least 1");
        }
        
        this.poolSize = poolSize;
        this.availableConnections = new LinkedBlockingQueue<>(poolSize);
        this.allConnections = new HashSet<>(poolSize);
        this.shutdownLock = new ReentrantLock();
        this.isShutdown = false;
        
        initializePool();
    }

    /**
     * Initializes the pool by creating all connections.
     */
    private void initializePool() {
        for (int i = 0; i < poolSize; i++) {
            Connection connection = new Connection(i + 1);
            allConnections.add(connection);
            availableConnections.offer(connection);
        }
        System.out.println("Connection pool initialized with " + poolSize + " connections.");
    }

    /**
     * Acquires a connection from the pool.
     * This method blocks until a connection becomes available.
     * 
     * @return a connection from the pool
     * @throws InterruptedException if the thread is interrupted while waiting
     * @throws IllegalStateException if the pool has been shutdown
     */
    public Connection getConnection() throws InterruptedException {
        if (isShutdown) {
            throw new IllegalStateException("Connection pool has been shutdown");
        }
        
        Connection connection = availableConnections.take();
        
        shutdownLock.lock();
        try {
            if (isShutdown) {
                throw new IllegalStateException("Connection pool has been shutdown");
            }
            connection.setInUse(true);
            System.out.println("Connection " + connection.getId() + " acquired.");
            return connection;
        } finally {
            shutdownLock.unlock();
        }
    }

    /**
     * Attempts to acquire a connection from the pool within the specified timeout.
     * 
     * @param timeout the maximum time to wait
     * @param unit the time unit of the timeout argument
     * @return a connection from the pool, or null if timeout expires
     * @throws InterruptedException if the thread is interrupted while waiting
     * @throws IllegalStateException if the pool has been shutdown
     */
    public Connection getConnection(long timeout, TimeUnit unit) throws InterruptedException {
        if (isShutdown) {
            throw new IllegalStateException("Connection pool has been shutdown");
        }
        
        Connection connection = availableConnections.poll(timeout, unit);
        if (connection != null) {
            shutdownLock.lock();
            try {
                if (isShutdown) {
                    throw new IllegalStateException("Connection pool has been shutdown");
                }
                connection.setInUse(true);
                System.out.println("Connection " + connection.getId() + " acquired.");
            } finally {
                shutdownLock.unlock();
            }
        }
        return connection;
    }

    /**
     * Releases a connection back to the pool.
     * 
     * @param connection the connection to release
     * @throws IllegalArgumentException if the connection is null or doesn't belong to this pool
     * @throws IllegalStateException if the pool has been shutdown or connection already released
     */
    public void releaseConnection(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        
        if (!allConnections.contains(connection)) {
            throw new IllegalArgumentException("Connection does not belong to this pool");
        }
        
        shutdownLock.lock();
        try {
            if (isShutdown) {
                throw new IllegalStateException("Connection pool has been shutdown");
            }
            
            if (!connection.isInUse()) {
                throw new IllegalStateException("Connection has already been released");
            }
            
            connection.setInUse(false);
            availableConnections.offer(connection);
            System.out.println("Connection " + connection.getId() + " released back to pool.");
        } finally {
            shutdownLock.unlock();
        }
    }

    /**
     * Returns the current number of available connections in the pool.
     * 
     * @return the number of available connections
     */
    public int getAvailableConnectionCount() {
        return availableConnections.size();
    }

    /**
     * Returns the total pool size.
     * 
     * @return the total number of connections in the pool
     */
    public int getPoolSize() {
        return poolSize;
    }

    /**
     * Checks if the pool has been shutdown.
     * 
     * @return true if the pool has been shutdown
     */
    public boolean isShutdown() {
        return isShutdown;
    }

    /**
     * Shuts down the connection pool, closing all connections.
     * After shutdown, no new connections can be acquired.
     */
    public void shutdown() {
        shutdownLock.lock();
        try {
            if (isShutdown) {
                return;
            }
            
            isShutdown = true;
            availableConnections.clear();
            
            for (Connection connection : allConnections) {
                connection.close();
            }
            
            allConnections.clear();
            System.out.println("Connection pool has been shutdown.");
        } finally {
            shutdownLock.unlock();
        }
    }
}
