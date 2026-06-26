# Java Socket Clothing Store System

A distributed clothing-store inventory simulation built with Java sockets and Swing. The project models multiple store branches sending order requests through a coordinator, which serializes access to separate inventory resource servers for different product categories.

The application demonstrates distributed-systems concepts including client/server communication, multi-process execution, threaded socket servers, shared inventory resources, request handling, and a coordinator component for centralized queue-based resource access.

## Features

- Three Swing branch clients: `Branch1`, `Branch2`, and `Branch3`.
- Two inventory resource servers:
  - `Resource1`: T-shirt stock on port `1000`.
  - `Resource2`: Pants stock on port `2000`.
- Socket-based client/server communication using `ObjectOutputStream` and `ObjectInputStream`.
- Coordinator-routed ordering flow from branch clients to inventory resources.
- Per-request server threads for handling multiple branch requests.
- In-memory stock records with item code, item name, size, price, and quantity.
- Quantity updates when a valid order request is received.
- Coordinator component with FIFO queues, per-resource availability flags, synchronized queue access, and a Swing log monitor.
- NetBeans-compatible Java project structure.

## Architecture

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

Branch clients submit all order requests to the coordinator on port `6000`. The coordinator places each request into the relevant resource queue, grants access when that resource is free, forwards the request to `Resource1` or `Resource2`, then returns the resource response back to the branch client.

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

- `ClientSide.Branch1`, `Branch2`, `Branch3`: branch windows that collect resource type, item name, and item code, then send an order request to the coordinator.
- `ServerSide.Resource1`: T-shirt inventory server listening on port `1000`.
- `ServerSide.Resource2`: pants inventory server listening on port `2000`.
- `Intermediate.Coordinator`: central routing and mutual-exclusion component with per-resource FIFO queues.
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

Start the coordinator in another terminal:

```powershell
.\scripts\run-coordinator.ps1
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

## Distributed Systems Notes

- The application is split into independent processes that communicate through TCP sockets.
- Resource servers handle each accepted socket connection on a separate thread.
- Inventory data is stored in memory for demonstration purposes.
- The coordinator enforces queue-based access control so only one request is forwarded to a resource at a time.
- The current version is intended as a local distributed-systems simulation. It does not include persistent storage, authentication, service discovery, or production-grade fault recovery.
