# Java Socket Clothing Store System

A distributed clothing-store inventory simulation built with Java sockets and Swing. The project models multiple store branches sending order requests to separate inventory resource servers for different product categories.

The application demonstrates distributed-systems concepts including client/server communication, multi-process execution, threaded socket servers, shared inventory resources, request handling, and a coordinator component for centralized queue/lock-based resource access.

## Features

- Three Swing branch clients: `Branch1`, `Branch2`, and `Branch3`.
- Two inventory resource servers:
  - `Resource1`: T-shirt stock on port `1000`.
  - `Resource2`: Pants stock on port `2000`.
- Socket-based client/server communication using `ObjectOutputStream` and `ObjectInputStream`.
- Per-request server threads for handling multiple branch requests.
- In-memory stock records with item code, item name, size, price, and quantity.
- Quantity updates when a valid order request is received.
- Coordinator component with FIFO queues, `ReentrantLock` protection, resource availability flags, and a Swing log monitor.
- NetBeans-compatible Java project structure.

## Architecture

```text
Branch GUI clients
        |
        | socket request: branch, item name, item code
        v
Resource servers
        |
        | validate item and decrement stock
        v
Inventory state
```

The final branch client implementation sends orders directly to the relevant resource server: resource type `1` routes to the T-shirt server and resource type `2` routes to the pants server. The codebase also includes a coordinator component that demonstrates a centralized mutual-exclusion approach using queues and locks.

## Project Structure

```text
src/
  ClientSide/       Branch GUI clients for store branches
  ServerSide/       Resource servers for T-shirts and pants
  Intermediate/     Coordinator and coordinator log GUI
  clothingstore/    Console launcher with entry-point guidance
scripts/            PowerShell helpers for local demos
nbproject/          NetBeans project metadata
build.xml           Ant/NetBeans build entry point
manifest.mf         JAR manifest
```

## Key Classes

- `ClientSide.Branch1`, `Branch2`, `Branch3`: branch windows that collect resource type, item name, and item code, then send an order request through a socket.
- `ServerSide.Resource1`: T-shirt inventory server listening on port `1000`.
- `ServerSide.Resource2`: pants inventory server listening on port `2000`.
- `Intermediate.Coordinator`: optional coordinator component with per-resource FIFO queues and locks.
- `Intermediate.CoordinatorGUI`: Swing log monitor for coordinator activity.
- `clothingstore.ClothingStore`: console launcher that lists the runnable components.

## Requirements

- JDK `21`
- PowerShell for the helper scripts
- NetBeans is optional; the repository includes NetBeans project metadata.

## Build From Terminal

From the repository root:

```powershell
.\scripts\compile.ps1
```

Manual compile command:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$root = (Get-Location).Path + [IO.Path]::DirectorySeparatorChar
Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring($root.Length) } | Set-Content -Encoding ASCII sources.txt
javac -encoding UTF-8 -d out '@sources.txt'
```

## Run The Demo

Start both inventory resources in separate terminals:

```powershell
.\scripts\run-resource.ps1 -Resource 1
.\scripts\run-resource.ps1 -Resource 2
```

Start one or more branch clients in separate terminals:

```powershell
.\scripts\run-branch.ps1 -Branch 1
.\scripts\run-branch.ps1 -Branch 2
.\scripts\run-branch.ps1 -Branch 3
```

To order from Resource 1, enter item examples such as:

```text
Resource Type: 1
Item Name: tshirt1
Item Code: S001
```

To order from Resource 2, enter item examples such as:

```text
Resource Type: 2
Item Name: pants1
Item Code: P001
```

## Optional Coordinator Component

The repository also includes an optional coordinator process:

```powershell
.\scripts\run-coordinator.ps1
```

This component demonstrates a centralized mutual-exclusion design with FIFO queues and locks. The final branch clients in this portfolio version submit requests directly to the inventory resource servers, so the resource-server demo above is the main runnable flow.

## Distributed Systems Notes

- The application is split into independent processes that communicate through TCP sockets.
- Resource servers handle each accepted socket connection on a separate thread.
- Inventory data is stored in memory for demonstration purposes.
- The coordinator code demonstrates queue-based access control and per-resource locks.
- The current version is intended as a local distributed-systems simulation. It does not include persistent storage, authentication, service discovery, or production-grade fault recovery.
