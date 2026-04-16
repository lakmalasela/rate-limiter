# DESIGN.md

## 1. Algorithms Chosen

I implemented two rate-limiting algorithms:

### 1. Fixed Window Counter

This algorithm tracks the number of requests within a fixed time window (e.g., 1 minute). Each key maintains a counter and a window start timestamp.

**Advantages:**

* Simple to implement and understand
* Low memory overhead (only one counter per key)
* Constant time complexity (O(1))

**Disadvantages:**

* Boundary problem: a client can send bursts at the edge of windows (e.g., 5 requests at the end of one window and 5 immediately after reset)

---

### 2. Token Bucket

This algorithm maintains a bucket of tokens that refill over time. Each request consumes one token. If no tokens are available, the request is rejected.

**Advantages:**

* Handles burst traffic gracefully
* Provides smoother rate limiting compared to fixed window
* Widely used in real-world systems

**Disadvantages:**

* Slightly more complex implementation
* Requires floating-point calculations for refill logic

---

### Why these two?

I chose Fixed Window for its simplicity and Token Bucket for its real-world applicability. Together, they demonstrate a clear tradeoff between **simplicity vs accuracy and burst handling**.

---

### When to use which?

| Scenario                    | Preferred Algorithm |
| --------------------------- | ------------------- |
| Simple systems, low traffic | Fixed Window        |
| APIs with burst traffic     | Token Bucket        |
| High accuracy required      | Token Bucket        |

---

## 2. Concurrency Handling

### Approach

* Used `ConcurrentHashMap` to store per-key state
* Used `synchronized` blocks on per-key objects (Window / Bucket)

### Why this approach?

* Ensures thread safety at **per-key level**
* Avoids global locking, which would reduce throughput
* Keeps implementation simple and readable

### Alternatives considered

1. **Global Lock**

    * Rejected because it blocks all threads and reduces scalability

2. **ReentrantLock / ReadWriteLock**

    * More flexible but adds complexity without significant benefit here

3. **Lock-free (CAS-based) approach**

    * More performant but complex and error-prone for a take-home assignment

---

## 3. Memory and Scaling Characteristics

### Current Design

* Stores state in memory using `ConcurrentHashMap<String, Object>`
* Each unique key creates one object (Window or Bucket)

### With 1M keys:

* Memory usage grows linearly
* Could lead to high heap usage depending on object size

### With 100M keys:

* Not feasible in a single instance
* Would lead to memory exhaustion

### Improvements

* Introduce eviction (e.g., TTL-based cleanup)
* Use a caching library like Caffeine
* Move to distributed storage (e.g., Redis)

---

## 4. Production Considerations

### What is missing?

1. **Distributed Rate Limiting**

    * Current implementation is single-instance only
    * In production, use Redis or a shared datastore

2. **Eviction Strategy**

    * No cleanup for inactive keys
    * Could cause memory leak over time

3. **Metrics / Observability**

    * No tracking of allowed/rejected requests
    * Should integrate with Prometheus or logs

4. **Dynamic Configuration**

    * Limits are hardcoded
    * Should be configurable via database or config server

5. **Retry Headers**

    * Currently static
    * Should dynamically calculate retry time

---

## 5. Tradeoffs

| Aspect         | Fixed Window | Token Bucket |
| -------------- | ------------ | ------------ |
| Complexity     | Low          | Medium       |
| Memory         | Low          | Medium       |
| Accuracy       | Low          | Medium       |
| Burst Handling | Poor         | Good         |

---

## 6. What I Would Do With Another 4 Hours

If I had more time, I would:

1. Implement **Sliding Window Counter**

    * More accurate than Fixed Window
    * Avoids boundary burst issue

2. Add **Redis-based distributed rate limiter**

    * Use atomic operations (INCR + EXPIRE or Lua scripts)

3. Add **metrics**

    * Track allowed/rejected counts
    * Expose via `/metrics` endpoint

4. Add **dynamic configuration**

    * Per-user limits from database

5. Implement **key eviction**

    * Use TTL or LRU cache

---

## 7. Summary

This implementation focuses on:

* Clear design and correctness
* Thread-safe per-key rate limiting
* Demonstrating tradeoffs between different algorithms

While not production-ready, it provides a strong foundation that can be extended to a distributed and observable system.
