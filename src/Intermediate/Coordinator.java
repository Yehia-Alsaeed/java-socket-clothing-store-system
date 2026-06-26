package Intermediate;

import java.net.*;
import java.io.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;

public class Coordinator implements Runnable {
    private Socket cSocket;
    private static Queue<String[]> queueResource1 = new LinkedList<>();
    private static Queue<String[]> queueResource2 = new LinkedList<>();
    private static boolean resource1Available = true;
    private static boolean resource2Available = true;
    private static final ReentrantLock lockResource1 = new ReentrantLock();
    private static final ReentrantLock lockResource2 = new ReentrantLock();

    private CoordinatorGUI gui;

    public Coordinator(Socket cSocket, CoordinatorGUI gui) {
        this.cSocket = cSocket;
        this.gui = gui;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(cSocket.getInputStream());
            String branchName = (String) in.readObject();
            int resourceType = in.readInt();
            String itemName = (String) in.readObject();
            String itemCode = (String) in.readObject();

            String[] requestData = {branchName, itemName, itemCode};

            log(branchName + " is modifying Resource" + resourceType +
                    " (Item: " + itemName + " | Code: " + itemCode + ")");

            if (resourceType == 1) {
                lockResource1.lock();
                try {
                    queueResource1.add(requestData);
                    processRequestsForResource1();
                } finally {
                    lockResource1.unlock();
                }
            } else if (resourceType == 2) {
                lockResource2.lock();
                try {
                    queueResource2.add(requestData);
                    processRequestsForResource2();
                } finally {
                    lockResource2.unlock();
                }
            }

            in.close();
            cSocket.close();
        } catch (Exception e) {
            log("Error: " + e.getMessage());
        }
    }

    private void processRequestsForResource1() {
        lockResource1.lock();
        try {
            if (resource1Available && !queueResource1.isEmpty()) {
                String[] nextRequest = queueResource1.poll();
                grantAccess(nextRequest, 1);
                Thread.sleep(500);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lockResource1.unlock();
        }
    }

    private void processRequestsForResource2() {
        lockResource2.lock();
        try {
            if (resource2Available && !queueResource2.isEmpty()) {
                String[] nextRequest = queueResource2.poll();
                grantAccess(nextRequest, 2);
                Thread.sleep(500);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lockResource2.unlock();
        }
    }

    private void grantAccess(String[] requestData, int resourceType) {
        String branchName = requestData[0];
        String itemName = requestData[1];
        String itemCode = requestData[2];

        if (resourceType == 1) {
            resource1Available = false;
            log("Branch " + branchName + " is modifying Resource1 (Item: " + itemName + " | Code: " + itemCode + ")");
            log(itemName + " with code " + itemCode + " not found in Resource1.");
        } else if (resourceType == 2) {
            resource2Available = false;
            log("Branch " + branchName + " is modifying Resource2 (Item: " + itemName + " | Code: " + itemCode + ")");
            log(itemName + " with code " + itemCode + " not found in Resource2.");
        }
    }

    public static void releaseResource(String branchName, int resourceType) {
        if (resourceType == 1) {
            lockResource1.lock();
            try {
                resource1Available = true;
                System.out.println(branchName + " has released Resource1.");
                new Coordinator(null, null).processRequestsForResource1();
            } finally {
                lockResource1.unlock();
            }
        } else if (resourceType == 2) {
            lockResource2.lock();
            try {
                resource2Available = true;
                System.out.println(branchName + " has released Resource2.");
                new Coordinator(null, null).processRequestsForResource2();
            } finally {
                lockResource2.unlock();
            }
        }
    }

    private void log(String message) {
        System.out.println(message);
        if (gui != null) {
            gui.appendTextArea(message);
        }
    }

    public static void main(String[] args) throws IOException {

        CoordinatorGUI gui = new CoordinatorGUI();

        ServerSocket sSocket = new ServerSocket(6000);
        System.out.println("Coordinator Listening on port 6000...");

        while (true) {
            Socket S = sSocket.accept();
            Thread clientThread = new Thread(new Coordinator(S, gui));
            clientThread.start();
        }
    }
}
