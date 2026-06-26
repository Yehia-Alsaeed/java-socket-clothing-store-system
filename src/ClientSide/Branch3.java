package ClientSide;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Branch3 extends JFrame {
    private JTextField resourceField;
    private JTextField itemNameField;
    private JTextField itemCodeField;

    public Branch3() {
        setTitle("Branch 3");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 10, 10));

        JLabel titleLabel = new JLabel("Search", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        add(titleLabel);
        add(new JLabel(""));

        add(new JLabel("Resource Type:"));
        resourceField = new JTextField();
        add(resourceField);

        add(new JLabel("Item Name:"));
        itemNameField = new JTextField();
        add(itemNameField);

        add(new JLabel("Item Code:"));
        itemCodeField = new JTextField();
        add(itemCodeField);

        JButton orderButton = new JButton("Order");
        add(orderButton);
        add(new JLabel(""));

        orderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendRequest();
            }
        });

        setVisible(true);
    }

    private void sendRequest() {
        try (Socket socket = new Socket("localhost", 6000)) {
            int resourceType = Integer.parseInt(resourceField.getText());
            String itemName = itemNameField.getText();
            String itemCode = itemCodeField.getText();

            if (resourceType != 1 && resourceType != 2) {
                JOptionPane.showMessageDialog(this, "Resource type must be 1 or 2.");
                return;
            }

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            out.writeObject("Branch3");
            out.writeInt(resourceType);
            out.writeObject(itemName);
            out.writeObject(itemCode);
            out.flush();

            String response = (String) in.readObject();

            JOptionPane.showMessageDialog(this, response);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Branch3());
    }
}
