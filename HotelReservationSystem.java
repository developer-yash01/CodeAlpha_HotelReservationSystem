import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

public class HotelReservationSystem {

    static class Room {
        int roomNumber;
        String category;
        double price;
        boolean isAvailable;

        public Room(int roomNumber, String category, double price, boolean isAvailable) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.price = price;
            this.isAvailable = isAvailable;
        }
    }

    static class Booking {
        String bookingId;
        String guestName;
        int roomNumber;
        double amountPaid;

        public Booking(String bookingId, String guestName, int roomNumber, double amountPaid) {
            this.bookingId = bookingId;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.amountPaid = amountPaid;
        }
    }

    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Booking> bookings = new ArrayList<>();
    private final String FILE_NAME = "hotel_bookings.txt";

    private JFrame frame;
    private JTable roomTable;
    private JTable bookingTable;
    private DefaultTableModel roomModel;
    private DefaultTableModel bookingModel;

    public HotelReservationSystem() {
        initializeRooms();
        loadBookings();

        frame = new JFrame("Grand Alpha Hotel - Reservation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLayout(new BorderLayout());

        Font mainFont = new Font("Be Vietnam Pro", Font.PLAIN, 14);
        Font boldFont = new Font("Be Vietnam Pro", Font.BOLD, 14);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(boldFont);
        tabbedPane.setBackground(new Color(248, 249, 250));

        // --- TAB 1: ROOMS & BOOKING ---
        JPanel bookingPanel = new JPanel(new BorderLayout(10, 10));
        bookingPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        bookingPanel.setBackground(Color.WHITE);

        String[] roomCols = {"Room Number", "Category", "Price / Night", "Status"};
        roomModel = new DefaultTableModel(roomCols, 0);
        roomTable = new JTable(roomModel);
        roomTable.setFont(mainFont);
        roomTable.setRowHeight(25);
        refreshRoomTable();

        JScrollPane roomScroll = new JScrollPane(roomTable);
        bookingPanel.add(roomScroll, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel("Guest Name:");
        nameLabel.setFont(boldFont);
        JTextField nameField = new JTextField(12);
        nameField.setFont(mainFont);

        JLabel roomLabel = new JLabel("Room #:");
        roomLabel.setFont(boldFont);
        JTextField roomField = new JTextField(5);
        roomField.setFont(mainFont);

        JButton bookBtn = new JButton("Process Payment & Book");
        bookBtn.setFont(boldFont);
        bookBtn.setBackground(new Color(41, 128, 185));
        bookBtn.setForeground(Color.WHITE);

        actionPanel.add(nameLabel);
        actionPanel.add(nameField);
        actionPanel.add(roomLabel);
        actionPanel.add(roomField);
        actionPanel.add(bookBtn);

        bookingPanel.add(actionPanel, BorderLayout.SOUTH);

        // --- TAB 2: MANAGE RESERVATIONS ---
        JPanel managePanel = new JPanel(new BorderLayout(10, 10));
        managePanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        managePanel.setBackground(Color.WHITE);

        String[] bookingCols = {"Booking ID", "Guest Name", "Room Number", "Amount Paid"};
        bookingModel = new DefaultTableModel(bookingCols, 0);
        bookingTable = new JTable(bookingModel);
        bookingTable.setFont(mainFont);
        bookingTable.setRowHeight(25);
        refreshBookingTable();

        JScrollPane bookingScroll = new JScrollPane(bookingTable);
        managePanel.add(bookingScroll, BorderLayout.CENTER);

        JPanel cancelPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        cancelPanel.setBackground(Color.WHITE);

        JLabel idLabel = new JLabel("Booking ID to Cancel:");
        idLabel.setFont(boldFont);
        JTextField idField = new JTextField(15);
        idField.setFont(mainFont);

        JButton cancelBtn = new JButton("Cancel Reservation");
        cancelBtn.setFont(boldFont);
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);

        cancelPanel.add(idLabel);
        cancelPanel.add(idField);
        cancelPanel.add(cancelBtn);

        managePanel.add(cancelPanel, BorderLayout.SOUTH);

        // --- ADD TABS ---
        tabbedPane.addTab("Available Rooms & Booking", bookingPanel);
        tabbedPane.addTab("Manage Reservations", managePanel);

        frame.add(tabbedPane, BorderLayout.CENTER);

        // --- BUTTON ACTIONS ---
        bookBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String roomStr = roomField.getText().trim();

                if (name.isEmpty() || roomStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter both Guest Name and Room Number.");
                    return;
                }

                try {
                    int roomNum = Integer.parseInt(roomStr);
                    Room selectedRoom = null;

                    for (Room r : rooms) {
                        if (r.roomNumber == roomNum) {
                            selectedRoom = r;
                            break;
                        }
                    }

                    if (selectedRoom == null) {
                        JOptionPane.showMessageDialog(frame, "Invalid Room Number.");
                    } else if (!selectedRoom.isAvailable) {
                        JOptionPane.showMessageDialog(frame, "Sorry, Room " + roomNum + " is already booked.");
                    } else {
                        int confirm = JOptionPane.showConfirmDialog(frame, 
                            "Total due: $" + selectedRoom.price + "\nSimulate Credit Card Payment?", 
                            "Payment Processing", JOptionPane.YES_NO_OPTION);
                        
                        if (confirm == JOptionPane.YES_OPTION) {
                            selectedRoom.isAvailable = false;
                            String bookingId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                            bookings.add(new Booking(bookingId, name, roomNum, selectedRoom.price));
                            saveBookings();
                            refreshRoomTable();
                            refreshBookingTable();
                            nameField.setText("");
                            roomField.setText("");
                            JOptionPane.showMessageDialog(frame, "Payment Successful! Booking ID: " + bookingId);
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Please enter a valid numeric Room Number.");
                }
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String bId = idField.getText().trim();
                if (bId.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter a Booking ID.");
                    return;
                }

                Booking toCancel = null;
                for (Booking b : bookings) {
                    if (b.bookingId.equalsIgnoreCase(bId)) {
                        toCancel = b;
                        break;
                    }
                }

                if (toCancel != null) {
                    bookings.remove(toCancel);
                    for (Room r : rooms) {
                        if (r.roomNumber == toCancel.roomNumber) {
                            r.isAvailable = true;
                            break;
                        }
                    }
                    saveBookings();
                    refreshRoomTable();
                    refreshBookingTable();
                    idField.setText("");
                    JOptionPane.showMessageDialog(frame, "Reservation Cancelled. $" + toCancel.amountPaid + " refunded.");
                } else {
                    JOptionPane.showMessageDialog(frame, "Booking ID not found.");
                }
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void initializeRooms() {
        rooms.add(new Room(101, "Standard", 100.0, true));
        rooms.add(new Room(102, "Standard", 100.0, true));
        rooms.add(new Room(201, "Deluxe", 180.0, true));
        rooms.add(new Room(202, "Deluxe", 180.0, true));
        rooms.add(new Room(301, "Executive Suite", 350.0, true));
    }

    private void loadBookings() {
        try {
            File file = new File(FILE_NAME);
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                while (scanner.hasNextLine()) {
                    String[] parts = scanner.nextLine().split(",");
                    if (parts.length == 4) {
                        String bId = parts[0];
                        String name = parts[1];
                        int roomNum = Integer.parseInt(parts[2]);
                        double amount = Double.parseDouble(parts[3]);
                        bookings.add(new Booking(bId, name, roomNum, amount));
                        
                        for (Room r : rooms) {
                            if (r.roomNumber == roomNum) {
                                r.isAvailable = false;
                            }
                        }
                    }
                }
                scanner.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveBookings() {
        try {
            FileWriter writer = new FileWriter(FILE_NAME);
            for (Booking b : bookings) {
                writer.write(b.bookingId + "," + b.guestName + "," + b.roomNumber + "," + b.amountPaid + "\n");
            }
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void refreshRoomTable() {
        roomModel.setRowCount(0);
        for (Room r : rooms) {
            String status = r.isAvailable ? "Available" : "Booked";
            roomModel.addRow(new Object[]{r.roomNumber, r.category, "$" + r.price, status});
        }
    }

    private void refreshBookingTable() {
        bookingModel.setRowCount(0);
        for (Booking b : bookings) {
            bookingModel.addRow(new Object[]{b.bookingId, b.guestName, b.roomNumber, "$" + b.amountPaid});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new HotelReservationSystem();
            }
        });
    }
}