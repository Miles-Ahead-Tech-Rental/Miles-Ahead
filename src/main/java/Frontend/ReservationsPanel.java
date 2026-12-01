package Frontend;

import Backend.Entity.Item;
import Backend.Entity.Reservation;
import Backend.Entity.User;
import Backend.Enumeration.ReservationStatus;
import Backend.Managers.FeeCalculator;
import Backend.Managers.ReservationManager;
import Backend.Managers.UserManager;
import Backend.SubClasses.User.Customer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ReservationsPanel extends JPanel {
    private final UserManager userManager;
    private final ReservationManager reservationManager;
    private final Supplier<List<Item>> catalog;
    private final Consumer<String> log;
    private final FeeCalculator feeCalculator = new FeeCalculator();

    private final JComboBox<Choice<Customer>> customerBox = new JComboBox<>();
    private final JComboBox<Choice<Item>> itemBox = new JComboBox<>();
    private final JTextField startField = new JTextField(LocalDate.now().toString());
    private final JTextField endField = new JTextField(LocalDate.now().plusDays(2).toString());
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Customer", "Item", "Start", "End", "Est. Cost", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ReservationsPanel(UserManager userManager, ReservationManager reservationManager,
                             Supplier<List<Item>> catalog, Consumer<String> log) {
        super(new BorderLayout(6, 6));
        this.userManager = userManager;
        this.reservationManager = reservationManager;
        this.catalog = catalog;
        this.log = log;
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 6));
        form.add(new JLabel("Customer:"));
        form.add(customerBox);
        form.add(new JLabel("Item:"));
        form.add(itemBox);
        form.add(new JLabel("Start Date (YYYY-MM-DD):"));
        form.add(startField);
        form.add(new JLabel("End Date (YYYY-MM-DD):"));
        form.add(endField);

        JButton estimateButton = new JButton("Estimate Cost");
        JButton availabilityButton = new JButton("Check Availability");
        JButton reserveButton = new JButton("Create Reservation");
        JButton cancelButton = new JButton("Cancel Selected");
        estimateButton.addActionListener(e -> estimateCost());
        availabilityButton.addActionListener(e -> checkAvailability());
        reserveButton.addActionListener(e -> createReservation());
        cancelButton.addActionListener(e -> cancelSelected());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(estimateButton);
        buttons.add(availabilityButton);
        buttons.add(reserveButton);
        buttons.add(cancelButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(600, 120));

        add(form, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Users, items, and statuses can change on other tabs, so reload whenever this tab is shown
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                refresh();
            }
        });
        refresh();
    }

    public void refresh() {
        Customer selectedCustomer = selected(customerBox);
        customerBox.removeAllItems();
        for (User user : userManager.getUsers()) {
            if (user instanceof Customer customer) {
                Choice<Customer> choice = new Choice<>(customer,
                        customer.getFirstName() + " " + customer.getLastName() + " (ID " + customer.getUserId() + ")");
                customerBox.addItem(choice);
                if (customer == selectedCustomer) {
                    customerBox.setSelectedItem(choice);
                }
            }
        }

        Item selectedItem = selected(itemBox);
        itemBox.removeAllItems();
        for (Item item : catalog.get()) {
            Choice<Item> choice = new Choice<>(item, item.getItemId() + " - " + item.getName());
            itemBox.addItem(choice);
            if (item == selectedItem) {
                itemBox.setSelectedItem(choice);
            }
        }

        tableModel.setRowCount(0);
        for (Reservation reservation : reservationManager.getReservations()) {
            Customer customer = reservation.getCustomer();
            ReservationStatus status = reservation.getReservationStatus();
            tableModel.addRow(new Object[]{
                    reservation.getReservationId(),
                    customer.getFirstName() + " " + customer.getLastName(),
                    reservation.getItem().getName(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    String.format("$%.2f", reservation.getEstimatedCost()),
                    status == ReservationStatus.NONE ? "CANCELLED" : status.name()
            });
        }
    }

    private void estimateCost() {
        Item item = selected(itemBox);
        LocalDate start = readDate(startField);
        LocalDate end = readDate(endField);
        if (item == null || start == null || end == null) {
            showMissing(item);
            return;
        }
        if (end.isBefore(start)) {
            showError("End date cannot be before start date.");
            return;
        }
        log.accept(String.format("Estimated cost for %s (%s to %s): $%.2f",
                item.getName(), start, end, feeCalculator.estimateCost(item, start, end)));
    }

    private void checkAvailability() {
        Item item = selected(itemBox);
        LocalDate start = readDate(startField);
        LocalDate end = readDate(endField);
        if (item == null || start == null || end == null) {
            showMissing(item);
            return;
        }
        if (end.isBefore(start)) {
            showError("End date cannot be before start date.");
            return;
        }
        boolean free = reservationManager.isAvailable(item, start, end);
        log.accept(item.getName() + (free ? " has no bookings from " : " is already booked between ")
                + start + (free ? " to " : " and ") + end + ".");
    }

    private void createReservation() {
        Customer customer = selected(customerBox);
        if (customer == null) {
            showError("Register a customer first.");
            return;
        }
        Item item = selected(itemBox);
        LocalDate start = readDate(startField);
        LocalDate end = readDate(endField);
        if (item == null || start == null || end == null) {
            showMissing(item);
            return;
        }
        try {
            Reservation reservation = reservationManager.reserve(customer, item, start, end, ReservationStatus.RESERVED);
            log.accept(String.format("Created reservation %s: %s for %s, %s to %s, estimated $%.2f",
                    reservation.getReservationId(), item.getName(), customer.getUsername(),
                    start, end, reservation.getEstimatedCost()));
            refresh();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a reservation in the table first.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        if (reservationManager.cancel(id)) {
            log.accept("Cancelled reservation " + id + ".");
            refresh();
        } else {
            showError("Only a reservation that has not been checked out can be cancelled.");
        }
    }

    // Returns the date in the field, or null if it is not a valid date
    private LocalDate readDate(JTextField field) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void showMissing(Item item) {
        showError(item == null ? "Select an item." : "Enter both dates as YYYY-MM-DD.");
    }

    private void showError(String message) {
        log.accept("ERROR: " + message);
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    private static <T> T selected(JComboBox<Choice<T>> box) {
        int index = box.getSelectedIndex();
        return index < 0 ? null : box.getItemAt(index).value();
    }

    // A drop-down entry that displays a label and carries its object
    private record Choice<T>(T value, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
