# LRU Cache Implementation in Java

A professional implementation of Least Recently Used (LRU) Cache using HashMap and Doubly Linked List to understand core **Data Structures and Algorithms** concepts.

## 🎯 Features

- ✅ **O(1) Time Complexity** for get and put operations
- ✅ **Generic Type Support** - Works with any key-value types
- ✅ **Statistics Tracking** - Hit rate, miss rate, evictions
- ✅ **Input Validation** - Handles edge cases
- ✅ **Comprehensive Testing** - Multiple demo scenarios

## 🛠️ Tech Stack

- **Language:** Java 17
- **Data Structures:** HashMap + Doubly Linked List
- **Design Pattern:** Generic Programming

## 📊 Key Algorithms

### Time Complexity
- `get(key)`: **O(1)**
- `put(key, value)`: **O(1)**

### Space Complexity
- **O(capacity)** - Stores at most `capacity` elements

## 🎮 How to Run
```bash
# Compile
javac LRUCache.java

# Run
java LRUCache
```

## 📖 Usage Example
```java
// Create cache with capacity 3
LRUCache<Integer, String> cache = new LRUCache<>(3);

// Add items
cache.put(1, "Apple");
cache.put(2, "Banana");
cache.put(3, "Cherry");

// Get item (moves to front)
String value = cache.get(1);  // Returns "Apple"

// Add 4th item (evicts least recently used)
cache.put(4, "Date");  // Evicts key 2

// Check statistics
cache.printStatistics();
```

## 🧠 Why LRU Cache?

LRU Cache is used in:
- Web browsers (caching pages)
- Operating systems (memory management)
- Databases (query result caching)
- CDNs (content delivery)

## 👨‍💻 Author

**Roshan Kumar**  
MCA Student | Data Structures & Algorithms Enthusiast

## 📄 License

This project is open source and available for educational purposes.
```

---

### **File 2: .gitignore**
```
# Compiled class files
*.class

# IDE files
.idea/
*.iml
out/

# OS files
.DS_Store
Thumbs.db
