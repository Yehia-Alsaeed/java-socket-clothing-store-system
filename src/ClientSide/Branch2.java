package ClientSide;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Branch2 extends JFrame {
    private JTextField resourceField;
    private JTextField itemNameField;
    private JTextField itemCodeField;

    public Branch2() {
        setTitle("Branch 2");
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
        try {
            int resourceType = Integer.parseInt(resourceField.getText());
            String itemName = itemNameField.getText();
            String itemCode = itemCodeField.getText();

            int port = (resourceType == 1) ? 1000 : 2000;
            Socket socket = new Socket("localhost", port);

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.writeObject("Branch2");
            out.writeObject(itemName);
            out.writeObject(itemCode);

            out.close();
            socket.close();

            JOptionPane.showMessageDialog(this, "Order sent successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Branch2());
    }
}
