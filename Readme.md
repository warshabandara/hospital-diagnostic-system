# 🏥 Hospital Diagnostics Coordination System

A concurrent system simulation demonstrating multiple Java synchronization mechanisms through a realistic hospital diagnostics workflow.

---

## 📌 Overview

This project models a **hospital diagnostics coordination system** where:

- 🏥 **Clinics (Producers)** generate diagnostic test orders  
- ⚙️ **Analyzers (Consumers)** process orders  
- 👀 **Auditors (Readers)** monitor system state  
- 🧑‍⚕️ **Supervisors (Writers)** update configurations  

The system ensures **correctness, fairness, and performance** under concurrent execution using multiple synchronization approaches.

---

## 🎯 Objectives

- Implement **monitor-based concurrency (synchronized, wait/notify)**
- Build **alternative implementations** using modern Java concurrency utilities
- Prove **correctness via invariants**
- Analyze **fairness and starvation**
- Compare **performance across implementations**

---

## 🏗️ Architecture

Clinics (Producers) → BoundedQueue → Analyzers (Consumers)
↓
SystemState (RW)
↙ ↘
Auditors (Readers) Supervisors (Writers)


---

## ⚙️ Implementations

### 🔹 Part A – Monitor-Based (Core)

- `synchronized`, `wait()`, `notifyAll()`
- Implements:
  - **Producer-Consumer** (BoundedQueue)
  - **Reader-Writer** (SystemState)

### 🔹 Part B – Alternatives

1. **BlockingQueue**
   - Simplest, built-in thread safety
   - Least code

2. **ReentrantLock + Condition**
   - Fine-grained control
   - Multiple wait conditions

3. **ReentrantReadWriteLock**
   - Built-in reader/writer coordination
   - Optional fairness mode

---

## 🔒 Key Features

- ✅ Thread-safe bounded queue (capacity = 50)
- ✅ Writer-preferring reader-writer policy
- ✅ Deadlock-free design
- ✅ FIFO order processing
- ✅ Order expiry support
- ✅ Performance benchmarking
- ✅ Starvation demonstration (intentional)

---

## 📊 Performance Summary

| Metric                | Result |
|----------------------|--------|
| Throughput variance  | < 5% across implementations |
| Code reduction       | ~79% (BlockingQueue) |
| Queue capacity       | 50 orders |
| Max throughput       | ~15.5 orders/sec |
| Memory usage         | ~3 KB heap |

---

## ⚖️ Fairness Behavior

### Normal Load
- Readers dominate (≈ 81:1 ratio)
- No starvation

### Heavy Write Load
- Reader starvation observed (-91% reads)
- Confirms **writer-preferring design**

---

## 📈 Comparison

| Criteria        | Monitor | BlockingQueue | ReentrantLock |
|----------------|--------|---------------|---------------|
| Performance     | ✅     | ✅             | ✅             |
| Code Simplicity | ❌     | ⭐ Best        | ❌             |
| Maintainability | Medium | ⭐ High        | Low           |
| Safety          | Medium | ⭐ High        | Low           |
| Memory Usage    | ⭐ Best | Higher        | Medium        |

👉 **Recommended for production:**
> `BlockingQueue + ReentrantReadWriteLock`

---

## 🚀 How to Run

### Compile
```bash
javac src/parta/*.java src/partb/*.java