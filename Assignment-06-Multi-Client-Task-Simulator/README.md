# Assignment 06: Java Multi-Client Task Simulator

## 1. Introduction
This project simulates multiple client tasks using Java Multithreading. It processes 20 clients using a fixed thread pool.

## 2. Main Features
- Implements the Runnable interface using ClientTask.
- Simulates 20 clients.
- Uses a fixed ExecutorService thread pool with 4 worker threads.
- Maintains a thread-safe completed client counter.
- Maintains a thread-safe collection of active client IDs.
- Displays worker thread names and task statuses.
- Performs orderly executor shutdown.

## 3. Race Conditions
A race condition occurs when multiple threads access shared data at the same time and the result depends on their execution order.

## 4. Synchronization and Thread Safety
The program uses AtomicInteger to safely count completed clients. It uses ConcurrentHashMap.newKeySet() to maintain the active client IDs safely across multiple threads.

## 5. Thread Pool
Executors.newFixedThreadPool(4) creates a pool of four worker threads. The 20 client tasks are submitted to the pool and executed by these threads.

## 6. Orderly Shutdown
The shutdown() method stops accepting new tasks while allowing submitted tasks to finish. awaitTermination() waits for task completion.

## 7. Conclusion
This project demonstrates Java Runnable, multithreading, thread pools, thread-safe collections, atomic counters, and orderly shutdown.
