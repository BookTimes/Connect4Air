import java.awt.EventQueue;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import javax.swing.border.SoftBevelBorder;
import javax.swing.border.BevelBorder;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JPanel loginPanel;
    private JTabbedPane tabbedPane;

    private JTextField username;
    private JPasswordField passwordField;
    private DefaultTableModel bookingsModel;
    private JComboBox<String> dateCombo;
    private JComboBox<String> returnCombo;
    private JComboBox<String> from;
    private JComboBox<String> to;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public MainFrame() {
    	setBackground(new Color(0, 0, 0));
        setTitle("Connect4Air");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 740, 420);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(255, 255, 255));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // 1. Login Panel (Shown initially)
        loginPanel = new JPanel();
        loginPanel.setBackground(new Color(0, 0, 0));
        loginPanel.setBounds(0, -18, 757, 410);
        loginPanel.setLayout(null);
        contentPane.add(loginPanel);
        
        JPanel form_panel = new JPanel();
        form_panel.setBorder(new SoftBevelBorder(BevelBorder.RAISED, null, null, null, null));
        form_panel.setBackground(new Color(73, 34, 153));
        form_panel.setBounds(401, 42, 304, 312);
        loginPanel.add(form_panel);
        form_panel.setLayout(null);

        JLabel lblTitle = new JLabel("Log In");
        lblTitle.setFont(new Font("SF Pro Display", Font.BOLD, 30));
        lblTitle.setHorizontalAlignment(SwingConstants.LEFT);
        lblTitle.setBounds(71, 21, 150, 55);
        form_panel.add(lblTitle);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SF Pro Display", Font.BOLD, 13));
        lblUser.setBounds(71, 91, 81, 16);
        form_panel.add(lblUser);

        username = new JTextField();
        username.setBounds(71, 109, 172, 35);
        form_panel.add(username);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SF Pro Display", Font.BOLD, 13));
        lblPass.setBounds(71, 150, 81, 16);
        form_panel.add(lblPass);

        passwordField = new JPasswordField();
        passwordField.setBounds(71, 165, 172, 35);
        form_panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("SF Pro Display", Font.BOLD, 15));
        loginBtn.setForeground(new Color(254, 255, 255));
        loginBtn.setBackground(new Color(118, 89, 179));
        loginBtn.setBounds(71, 225, 172, 29);
        form_panel.add(loginBtn);
        loginBtn.setOpaque(true);
        loginBtn.setBorderPainted(false);
        
        loginPanel.add(form_panel);
        
        JButton btnRegisterNewUser = new JButton("Register New User");
        btnRegisterNewUser.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
                User user = new User(username.getText().trim(), new String(passwordField.getPassword()));
                if (user.register()) {
                    JOptionPane.showMessageDialog(loginPanel, "Registeration Success");
                    loginPanel.setVisible(false);
                    tabbedPane.setVisible(true);
                    loadUserBookings();
                } else {
                    JOptionPane.showMessageDialog(loginPanel, "Registeration Failed: Credentials already exist");
                }
        	}
        });
        btnRegisterNewUser.setOpaque(true);
        btnRegisterNewUser.setForeground(new Color(254, 255, 255));
        btnRegisterNewUser.setFont(new Font("SF Pro Display", Font.BOLD, 15));
        btnRegisterNewUser.setBorderPainted(false);
        btnRegisterNewUser.setBackground(new Color(118, 89, 179));
        btnRegisterNewUser.setBounds(71, 266, 172, 29);
        form_panel.add(btnRegisterNewUser);
        
        JLabel lblNewLabel = new JLabel("New label");
        lblNewLabel.setIcon(new ImageIcon(MainFrame.class.getResource("/images/tinyLogo.png")));
        lblNewLabel.setBounds(19, 42, 385, 312);
        loginPanel.add(lblNewLabel);
        
        for (Component com : form_panel.getComponents() ) {
        	if (com == loginBtn)continue;
        	com.setForeground(Color.WHITE);
        	com.setBackground(Color.BLACK);
        }

        // 2. Tabbed Pane (Hidden until login succeeds)
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("SF Pro Display", Font.PLAIN, 13));
        tabbedPane.setBounds(10, 26, 705, 360);
        tabbedPane.setVisible(false);
        contentPane.add(tabbedPane);

        // Tab 1: Search Flights
        tabbedPane.addTab("Search Flights", createSearchFlightsPanel());

        // Tab 2: View Bookings
        tabbedPane.addTab("View Bookings", createViewBookingsPanel());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(117, 89, 179));
        logoutBtn.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		loginPanel.setVisible(true);
        		tabbedPane.setVisible(false);
        		username.setText("");
        		passwordField.setText("");
        		tabbedPane.setSelectedIndex(0);
        	}
        });
        logoutBtn.setBounds(585, 6, 136, 29);
        contentPane.add(logoutBtn);

        // Refresh bookings table whenever user clicks the "View Bookings" tab
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                loadUserBookings();
            }
        });

        // Login Action
        loginBtn.addActionListener(e -> {
            User user = new User(username.getText().trim(), new String(passwordField.getPassword()));
            if (user.validateUser()) {
                JOptionPane.showMessageDialog(this, "Login Success");
                loginPanel.setVisible(false);
                tabbedPane.setVisible(true);
                loadUserBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Login Failed: Wrong Credentials");
            }
        });
    }

    private JPanel createSearchFlightsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel header = new JLabel("Search Flights");
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBounds(240, 10, 200, 25);
        panel.add(header);

        JLabel lblFrom = new JLabel("From");
        lblFrom.setBounds(210, 55, 50, 16);
        panel.add(lblFrom);
        
        String[] airports = {"Select", "DXB", "COK", "BLR", "BOM"};

        from = new JComboBox<>(airports);
        from.setBounds(265, 50, 110, 27);
        panel.add(from);

        JLabel lblTo = new JLabel("To");
        lblTo.setBounds(210, 90, 50, 16);
        panel.add(lblTo);

        to = new JComboBox<>(airports);
        to.setBounds(265, 85, 110, 27);
        panel.add(to);
        
        

        JLabel lblPassengers = new JLabel("Passengers");
        lblPassengers.setBounds(185, 125, 75, 16);
        panel.add(lblPassengers);

        JSpinner p_count = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        p_count.setBounds(265, 120, 55, 26);
        panel.add(p_count);

        JLabel lblDate = new JLabel("Date");
        lblDate.setBounds(210, 160, 50, 16);
        panel.add(lblDate);

        JLabel return_label = new JLabel("Return Date");
        return_label.setBounds(180, 220, 80, 16);
        return_label.setVisible(false);
        panel.add(return_label);

        JCheckBox book_return = new JCheckBox("Book Return");
        book_return.setBounds(262, 188, 128, 23);
        book_return.addActionListener(e -> {
            return_label.setVisible(book_return.isSelected());
            returnCombo.setVisible(book_return.isSelected());

        });
        panel.add(book_return);
        
        
        dateCombo = new JComboBox<>();
        dateCombo.setModel(new DefaultComboBoxModel(new String[] {" "}));
        dateCombo.setBounds(262, 158, 113, 27);
        dateCombo.setEnabled(false);
        panel.add(dateCombo);
        
        returnCombo = new JComboBox<>();
        returnCombo.setModel(new DefaultComboBoxModel(new String[] {" "}));
        returnCombo.setBounds(265, 216, 113, 27);
        panel.add(returnCombo);
        returnCombo.setVisible(book_return.isSelected());
        
        
        ActionListener airportChangeListener = e -> updateAvailableDates();
        from.addActionListener(airportChangeListener);
        to.addActionListener(airportChangeListener);
        
        dateCombo.addActionListener(e -> {
            if (dateCombo.isEnabled() && dateCombo.getSelectedItem() != null) {
                updateReturnDates();
            }
        });


        JButton searchBtn = new JButton("Search Flights");
        searchBtn.setBounds(245, 255, 190, 38);
        searchBtn.addActionListener(e -> {
        	String fromCode = (String) from.getSelectedItem();
            String toCode = (String) to.getSelectedItem();
            if (fromCode == null || fromCode.isEmpty() || toCode == null || toCode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select both From and To airports.");
                return;
            }
            try {
                LocalDate date = LocalDate.parse((String)dateCombo.getSelectedItem());
                int count = (int) p_count.getValue();
                List<Flight> outbound = databaseHandler.pickFlights(fromCode, toCode, date, count);

                if (outbound.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No flights found for this route/date.");
                    return;
                }

                // Return trip: search the opposite direction on the return date
                List<Flight> returns = null;
                if (book_return.isSelected()) {
                    LocalDate returnDate = LocalDate.parse((String)returnCombo.getSelectedItem());
                    if (returnDate.isBefore(date)) {
                        JOptionPane.showMessageDialog(this, "Return date cannot be before the departure date.");
                        return;
                    }
                    returns = databaseHandler.pickFlights(toCode, fromCode, returnDate, count);
                    if (returns.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "No return flights found for this date.");
                        return;
                    }
                }

                BookingFrame bf = new BookingFrame(outbound, returns, count);
                bf.setVisible(true);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid date in YYYY-MM-DD format.");
            }
        });
        panel.add(searchBtn);
 


        return panel;
    }

    private JPanel createViewBookingsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);

        String[] columns = {"Booking ID", "Flight #", "Route", "Date", "Passengers", "Total Price"};
        bookingsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable bookingsTable = new JTable(bookingsModel);
        bookingsTable.getColumnModel().getColumn(4).setPreferredWidth(220);

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        scrollPane.setBounds(15, 15, 670, 255);
        panel.add(scrollPane);

        JButton refreshBtn = new JButton("Refresh Bookings");
        refreshBtn.setBounds(170, 280, 170, 32);
        refreshBtn.addActionListener(e -> loadUserBookings());
        panel.add(refreshBtn);

        JButton cancelBtn = new JButton("Cancel Booking");
        cancelBtn.setBounds(360, 280, 170, 32);
        cancelBtn.addActionListener(e -> {
            int selectedRow = bookingsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a booking to cancel.");
                return;
            }
            int bookingId = (int) bookingsModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + bookingId + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            if (databaseHandler.cancelBooking(bookingId)) {
                JOptionPane.showMessageDialog(this, "Booking " + bookingId + " cancelled.");
                loadUserBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Could not cancel booking " + bookingId + ".");
            }
        });
        panel.add(cancelBtn);

        return panel;
    }

    private void loadUserBookings() {
        bookingsModel.setRowCount(0);
        List<Object[]> bookings = databaseHandler.getBookingsByUser(User.userId);
        for (Object[] row : bookings) {
            bookingsModel.addRow(row);
        }
    }
    
    private void updateAvailableDates() {
        dateCombo.removeAllItems();

        String fromCode = (String) from.getSelectedItem();
        String toCode = (String) to.getSelectedItem();

        if (fromCode == "" || toCode == "" || fromCode.equals("Select") || toCode.equals("Select") || fromCode.equals(toCode)) {
            dateCombo.setEnabled(false);
            returnCombo.removeAllItems();
            returnCombo.setEnabled(false);
            return;
        }

        // 1. Load Outbound Dates (fromCode -> toCode)
        java.util.List<String> outboundDates = databaseHandler.getAvailableDates(fromCode, toCode);
        for (String date : outboundDates) {
            dateCombo.addItem(date);
        }

        if (dateCombo.getItemCount() > 0) {
            dateCombo.setEnabled(true);
            updateReturnDates(); // Refresh return dates based on selected departure date
        } else {
            dateCombo.addItem("No flights");
            dateCombo.setEnabled(false);
            returnCombo.removeAllItems();
            returnCombo.setEnabled(false);
        }
    }

    private void updateReturnDates() {
        returnCombo.removeAllItems();

        String fromCode = (String) from.getSelectedItem();
        String toCode = (String) to.getSelectedItem();
        String departDate = (String) dateCombo.getSelectedItem();

        if (fromCode == "" || toCode == "" || departDate == null || !dateCombo.isEnabled()) {
            returnCombo.setEnabled(false);
            return;
        }

        // 2. Load Return Dates (swapped: toCode -> fromCode)
        java.util.List<String> returnDates = databaseHandler.getAvailableDates(toCode, fromCode);

        for (String retDate : returnDates) {
            // Only show return dates on or after the selected departure date
            if (retDate.compareTo(departDate) >= 0) {
                returnCombo.addItem(retDate);
            }
        }

        if (returnCombo.getItemCount() > 0) {
            returnCombo.setEnabled(true);
        } else {
            returnCombo.addItem("No return flights");
            returnCombo.setEnabled(false);
        }
    }

}
