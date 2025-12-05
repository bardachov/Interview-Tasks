/**
 * Represents a database connection (mock implementation for demonstration).
 * In a real scenario, this would wrap an actual database connection.
 */
public class Connection {
    private final int id;
    private boolean inUse;

    public Connection(int id) {
        this.id = id;
        this.inUse = false;
    }

    public int getId() {
        return id;
    }

    public boolean isInUse() {
        return inUse;
    }

    public void setInUse(boolean inUse) {
        this.inUse = inUse;
    }

    /**
     * Simulates executing a query on the connection.
     */
    public void executeQuery(String query) {
        System.out.println("Connection " + id + " executing: " + query);
    }

    /**
     * Closes the connection (mock implementation).
     */
    public void close() {
        System.out.println("Connection " + id + " closed.");
    }

    @Override
    public String toString() {
        return "Connection{id=" + id + ", inUse=" + inUse + "}";
    }
}
