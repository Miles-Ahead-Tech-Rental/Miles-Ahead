package Frontend;

import Backend.Entity.FeeDetails;
import Backend.Entity.Rental;
import Backend.Entity.Reservation;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ReservationStatus;
import Backend.Exceptions.RentalException;
import Backend.Managers.RentalManager;
import Backend.Managers.ReservationManager;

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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;

public class RentalsPanel extends JPanel {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ReservationManager reservationManager;
    private final RentalManager rentalManager;
    private final Consumer<String> log;

    private final JComboBox<ReservationChoice> reservationBox = new JComboBox<>();
    private final JComboBox<ItemCondition> conditionBox = new JComboBox<>(ItemCondition.values());
    private final JTextField newEndField = new JTextField(LocalDate.now().plusDays(5).toString(), 10);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Rental ID", "Customer", "Item", "Checked Out", "Due", "Status", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public RentalsPanel(ReservationManager reservationManager, RentalManager rentalManager, Consumer<String> log) {
        super(new BorderLayout(6, 6));
        this.reservationManager = reservationManager;
        this.rentalManager = rentalManager;
        this.log = log;
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JButton checkOutButton = new JButton("Check Out");
        checkOutButton.addActionListener(e -> checkOut());
        JPanel checkOutBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        checkOutBar.add(new JLabel("Reservation ready for check-out:"));
        checkOutBar.add(reservationBox);
        checkOutBar.add(checkOutButton);

        JButton returnButton = new JButton("Return Selected");
        returnButton.addActionListener(e -> returnSelected());
        JPanel returnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        returnBar.add(new JLabel("Return Condition:"));
        returnBar.add(conditionBox);
        returnBar.add(returnButton);

        JButton extendButton = new JButton("Extend Selected");
        JButton feesButton = new JButton("Show Fees");
        extendButton.addActionListener(e -> extendSelected());
        feesButton.addActionListener(e -> showFees());
        JPanel extendBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        extendBar.add(new JLabel("New End Date (YYYY-MM-DD):"));
        extendBar.add(newEndField);
        extendBar.add(extendButton);
        extendBar.add(feesButton);

        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 6));
        actions.add(returnBar);
        actions.add(extendBar);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Start the return condition at the item's current condition
        table.getSelectionModel().addListSelectionListener(e -> {
            Rental rental = selectedRental();
            if (rental != null && rental.isActive()) {
                conditionBox.setSelectedItem(rental.getReservation().getItem().getItemCondition());
            }
        });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(600, 110));

        add(checkOutBar, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        // Reservations are made on another tab, so reload whenever this tab is shown
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                refresh();
            }
        });
        refresh();
    }

    public void refresh() {
        reservationBox.removeAllItems();
        for (Reservation reservation : reservationManager.getReservations()) {
            if (reservation.getReservationStatus() == ReservationStatus.RESERVED) {
                reservationBox.addItem(new ReservationChoice(reservation));
            }
        }

        Rental selected = selectedRental();
        String selectedId = selected == null ? null : selected.getRentalId();
        tableModel.setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        for (Rental rental : rentalManager.getAllRentals()) {
            Reservation reservation = rental.getReservation();
            String status = !rental.isActive() ? "RETURNED"
                    : now.isAfter(rental.getDueDate()) ? "OVERDUE" : "ACTIVE";
            FeeDetails fees = rental.getFeeBreakdown();
            tableModel.addRow(new Object[]{
                    rental.getRentalId(),
                    reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName(),
                    reservation.getItem().getName(),
                    rental.getCheckoutTime().format(DATE_TIME),
                    rental.getDueDate().format(DATE_TIME),
                    status,
                    fees == null ? "-" : String.format("$%.2f", fees.getTotal())
            });
            if (rental.getRentalId().equals(selectedId)) {
                int row = tableModel.getRowCount() - 1;
                table.setRowSelectionInterval(row, row);
            }
        }
    }

    private void checkOut() {
        ReservationChoice choice = (ReservationChoice) reservationBox.getSelectedItem();
        if (choice == null) {
            showError("There is no reservation to check out. Create one on the Reservations tab.");
            return;
        }
        try {
            Rental rental = rentalManager.checkOut(choice.reservation(), LocalDateTime.now());
            log.accept("Checked out " + rental.getRentalId() + " for reservation "
                    + choice.reservation().getReservationId() + ", due " + rental.getDueDate().format(DATE_TIME));
            refresh();
        } catch (RentalException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnSelected() {
        Rental rental = selectedRental();
        if (rental == null) {
            showError("Select a rental in the table first.");
            return;
        }
        try {
            ItemCondition condition = (ItemCondition) conditionBox.getSelectedItem();
            FeeDetails fees = rentalManager.returnItem(rental.getRentalId(), condition, LocalDateTime.now());
            refresh();
            showSummary("Returned " + rental.getRentalId() + " in " + condition + " condition.", fees);
        } catch (RentalException ex) {
            showError(ex.getMessage());
        }
    }

    private void extendSelected() {
        Rental rental = selectedRental();
        if (rental == null) {
            showError("Select a rental in the table first.");
            return;
        }
        LocalDate newEnd;
        try {
            newEnd = LocalDate.parse(newEndField.getText().trim());
        } catch (DateTimeParseException ex) {
            showError("Enter the new end date as YYYY-MM-DD.");
            return;
        }

        Reservation reservation = rental.getReservation();
        LocalDate firstAddedDay = reservation.getEndDate().plusDays(1);
        if (rental.isActive() && !newEnd.isBefore(firstAddedDay)
                && !reservationManager.isAvailable(reservation.getItem(), firstAddedDay, newEnd, reservation)) {
            showError("Another reservation for this item overlaps the extra days.");
            return;
        }
        try {
            Rental extended = rentalManager.extendRental(rental.getRentalId(), newEnd, LocalDateTime.now());
            log.accept(String.format("Extended %s to %s, new estimated cost $%.2f",
                    extended.getRentalId(), newEnd, reservation.getEstimatedCost()));
            refresh();
        } catch (RentalException ex) {
            showError(ex.getMessage());
        }
    }

    private void showFees() {
        Rental rental = selectedRental();
        if (rental == null || rental.getFeeBreakdown() == null) {
            showError("Select a returned rental in the table first.");
            return;
        }
        showSummary("Fees for " + rental.getRentalId() + ":", rental.getFeeBreakdown());
    }

    private Rental selectedRental() {
        int row = table.getSelectedRow();
        return row < 0 ? null : rentalManager.findRental((String) tableModel.getValueAt(row, 0));
    }

    private void showSummary(String heading, FeeDetails fees) {
        String message = heading + "\n" + fees.getItemizedSummary();
        log.accept(message);
        JOptionPane.showMessageDialog(this, message, "Fee Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        log.accept("ERROR: " + message);
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    // A drop-down entry for a reservation that is waiting to be picked up
    private record ReservationChoice(Reservation reservation) {
        @Override
        public String toString() {
            return reservation.getReservationId() + ": " + reservation.getItem().getName() + " for "
                    + reservation.getCustomer().getUsername() + ", " + reservation.getStartDate()
                    + " to " + reservation.getEndDate();
        }
    }
}
