import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class BookingFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTable flightTable;
    private JTable returnTable;   // stays null for one-way
    private int passengerCount;

    // One-way booking
    public BookingFrame(List<Flight> outbound, int passengerCount) {
        this(outbound, null, passengerCount);
    }

    // Return booking (returns == null means one-way)
    public BookingFrame(List<Flight> outbound, List<Flight> returns, int passengerCount) {
        this.passengerCount = passengerCount;
        boolean isReturn = (returns != null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 650, isReturn ? 560 : 350);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel outLabel = new JLabel("Outbound Flights");
        outLabel.setBounds(20, 15, 300, 20);
        contentPane.add(outLabel);

        flightTable = new JTable(buildModel(outbound));
        JScrollPane scrollPane = new JScrollPane(flightTable);
        scrollPane.setBounds(20, 40, 600, 180);
        contentPane.add(scrollPane);

        int buttonY = 240;
        if (isReturn) {
            JLabel retLabel = new JLabel("Return Flights");
            retLabel.setBounds(20, 230, 300, 20);
            contentPane.add(retLabel);

            returnTable = new JTable(buildModel(returns));
            JScrollPane returnScroll = new JScrollPane(returnTable);
            returnScroll.setBounds(20, 255, 600, 180);
            contentPane.add(returnScroll);
            buttonY = 455;
        }

        JButton bookBtn = new JButton("Confirm Booking");
        bookBtn.setBounds(230, buttonY, 180, 35);
        bookBtn.addActionListener(e -> {
            int selectedRow = flightTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(contentPane, "Please select a flight first.");
                return;
            }
            Flight chosenFlight = outbound.get(selectedRow);
            if (chosenFlight.getSeatsLeft() < passengerCount) {
                JOptionPane.showMessageDialog(contentPane, "Not enough seats available on this flight.");
                return;
            }

            Flight chosenReturn = null;
            if (isReturn) {
                int returnRow = returnTable.getSelectedRow();
                if (returnRow == -1) {
                    JOptionPane.showMessageDialog(contentPane, "Please select a return flight too.");
                    return;
                }
                chosenReturn = returns.get(returnRow);
                if (chosenReturn.getSeatsLeft() < passengerCount) {
                    JOptionPane.showMessageDialog(contentPane, "Not enough seats available on the return flight.");
                    return;
                }
            }

            // Open Passenger Details window
            PassengerDetailsFrame pdf = new PassengerDetailsFrame(chosenFlight, chosenReturn, passengerCount);
            pdf.setVisible(true);
            dispose();
        });
        contentPane.add(bookBtn);
    }

    private DefaultTableModel buildModel(List<Flight> flights) {
        String[] columns = {"Flight #", "From", "To", "Date", "Depart", "Arrive", "Price", "Seats Left"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Flight f : flights) {
            Object[] row = {
                f.getFlightNumber(),
                f.getFrom(),
                f.getTo(),
                f.getDate(),
                f.getDepartTime(),
                f.getArriveTime(),
                f.getPrice(),
                f.getSeatsLeft()
            };
            model.addRow(row);
        }
        return model;
    }
}
