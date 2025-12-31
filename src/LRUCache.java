import java.util.HashMap;

/**
 * Enhanced LRU (Least Recently Used) Cache Implementation
 * MCA Student Project - Data Structures & Algorithms
 *
 * Features:
 * - Generic key-value pairs support
 * - O(1) get and put operations
 * - Statistics tracking (hit rate, miss rate)
 * - Cache visualization
 * - Input validation
 *
 * @author Roshan Kumar
 * @version 2.0
 */

// Node class for Doubly Linked List - now supports generic types
class Node<K, V> {
    K key;
    V value;
    Node<K, V> prev;
    Node<K, V> next;

    public Node(K key, V value) {
        this.key = key;
        this.value = value;
    }
}

public class LRUCache<K, V> {

    // HashMap to store key -> Node mapping for O(1) access
    private HashMap<K, Node<K, V>> cache;

    // Capacity of the cache
    private final int capacity;

    // Current size of cache
    private int size;

    // Dummy head and tail nodes for easier list manipulation
    private Node<K, V> head;
    private Node<K, V> tail;

    // Statistics tracking
    private int hitCount;
    private int missCount;
    private int evictionCount;
    private int totalRequests;

    /**
     * Constructor: Initialize LRU Cache with given capacity
     * @param capacity Maximum number of items cache can hold
     * @throws IllegalArgumentException if capacity <= 0
     */
    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive!");
        }

        this.capacity = capacity;
        this.size = 0;
        this.cache = new HashMap<>();

        // Initialize statistics
        this.hitCount = 0;
        this.missCount = 0;
        this.evictionCount = 0;
        this.totalRequests = 0;

        // Create dummy head and tail nodes
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);

        // Connect head and tail
        head.next = tail;
        tail.prev = head;
    }

    /**
     * GET Operation: Retrieve value for given key
     * Time Complexity: O(1)
     *
     * @param key The key to look up
     * @return Value associated with key, or null if not found
     */
    public V get(K key) {
        totalRequests++;

        // Validate input
        if (key == null) {
            System.out.println("GET null -> Invalid key");
            return null;
        }

        // Check if key exists in cache
        if (!cache.containsKey(key)) {
            missCount++;
            System.out.println("GET " + key + " -> Cache MISS (not found)");
            return null;
        }

        // Get the node from HashMap
        Node<K, V> node = cache.get(key);

        // Move this node to front (mark as recently used)
        moveToFront(node);

        hitCount++;
        System.out.println("GET " + key + " -> " + node.value + " (Cache HIT)");
        return node.value;
    }

    /**
     * PUT Operation: Add or update key-value pair
     * Time Complexity: O(1)
     *
     * @param key The key to insert/update
     * @param value The value to associate with the key
     */
    public void put(K key, V value) {
        // Validate input
        if (key == null || value == null) {
            System.out.println("PUT " + key + "=" + value + " -> Invalid input (null not allowed)");
            return;
        }

        // Case 1: Key already exists - update and move to front
        if (cache.containsKey(key)) {
            Node<K, V> node = cache.get(key);
            node.value = value;  // Update value
            moveToFront(node);   // Move to front
            System.out.println("PUT " + key + "=" + value + " (Updated existing key)");
            return;
        }

        // Case 2: New key - create new node
        Node<K, V> newNode = new Node<>(key, value);

        // Add to HashMap
        cache.put(key, newNode);

        // Add to front of linked list
        addToFront(newNode);
        size++;

        System.out.println("PUT " + key + "=" + value + " (Added new key)");

        // If capacity exceeded, remove least recently used
        if (size > capacity) {
            Node<K, V> lruNode = removeLRU();
            cache.remove(lruNode.key);
            size--;
            evictionCount++;
            System.out.println("  -> EVICTED key " + lruNode.key + " (LRU)");
        }
    }

    /**
     * Check if cache contains a key
     * @param key The key to check
     * @return true if key exists, false otherwise
     */
    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }

    /**
     * Get current size of cache
     * @return Number of items currently in cache
     */
    public int size() {
        return size;
    }

    /**
     * Get maximum capacity of cache
     * @return Maximum number of items cache can hold
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Check if cache is empty
     * @return true if cache has no items
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Check if cache is full
     * @return true if cache is at capacity
     */
    public boolean isFull() {
        return size == capacity;
    }

    /**
     * Clear all items from cache
     */
    public void clear() {
        cache.clear();
        head.next = tail;
        tail.prev = head;
        size = 0;
        System.out.println("Cache cleared!");
    }

    // ==================== STATISTICS METHODS ====================

    /**
     * Get cache hit rate
     * @return Hit rate as percentage (0-100)
     */
    public double getHitRate() {
        if (totalRequests == 0) return 0.0;
        return (hitCount * 100.0) / totalRequests;
    }

    /**
     * Get cache miss rate
     * @return Miss rate as percentage (0-100)
     */
    public double getMissRate() {
        if (totalRequests == 0) return 0.0;
        return (missCount * 100.0) / totalRequests;
    }

    /**
     * Get total number of hits
     * @return Number of successful cache retrievals
     */
    public int getHitCount() {
        return hitCount;
    }

    /**
     * Get total number of misses
     * @return Number of failed cache retrievals
     */
    public int getMissCount() {
        return missCount;
    }

    /**
     * Get total number of evictions
     * @return Number of items evicted due to capacity
     */
    public int getEvictionCount() {
        return evictionCount;
    }

    /**
     * Get total number of get requests
     * @return Total get operations performed
     */
    public int getTotalRequests() {
        return totalRequests;
    }

    /**
     * Print detailed cache statistics
     */
    public void printStatistics() {
        System.out.println("\n========== CACHE STATISTICS ==========");
        System.out.println("Capacity: " + capacity);
        System.out.println("Current Size: " + size);
        System.out.println("Total GET Requests: " + totalRequests);
        System.out.println("Cache Hits: " + hitCount);
        System.out.println("Cache Misses: " + missCount);
        System.out.printf("Hit Rate: %.2f%%\n", getHitRate());
        System.out.printf("Miss Rate: %.2f%%\n", getMissRate());
        System.out.println("Total Evictions: " + evictionCount);
        System.out.println("======================================\n");
    }

    /**
     * Reset all statistics counters
     */
    public void resetStatistics() {
        hitCount = 0;
        missCount = 0;
        evictionCount = 0;
        totalRequests = 0;
        System.out.println("Statistics reset!");
    }

    // ==================== HELPER METHODS ====================

    /**
     * Move existing node to front of list (most recently used position)
     */
    private void moveToFront(Node<K, V> node) {
        removeNode(node);
        addToFront(node);
    }

    /**
     * Add node right after head (most recently used position)
     */
    private void addToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    /**
     * Remove node from its current position in list
     */
    private void removeNode(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    /**
     * Remove and return least recently used node (before tail)
     */
    private Node<K, V> removeLRU() {
        Node<K, V> lruNode = tail.prev;
        removeNode(lruNode);
        return lruNode;
    }

    /**
     * Display current cache state (for visualization/debugging)
     */
    public void displayCache() {
        if (isEmpty()) {
            System.out.println("Cache is EMPTY");
            return;
        }

        System.out.print("Cache [MRU -> LRU]: ");
        Node<K, V> current = head.next;
        while (current != tail) {
            System.out.print(current.key + "=" + current.value);
            if (current.next != tail) {
                System.out.print(" -> ");
            }
            current = current.next;
        }
        System.out.println(" [Size: " + size + "/" + capacity + "]\n");
    }

    // ==================== MAIN METHOD - DEMONSTRATION ====================

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║   ENHANCED LRU CACHE DEMONSTRATION         ║");
        System.out.println("║   Roshan - MCA Student DSA Project                  ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        // Demo 1: Integer Cache
        demonstrateIntegerCache();

        // Demo 2: String Cache
        demonstrateStringCache();

        // Demo 3: Statistics Tracking
        demonstrateStatistics();
    }

    /**
     * Demo 1: Basic Integer Cache Operations
     */
    private static void demonstrateIntegerCache() {
        System.out.println("\n========== DEMO 1: INTEGER CACHE ==========");
        System.out.println("Creating cache with capacity = 3\n");

        LRUCache<Integer, Integer> cache = new LRUCache<>(3);

        // Adding elements
        System.out.println("--- Adding Elements ---");
        cache.put(1, 100);
        cache.displayCache();

        cache.put(2, 200);
        cache.displayCache();

        cache.put(3, 300);
        cache.displayCache();

        // Accessing elements
        System.out.println("--- Accessing Elements ---");
        cache.get(1);
        cache.displayCache();

        // Exceeding capacity
        System.out.println("--- Adding 4th Element (Eviction) ---");
        cache.put(4, 400);
        cache.displayCache();

        // Cache miss
        System.out.println("--- Cache Miss ---");
        cache.get(2);
        cache.displayCache();

        // Update existing
        System.out.println("--- Updating Existing Key ---");
        cache.put(3, 3000);
        cache.displayCache();
    }

    /**
     * Demo 2: String Cache (Generic Type Support)
     */
    private static void demonstrateStringCache() {
        System.out.println("\n========== DEMO 2: STRING CACHE (GENERIC) ==========");
        System.out.println("Creating cache with capacity = 4\n");

        LRUCache<String, String> cache = new LRUCache<>(4);

        // Store user data
        System.out.println("--- Storing User Data ---");
        cache.put("user1", "Alice");
        cache.put("user2", "Bob");
        cache.put("user3", "Charlie");
        cache.put("user4", "David");
        cache.displayCache();

        // Access users
        System.out.println("--- Accessing Users ---");
        cache.get("user1");
        cache.get("user3");
        cache.displayCache();

        // Add new user (evicts LRU)
        System.out.println("--- Adding New User ---");
        cache.put("user5", "Eve");
        cache.displayCache();
    }

    /**
     * Demo 3: Statistics Tracking
     */
    private static void demonstrateStatistics() {
        System.out.println("\n========== DEMO 3: STATISTICS TRACKING ==========");
        System.out.println("Creating cache with capacity = 5\n");

        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Simulate workload
        System.out.println("--- Simulating Workload ---");
        cache.put(1, "Page1");
        cache.put(2, "Page2");
        cache.put(3, "Page3");
        cache.put(4, "Page4");
        cache.put(5, "Page5");

        // Mix of hits and misses
        cache.get(1);  // Hit
        cache.get(2);  // Hit
        cache.get(6);  // Miss
        cache.get(1);  // Hit
        cache.get(7);  // Miss
        cache.get(3);  // Hit
        cache.get(8);  // Miss
        cache.get(2);  // Hit

        // Print statistics
        cache.printStatistics();

        // Test utility methods
        System.out.println("--- Utility Methods ---");
        System.out.println("Is cache full? " + cache.isFull());
        System.out.println("Is cache empty? " + cache.isEmpty());
        System.out.println("Cache size: " + cache.size());
        System.out.println("Cache capacity: " + cache.getCapacity());
        System.out.println("Contains key 3? " + cache.containsKey(3));
        System.out.println("Contains key 10? " + cache.containsKey(10));

        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   DEMONSTRATION COMPLETE!                  ║");
        System.out.println("╚════════════════════════════════════════════╝");
    }
}