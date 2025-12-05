import java.util.concurrent.TimeUnit;

/**
 * Demonstrates the usage of the ConnectionPool class.
 */
public class ConnectionPoolDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Connection Pool Demo ===\n");
        
        // Create a pool with 3 connections
        ConnectionPool pool = new ConnectionPool(3);
        
        try {
            System.out.println("\n--- Basic Usage ---");
            
            // Get connections from the pool
            Connection conn1 = pool.getConnection();
            Connection conn2 = pool.getConnection();
            
            System.out.println("Available connections: " + pool.getAvailableConnectionCount());
            
            // Use the connections
            conn1.executeQuery("SELECT * FROM users");
            conn2.executeQuery("SELECT * FROM orders");
            
            // Release connections back to the pool
            pool.releaseConnection(conn1);
            pool.releaseConnection(conn2);
            
            System.out.println("Available connections after release: " + pool.getAvailableConnectionCount());
            
            System.out.println("\n--- Timeout Usage ---");
            
            // Demonstrate timeout-based acquisition
            Connection conn3 = pool.getConnection(1, TimeUnit.SECONDS);
            if (conn3 != null) {
                System.out.println("Got connection with timeout");
                pool.releaseConnection(conn3);
            }
            
            System.out.println("\n--- Multi-threaded Usage ---");
            
            // Demonstrate concurrent access
            Thread[] threads = new Thread[5];
            for (int i = 0; i < 5; i++) {
                final int threadId = i;
                threads[i] = new Thread(() -> {
                    try {
                        Connection conn = pool.getConnection();
                        System.out.println("Thread " + threadId + " got " + conn);
                        
                        // Simulate some work
                        Thread.sleep(100);
                        
                        pool.releaseConnection(conn);
                        System.out.println("Thread " + threadId + " released connection");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                threads[i].start();
            }
            
            // Wait for all threads to complete
            for (Thread thread : threads) {
                thread.join();
            }
            
            System.out.println("\n--- Pool Statistics ---");
            System.out.println("Pool size: " + pool.getPoolSize());
            System.out.println("Available connections: " + pool.getAvailableConnectionCount());
            System.out.println("Pool shutdown: " + pool.isShutdown());
            
        } catch (InterruptedException e) {
            System.err.println("Demo interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            // Clean shutdown
            System.out.println("\n--- Shutting Down ---");
            pool.shutdown();
        }
        
        System.out.println("\n=== Demo Complete ===");
    }
}
