# Java Socket Clothing Store System

A distributed clothing-store inventory system built natively with Java. The project models multiple store branches sending order requests through a central coordinator, which serializes access to separate inventory resource servers for different product categories.

The application demonstrates robust distributed-systems engineering, including client/server communication, multi-process execution, threaded socket servers, mutual exclusion on shared resources, and a coordinator component for centralized queue-based access control.

## Tech Stack & Core Skills

- **Language:** Java (JDK 21)
- **Networking:** TCP Sockets, `ObjectInputStream` / `ObjectOutputStream`
- **Concurrency:** Multi-threading, Synchronization, Mutual Exclusion
- **Architecture:** Distributed Systems, Client-Server Model, Queue-Based Routing
- **UI:** Java Swing (GUI)
- **Build/Tools:** PowerShell, NetBeans/Ant

## System Architecture & Distributed Design

The application is split into independent processes that communicate securely through TCP sockets.

```text
Branch GUI clients
        |
        | socket request: branch, resource type, item name, item code
        v
Coordinator
        |
        | FIFO queue and per-resource mutual exclusion
        v
Resource servers
        |
        | validate item and decrement stock
        v
Inventory state
```

**Distributed System Highlights:**
- **Concurrency:** Resource servers handle each accepted socket connection on a separate, dedicated thread.
- **Mutual Exclusion:** The coordinator enforces queue-based access control, ensuring that only one order request is forwarded to a specific resource server at a time, preventing race conditions on inventory data.
- **Routing:** Branch clients submit all order requests to the coordinator (port `6000`). The coordinator places each request into the relevant resource queue, grants access when that resource is free, forwards the request to the target server (`1000` or `2000`), and routes the response back to the client.

## Features & Key Components

- **Branch Clients (`ClientSide`):** Three Swing GUI branch windows (`Branch1`, `Branch2`, `Branch3`) that collect order details and transmit socket requests to the coordinator.
- **Resource Servers (`ServerSide`):** Independent inventory servers handling in-memory stock records (item code, name, size, price, quantity).
  - `Resource1`: T-shirt stock on port `1000`.
  - `Resource2`: Pants stock on port `2000`.
- **Coordinator (`Intermediate.Coordinator`):** Central routing and mutual-exclusion component with per-resource FIFO queues and synchronized access.
- **Log Monitor (`Intermediate.CoordinatorGUI`):** A Swing-based live monitor for viewing coordinator activity and queue states.

## Project Structure

```text
src/
  ClientSide/       Branch GUI clients for store branches
  ServerSide/       Resource servers for T-shirts and pants
  Intermediate/     Coordinator and coordinator log GUI
  clothingstore/    Console launcher with entry-point guidance
scripts/            PowerShell helpers for local execution
nbproject/          NetBeans project metadata
build.xml           Ant/NetBeans build entry point
```

## Requirements & Build

If you wish to compile and test this distributed system locally:
- **Requirements:** JDK 21, Windows (for PowerShell helper scripts).
- **Build:** From the repository root, run `.\scripts\compile.ps1` (or compile manually with `javac`).
- **Run:** Start the inventory resources (`.\scripts\run-resource.ps1 -Resource 1`), start the coordinator (`.\scripts\run-coordinator.ps1`), and launch the branch clients (`.\scripts\run-branch.ps1 -Branch 1`). Detailed usage is documented within the scripts.
