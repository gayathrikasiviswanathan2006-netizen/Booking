

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TourismMain extends JFrame implements ActionListener {

    JTextField customerName, destination;
    JButton bookBtn, cancelBtn, viewBtn;
    Connection con;

    TourismMain() {

        setTitle("Tourism Package Booking System");
        setSize(450, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        customerName = new JTextField(12);
        destination = new JTextField(12);

        bookBtn = new JButton("Book Package");
        cancelBtn = new JButton("Cancel Booking");
        viewBtn = new JButton("View Bookings");

        setLayout(new GridLayout(3, 2, 10, 15));

        add(new JLabel("Customer Name:"));
        add(customerName);

        add(new JLabel("Destination:"));
        add(destination);

        add(bookBtn);
        add(cancelBtn);
        add(viewBtn);

        bookBtn.addActionListener(this);
        cancelBtn.addActionListener(this);
        viewBtn.addActionListener(this);

        connectDB();
        setVisible(true);
    }

    void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/tourismdb",
                    "root",
                    "Harini@2006"
            );
            JOptionPane.showMessageDialog(this, "Database Connected Successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Error : " + e.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == bookBtn) {
            try {
                String name = customerName.getText();
                String dest = destination.getText();

                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bookings(customer_name, destination, booking_date, status) VALUES (?, ?, NOW(), 'BOOKED')"
                );

                ps.setString(1, name);
                ps.setString(2, dest);

                int rows = ps.executeUpdate();
                if (rows > 0)
                    JOptionPane.showMessageDialog(this, "Package Booked Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }

        if (e.getSource() == cancelBtn) {
            try {
                String name = customerName.getText();
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE bookings SET status='CANCELLED' WHERE customer_name=? AND status='BOOKED'"
                );
                ps.setString(1, name);

                int rows = ps.executeUpdate();
                if (rows > 0)
                    JOptionPane.showMessageDialog(this, "Booking Cancelled!");
                else
                    JOptionPane.showMessageDialog(this, "No Active Booking Found!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error : " + ex.getMessage());
            }
        }

        if (e.getSource() == viewBtn) {
            try {
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM bookings");

                StringBuilder data = new StringBuilder("ID\tName\tDestination\tStatus\n");
                data.append("---------------------------------------------------\n");

                while (rs.next()) {
                    data.append(rs.getInt("booking_id")).append("\t")
                        .append(rs.getString("customer_name")).append("\t")
                        .append(rs.getString("destination")).append("\t")
                        .append(rs.getString("status")).append("\n");
                }

                JTextArea area = new JTextArea(data.toString(), 15, 40);
                JOptionPane.showMessageDialog(this, new JScrollPane(area));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error : " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new TourismMain();
    }
}