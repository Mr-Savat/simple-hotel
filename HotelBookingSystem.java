import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HotelBookingSystem {
    private Hotel hotel;
    private UserManager userManager;
    private User currentUser; 
    private JFrame frame;
    private DefaultTableModel model = new DefaultTableModel(new String[]{"Room ID", "Room Type", "Rate"}, 0);
    private JTextField searchField = new JTextField();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelBookingSystem().showAuthScreen());
    }

    public HotelBookingSystem() {
        this.hotel = Hotel.loadFromFileSafe("rooms.ser");
        this.userManager = UserManager.load();
        
        // Populate 30 rooms if the file is empty
        if (hotel.getRooms().isEmpty()) {
            for (int i = 1; i <= 20; i++) hotel.addRoom(new StandardRoom(100 + i, 50.0));
            for (int i = 1; i <= 10; i++) hotel.addRoom(new DeluxeRoom(200 + i, 120.0));
            saveData();
        }
    }

    public void showAuthScreen() {
        JFrame authFrame = new JFrame("Horizon User Portal - Login");
        authFrame.setSize(350, 400);
        authFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        authFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        
        JTextField userIn = new JTextField();
        JPasswordField passIn = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton regBtn = new JButton("Register");

        panel.add(new JLabel("Username:"));
        panel.add(userIn);
        panel.add(new JLabel("Password:"));
        panel.add(passIn);
        panel.add(new JLabel("")); 
        panel.add(loginBtn);
        panel.add(regBtn);

        loginBtn.addActionListener(e -> {
            User u = userManager.login(userIn.getText(), new String(passIn.getPassword()));
            if (u != null) { 
                this.currentUser = u;
                authFrame.dispose(); 
                initDashboard(); 
            } else { 
                JOptionPane.showMessageDialog(authFrame, "Invalid Credentials"); 
            }
        });

        regBtn.addActionListener(e -> {
            String u = userIn.getText();
            String p = new String(passIn.getPassword());
            if(!u.isEmpty() && !p.isEmpty()){
                userManager.register(new User(u, p));
                JOptionPane.showMessageDialog(authFrame, "Registered! You can now login.");
            }
        });

        authFrame.add(panel);
        authFrame.setVisible(true);
    }

    private void initDashboard() {
        frame = new JFrame("User Portal: " + currentUser.getUsername());
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel sidebar = new JPanel(new GridLayout(8, 1, 10, 15));
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));
        sidebar.setBackground(new Color(45, 52, 71));

        JButton btnCheck = createBtn("Check Availability");
        JButton btnBook = createBtn("Book Room");
        JButton btnCancel = createBtn("Cancel My Booking");
        JButton btnMyRooms = createBtn("View My Bookings");
        JButton btnAllRooms = createBtn("View All Rooms");
        JButton btnLogout = createBtn("Logout");

        sidebar.add(btnCheck); sidebar.add(btnBook); sidebar.add(btnCancel);
        sidebar.add(new JSeparator());
        sidebar.add(btnMyRooms); sidebar.add(btnAllRooms); sidebar.add(btnLogout);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchField.addActionListener(e -> refreshTable(false));

        JTable table = new JTable(model);
        content.add(searchPanel, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- USER PORTAL LOGIC ---

        btnCheck.addActionListener(e -> {
            Room r = getSelected(table);
            if (r != null) {
                if (r.isBooked()) {
                    String owner = r.getBookedBy().equals(currentUser.getUsername()) ? "YOU" : "Unavailable";
                    JOptionPane.showMessageDialog(frame, "Room " + r.getId() + " is " + owner);
                } else {
                    JOptionPane.showMessageDialog(frame, "Room " + r.getId() + " is Available");
                }
            }
        });

        btnBook.addActionListener(e -> {
            Room r = getSelected(table);
            if (r != null) {
                if (r.isBooked()) {
                    JOptionPane.showMessageDialog(frame, "Room is already taken.");
                } else {
                    r.setBooked(true);
                    r.setBookedBy(currentUser.getUsername());
                    saveData();
                    refreshTable(false);
                    JOptionPane.showMessageDialog(frame, "Room " + r.getId() + " Booked Successfully!");
                }
            }
        });

        btnCancel.addActionListener(e -> {
            Room r = getSelected(table);
            if (r != null) {
                if (r.isBooked() && r.getBookedBy().equals(currentUser.getUsername())) {
                    r.setBooked(false);
                    r.setBookedBy("");
                    saveData();
                    refreshTable(false);
                    JOptionPane.showMessageDialog(frame, "Booking Cancelled.");
                } else {
                    JOptionPane.showMessageDialog(frame, "You can only cancel your own bookings!");
                }
            }
        });

        btnMyRooms.addActionListener(e -> refreshTable(true)); 
        btnAllRooms.addActionListener(e -> refreshTable(false));
        btnLogout.addActionListener(e -> { frame.dispose(); showAuthScreen(); });

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(content, BorderLayout.CENTER);
        refreshTable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refreshTable(boolean onlyMine) {
        model.setRowCount(0);
        String f = searchField.getText().toLowerCase();
        for (Room r : hotel.getRooms()) {
            boolean matchesSearch = f.isEmpty() || String.valueOf(r.getId()).contains(f) || r.getType().toLowerCase().contains(f);
            boolean matchesUser = !onlyMine || (r.isBooked() && r.getBookedBy().equals(currentUser.getUsername()));

            if (matchesSearch && matchesUser) {
                model.addRow(new Object[]{r.getId(), r.getType(), String.format("$%.2f", r.getPrice())});
            }
        }
    }

    private Room getSelected(JTable t) {
        int row = t.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Select a room first.");
            return null;
        }
        return hotel.getRoomById((int) model.getValueAt(row, 0));
    }

    private JButton createBtn(String t) {
        JButton b = new JButton(t);
        b.setBackground(new Color(70, 80, 105));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void saveData() {
        try { hotel.saveToFile("rooms.ser"); } catch (Exception e) {}
    }
}