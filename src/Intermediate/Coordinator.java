package Intermediate;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;

public class Coordinator implements Runnable {
    private static final int COORDINATOR_PORT = 6000;
    private static final ResourceState RESOURCE_1 = new ResourceState(1, 1000);
    private static final ResourceState RESOURCE_2 = new ResourceState(2, 2000);

    private final Socket clientSocket;
    private final CoordinatorGUI gui;

    private static final class ResourceRequest {
        private final String branchName;
        private final int resourceType;
        private final String itemName;
        private final String itemCode;

        private ResourceRequest(String branchName, int resourceType, String itemName, String itemCode) {
            this.branchName = branchName;
            this.resourceType = resourceType;
            this.itemName = itemName;
            this.itemCode = itemCode;
        }
    }

    private static final class ResourceState {
        private final int resourceType;
        private final int port;
        private final Queue<ResourceRequest> queue = new ArrayDeque<>();
        private boolean busy;

        private ResourceState(int resourceType, int port) {
            this.resourceType = resourceType;
            this.port = port;
        }
    }

    public Coordinator(Socket clientSocket, CoordinatorGUI gui) {
        this.clientSocket = clientSocket;
        this.gui = gui;
    }

    @Override
    public void run() {
        try (Socket socket = clientSocket) {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            String branchName = (String) in.readObject();
            int resourceType = in.readInt();
            String itemName = (String) in.readObject();
            String itemCode = (String) in.readObject();

            ResourceRequest request = new ResourceRequest(branchName, resourceType, itemName, itemCode);
            ResourceState resourceState = getResourceState(resourceType);
            String response;

            if (resourceState == null) {
                response = "Invalid resource type. Use 1 for T-shirts or 2 for pants.";
                log(branchName + " submitted an invalid resource type: " + resourceType);
            } else {
                response = processRequest(resourceState, request);
            }

            out.writeObject(response);
            out.flush();
        } catch (Exception e) {
            log("Coordinator error: " + e.getMessage());
        }
    }

    private static ResourceState getResourceState(int resourceType) {
        if (resourceType == 1) {
            return RESOURCE_1;
        }
        if (resourceType == 2) {
            return RESOURCE_2;
        }
        return null;
    }

    private String processRequest(ResourceState resourceState, ResourceRequest request) throws InterruptedException {
        synchronized (resourceState) {
            resourceState.queue.add(request);
            log(request.branchName + " queued for Resource" + request.resourceType
                    + " (Item: " + request.itemName + " | Code: " + request.itemCode
                    + " | Queue position: " + resourceState.queue.size() + ")");

            while (resourceState.busy || resourceState.queue.peek() != request) {
                resourceState.wait();
            }

            resourceState.busy = true;
            log("Access granted to " + request.branchName + " for Resource" + request.resourceType);
        }

        try {
            return forwardToResource(resourceState, request);
        } catch (Exception e) {
            String message = "Failed to process " + request.branchName + " request for Resource"
                    + request.resourceType + ": " + e.getMessage();
            log(message);
            return message;
        } finally {
            synchronized (resourceState) {
                resourceState.queue.poll();
                resourceState.busy = false;
                log(request.branchName + " released Resource" + request.resourceType);
                resourceState.notifyAll();
            }
        }
    }

    private String forwardToResource(ResourceState resourceState, ResourceRequest request)
            throws IOException, ClassNotFoundException {
        try (Socket resourceSocket = new Socket("localhost", resourceState.port)) {
            ObjectOutputStream out = new ObjectOutputStream(resourceSocket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(resourceSocket.getInputStream());

            out.writeObject(request.branchName);
            out.writeObject(request.itemName);
            out.writeObject(request.itemCode);
            out.flush();

            String response = (String) in.readObject();
            log("Resource" + resourceState.resourceType + " response for " + request.branchName + ": " + response);
            return response;
        }
    }

    private void log(String message) {
        System.out.println(message);
        if (gui != null) {
            gui.appendTextArea(message);
        }
    }

    public static void main(String[] args) throws IOException {
        boolean headless = false;
        for (String arg : args) {
            if ("--headless".equalsIgnoreCase(arg)) {
                headless = true;
                break;
            }
        }

        CoordinatorGUI gui = headless ? null : new CoordinatorGUI();

        try (ServerSocket serverSocket = new ServerSocket(COORDINATOR_PORT)) {
            System.out.println("Coordinator listening on port " + COORDINATOR_PORT + "...");

            while (true) {
                Socket socket = serverSocket.accept();
                Thread clientThread = new Thread(new Coordinator(socket, gui));
                clientThread.start();
            }
        }
    }
}
