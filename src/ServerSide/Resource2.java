package ServerSide;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Resource2 implements Runnable {
    private Socket cSocket;
    private static final ArrayList<String[]> pants = new ArrayList<>();

    static {
        pants.add(new String[]{"P001", "pants1", "M", "1500", "80"});
        pants.add(new String[]{"P002", "pants2", "L", "2000", "50"});
        pants.add(new String[]{"P003", "pants3", "S", "1800", "40"});
        pants.add(new String[]{"P004", "pants4", "M", "2500", "25"});
        pants.add(new String[]{"P005", "pants5", "L", "3200", "35"});
        pants.add(new String[]{"P006", "pants6", "S", "2700", "10"});
    }

    public Resource2(Socket cSocket) {
        this.cSocket = cSocket;
    }

    @Override
    public void run() {
        try (Socket socket = cSocket) {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            String branchName = (String) in.readObject();
            String itemName = (String) in.readObject();
            String itemCode = (String) in.readObject();

            System.out.println(branchName + " is modifying Resource2 (Item: " + itemName + " | Code: " + itemCode + ")");

            boolean found = false;
            String response = "";
            for (String[] item : pants) {
                if (item[1].equalsIgnoreCase(itemName) && item[0].equals(itemCode)) {
                    int quantity = Integer.parseInt(item[4]);
                    if (quantity > 0) {
                        quantity--;
                        item[4] = String.valueOf(quantity);
                        response = "Updated " + item[1] + " quantity to " + quantity;
                        System.out.println(response);
                        found = true;
                    } else {
                        response = item[1] + " is out of stock!";
                        System.out.println(response);
                        found = true;
                    }
                    break;
                }
            }

            if (!found) {
                response = itemName + " with code " + itemCode + " not found in Resource2.";
                System.out.println(response);
            }

            Thread.sleep(2000);
            out.writeObject(response);
            out.flush();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void main(String[] args) throws IOException {
        ServerSocket sSocket = new ServerSocket(2000);
        System.out.println("Resource2 Server Listening.. ");
        while (true) {
            Socket S = sSocket.accept();
            Thread clientThread = new Thread(new Resource2(S));
            clientThread.start();
        }
    }
}
