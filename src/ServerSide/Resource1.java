package ServerSide;

import Intermediate.Coordinator;
import java.net.*;
import java.io.*;
import java.util.ArrayList;

public class Resource1 implements Runnable {
    private Socket cSocket;
    private static final ArrayList<String[]> tshirts = new ArrayList<>();

    static {
        tshirts.add(new String[]{"S001", "tshirt1", "M", "500", "80"});
        tshirts.add(new String[]{"S002", "tshirt2", "L", "650", "50"});
        tshirts.add(new String[]{"S003", "tshirt3", "S", "800", "40"});
        tshirts.add(new String[]{"S004", "tshirt4", "M", "1200", "25"});
        tshirts.add(new String[]{"S005", "tshirt5", "L", "3000", "35"});
        tshirts.add(new String[]{"S006", "tshirt6", "S", "2300", "10"});
    }

    public Resource1(Socket cSocket) {
        this.cSocket = cSocket;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(cSocket.getInputStream());
            String branchName = (String) in.readObject();
            String itemName = (String) in.readObject();
            String itemCode = (String) in.readObject();

            System.out.println(branchName + " is modifying Resource1 (Item: " + itemName + " | Code: " + itemCode + ")");


            boolean found = false;
            for (String[] item : tshirts) {
                if (item[1].equalsIgnoreCase(itemName) && item[0].equals(itemCode)) {
                    int quantity = Integer.parseInt(item[4]);
                    if (quantity > 0) {
                        quantity--;
                        item[4] = String.valueOf(quantity);
                        System.out.println("Updated " + item[1] + " quantity to " + quantity);
                        found = true;
                    } else {
                        System.out.println(item[1] + " is out of stock!");
                        found = true;
                    }
                    break;
                }
            }

            if (!found) {
                System.out.println(itemName + " with code " + itemCode + " not found in Resource1.");
            }

            Thread.sleep(2000);
            Coordinator.releaseResource(branchName, 1);

            in.close();
            cSocket.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void main(String[] args) throws IOException {
        ServerSocket sSocket = new ServerSocket(1000);
        System.out.println("Resource1 Server Listening.. ");
        while (true) {
            Socket S = sSocket.accept();
            Thread clientThread = new Thread(new Resource1(S));
            clientThread.start();
        }
    }
}
