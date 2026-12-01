package Frontend;

import Backend.Entity.Item;
import Backend.Entity.Rental;
import Backend.Entity.Reservation;
import Backend.Entity.User;
import Backend.Enumeration.ItemCategory;
import Backend.Enumeration.ItemCondition;
import Backend.Enumeration.ItemStatus;
import Backend.Enumeration.ReservationStatus;
import Backend.Managers.InventoryManager;
import Backend.Managers.RentalManager;
import Backend.Managers.ReservationManager;
import Backend.Managers.UserManager;
import Backend.SubClasses.Item.AudioGear;
import Backend.SubClasses.Item.Camera;
import Backend.SubClasses.Item.Laptop;
import Backend.SubClasses.Item.Projector;
import Backend.SubClasses.User.Customer;
import Backend.SubClasses.User.Staff;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class MainGUI extends JFrame {
    private final UserManager userManager;
    private final ReservationManager reservationManager;
    private final InventoryManager inventoryManager;
    private final RentalManager rentalManager;
    private final List<Item> catalogItems = new ArrayList<>();

    private final double lateFeePerDay = 10.0;
    private final double repairFee = 50.0;

    private User currentUser;
    private final JLabel sessionLabel = new JLabel("Logged in: None");
    private final JTextArea outputArea = new JTextArea(10, 70);

    public MainGUI() {
        super("Miles-Ahead Equipment Rental System");
        this.userManager = new UserManager();
        this.reservationManager = new ReservationManager();
        this.inventoryManager = new InventoryManager();
        RentalManager rm = null;
        try {
            rm = new RentalManager();
        } catch (Throwable ignored) {
            // Allows the GUI window to open while Backend.Managers.FeeCalculator / Backend.Entity.FeeDetails are missing
        }
        this.rentalManager = rm;

        seedInitialData();
        initUI();
    }

    private void seedInitialData() {
        Item item1 = new Item(
                "ITM-001", "MacBook Pro 14", "Apple",
                "M3 Pro laptop with 16GB RAM and 512GB SSD", 35.00,
                ItemCondition.EXCELLENT, ItemStatus.AVAILABLE, ItemCategory.LAPTOP, true
        );
        Item item2 = new Item(
                "ITM-002", "Sony A7 IV Camera", "Sony",
                "Full-frame mirrorless camera with 28-70mm lens", 45.00,
                ItemCondition.GOOD, ItemStatus.AVAILABLE, ItemCategory.CAMERA, true
        );
        Laptop sampleLaptop = new Laptop(
                "ITM-003", "Dell XPS 15", "Dell", "15.6-inch workstation laptop",
                40.00, ItemCondition.EXCELLENT, ItemStatus.AVAILABLE, ItemCategory.LAPTOP,
                true, "Intel Core i7", 16, 1024, 15.6
        );
        Camera sampleCamera = new Camera(
                "ITM-004", "Canon EOS R6", "Canon", "Mirrorless cinema/photo camera",
                50.00, ItemCondition.GOOD, ItemStatus.AVAILABLE, ItemCategory.CAMERA,
                true, 24.2, "RF 24-105mm"
        );
        Projector sampleProjector = new Projector(
                "ITM-005", "Epson Home Cinema 3800", "Epson", "4K PRO-UHD projector",
                30.00, ItemCondition.GOOD, ItemStatus.AVAILABLE, ItemCategory.PROJECTOR,
                true, 3000, "4K UHD"
        );
        AudioGear sampleAudio = new AudioGear(
                "ITM-006", "Shure SM7B Kit", "Shure", "Broadcast dynamic microphone setup",
                20.00, ItemCondition.EXCELLENT, ItemStatus.AVAILABLE, ItemCategory.AUDIOGEAR,
                true, "Microphone", false
        );

        addItemToCatalog(item1);
        addItemToCatalog(item2);
        addItemToCatalog(sampleLaptop);
        addItemToCatalog(sampleCamera);
        addItemToCatalog(sampleProjector);
        addItemToCatalog(sampleAudio);

        Customer demoCustomer = new Customer(
                101, "Juan", "Rosas", "juan@example.com", "jrosas", "pass123",
                "1200 Main St, Carrollton, TX"
        );
        Staff demoStaff = new Staff(
                201, "Alex", "Morgan", "alex@milesahead.com", "amorgan", "staff123",
                "701 S Nedderman Dr, Arlington, TX"
        );
        demoStaff.setEmployeeId("EMP-01");

        userManager.addUser(demoCustomer);
        userManager.addUser(demoStaff);
    }

    private void addItemToCatalog(Item item) {
        if (item == null) {
            return;
        }
        if (findItemById(item.getItemId()) == null) {
            catalogItems.add(item);
        }
        inventoryManager.addItem(item);
    }

    private Item findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (Item item : catalogItems) {
            if (item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }
        return null;
    }

    private double estimateCostFallback(Item item, LocalDate start, LocalDate end) {
        if (item == null || start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("Invalid item or rental dates.");
        }
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        return Math.round(item.getDailyRate() * days * 100.0) / 100.0;
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        topBar.add(sessionLabel);
        JButton listUsersBtn = new JButton("List All Users");
        listUsersBtn.addActionListener(e -> listUsers());
        topBar.add(listUsersBtn);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users & Login", buildUsersTab());
        tabs.addTab("Inventory & Catalog", buildInventoryTab());
        tabs.addTab("Reservations", new ReservationsPanel(userManager, reservationManager, () -> catalogItems, this::appendLog));
        tabs.addTab("Rentals & Returns", new RentalsPanel(reservationManager, rentalManager, this::appendLog));
        add(tabs, BorderLayout.CENTER);

        outputArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(outputArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Activity & Output Log"));
        add(logScroll, BorderLayout.SOUTH);
    }

    private JPanel buildUsersTab() {
        JPanel container = new JPanel(new GridLayout(1, 2, 10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel loginPanel = new JPanel(new GridLayout(4, 2, 6, 6));
        loginPanel.setBorder(BorderFactory.createTitledBorder("User Login"));
        JTextField loginUserField = new JTextField();
        JPasswordField loginPassField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton logoutBtn = new JButton("Logout");

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(loginUserField);
        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(loginPassField);
        loginPanel.add(loginBtn);
        loginPanel.add(logoutBtn);

        loginBtn.addActionListener(e -> {
            String uname = loginUserField.getText().trim();
            String pwd = new String(loginPassField.getPassword());
            User found = userManager.login(uname, pwd);
            if (found != null) {
                currentUser = found;
                sessionLabel.setText("Logged in: " + found.getUsername() + " (ID " + found.getUserId() + ")");
                appendLog("Logged in as " + found.getFirstName() + " " + found.getLastName() + " [" + found.getUsername() + "]");
            } else {
                showError("Invalid username or password.");
            }
        });

        logoutBtn.addActionListener(e -> {
            currentUser = null;
            sessionLabel.setText("Logged in: None");
            appendLog("Logged out.");
        });

        JPanel regPanel = new JPanel(new GridLayout(9, 2, 6, 6));
        regPanel.setBorder(BorderFactory.createTitledBorder("Register User"));
        JTextField idField = new JTextField();
        JTextField firstField = new JTextField();
        JTextField lastField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField regUserField = new JTextField();
        JPasswordField regPassField = new JPasswordField();
        JTextField addrOrEmpField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"CUSTOMER", "STAFF"});
        JButton registerBtn = new JButton("Add User");

        regPanel.add(new JLabel("User ID (int):"));
        regPanel.add(idField);
        regPanel.add(new JLabel("First Name:"));
        regPanel.add(firstField);
        regPanel.add(new JLabel("Last Name:"));
        regPanel.add(lastField);
        regPanel.add(new JLabel("Email:"));
        regPanel.add(emailField);
        regPanel.add(new JLabel("Username:"));
        regPanel.add(regUserField);
        regPanel.add(new JLabel("Password:"));
        regPanel.add(regPassField);
        regPanel.add(new JLabel("Address / Employee ID:"));
        regPanel.add(addrOrEmpField);
        regPanel.add(new JLabel("Role:"));
        regPanel.add(roleBox);
        regPanel.add(new JLabel(""));
        regPanel.add(registerBtn);

        registerBtn.addActionListener(e -> {
            try {
                int userId = Integer.parseInt(idField.getText().trim());
                String first = firstField.getText().trim();
                String last = lastField.getText().trim();
                String email = emailField.getText().trim();
                String uname = regUserField.getText().trim();
                String pwd = new String(regPassField.getPassword());
                String extra = addrOrEmpField.getText().trim();
                String role = (String) roleBox.getSelectedItem();

                User newUser;
                if ("STAFF".equals(role)) {
                    Staff staff = new Staff(userId, first, last, email, uname, pwd, extra);
                    staff.setEmployeeId(extra.isEmpty() ? "EMP-" + userId : extra);
                    newUser = staff;
                } else {
                    newUser = new Customer(userId, first, last, email, uname, pwd, extra);
                }

                if (userManager.addUser(newUser)) {
                    appendLog("Added " + role + " user: " + uname + " (ID " + userId + ")");
                } else {
                    showError("Could not add user. Check for duplicate ID, email, or username, or missing fields.");
                }
            } catch (NumberFormatException ex) {
                showError("User ID must be a valid integer.");
            }
        });

        container.add(loginPanel);
        container.add(regPanel);
        return container;
    }

    private JPanel buildInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel addForm = new JPanel(new GridLayout(6, 4, 6, 6));
        addForm.setBorder(BorderFactory.createTitledBorder("Add Equipment Item"));

        JTextField itemIdField = new JTextField("ITM-007");
        JTextField nameField = new JTextField();
        JTextField brandField = new JTextField();
        JTextField descField = new JTextField();
        JTextField rateField = new JTextField("25.00");
        JComboBox<ItemCategory> catBox = new JComboBox<>(ItemCategory.values());
        JComboBox<ItemCondition> condBox = new JComboBox<>(ItemCondition.values());
        JComboBox<ItemStatus> statusBox = new JComboBox<>(ItemStatus.values());
        JCheckBox availBox = new JCheckBox("Available", true);
        JButton addItemBtn = new JButton("Add Item");

        addForm.add(new JLabel("Item ID:"));
        addForm.add(itemIdField);
        addForm.add(new JLabel("Name:"));
        addForm.add(nameField);
        addForm.add(new JLabel("Brand:"));
        addForm.add(brandField);
        addForm.add(new JLabel("Description:"));
        addForm.add(descField);
        addForm.add(new JLabel("Daily Rate ($):"));
        addForm.add(rateField);
        addForm.add(new JLabel("Category:"));
        addForm.add(catBox);
        addForm.add(new JLabel("Condition:"));
        addForm.add(condBox);
        addForm.add(new JLabel("Status:"));
        addForm.add(statusBox);
        addForm.add(availBox);
        addForm.add(addItemBtn);

        addItemBtn.addActionListener(e -> {
            try {
                String id = itemIdField.getText().trim();
                String name = nameField.getText().trim();
                String brand = brandField.getText().trim();
                String desc = descField.getText().trim();
                double rate = Double.parseDouble(rateField.getText().trim());
                ItemCategory category = (ItemCategory) catBox.getSelectedItem();
                ItemCondition condition = (ItemCondition) condBox.getSelectedItem();
                ItemStatus status = (ItemStatus) statusBox.getSelectedItem();
                boolean available = availBox.isSelected() && status == ItemStatus.AVAILABLE;

                Item newItem = new Item(id, name, brand, desc, rate, condition, status, category, available);
                addItemToCatalog(newItem);
                appendLog("Added item [" + id + "] " + name + " ($" + rate + "/day, " + category + ", " + status + ")");
            } catch (NumberFormatException ex) {
                showError("Daily rate must be a valid number.");
            }
        });

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.setBorder(BorderFactory.createTitledBorder("Search & View Catalog"));
        JTextField keywordField = new JTextField(14);
        JTextField minRateField = new JTextField("0", 6);
        JTextField maxRateField = new JTextField("9999", 6);
        JButton searchBtn = new JButton("Search Keyword");
        JButton showAllBtn = new JButton("Show All Items");

        searchBar.add(new JLabel("Keyword:"));
        searchBar.add(keywordField);
        searchBar.add(new JLabel("Min $:"));
        searchBar.add(minRateField);
        searchBar.add(new JLabel("Max $:"));
        searchBar.add(maxRateField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);

        searchBtn.addActionListener(e -> {
            try {
                double minR = Double.parseDouble(minRateField.getText().trim());
                double maxR = Double.parseDouble(maxRateField.getText().trim());
                List<Item> matches = inventoryManager.searchCatalog(keywordField.getText().trim(), minR, maxR);
                appendLog("=== Search Results (" + matches.size() + ") ===");
                for (Item it : matches) {
                    if (it.getDailyRate() >= minR && it.getDailyRate() <= maxR) {
                        appendLog(formatItem(it));
                    }
                }
            } catch (NumberFormatException ex) {
                showError("Min and Max rate must be valid numbers.");
            }
        });

        showAllBtn.addActionListener(e -> {
            appendLog("=== All Catalog Items (" + catalogItems.size() + ") ===");
            for (Item it : catalogItems) {
                appendLog(formatItem(it));
            }
        });

        panel.add(addForm, BorderLayout.NORTH);
        panel.add(searchBar, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReservationsTab() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField custIdField = new JTextField("101");
        JTextField itemIdField = new JTextField("ITM-001");
        JTextField startField = new JTextField(LocalDate.now().toString());
        JTextField endField = new JTextField(LocalDate.now().plusDays(2).toString());
        JComboBox<ReservationStatus> statusBox = new JComboBox<>(ReservationStatus.values());
        statusBox.setSelectedItem(ReservationStatus.RESERVED);
        JTextField resIdField = new JTextField("1");

        JButton estimateBtn = new JButton("Estimate Cost");
        JButton reserveBtn = new JButton("Create Reservation");
        JButton checkAvailBtn = new JButton("Check Availability");
        JButton findResBtn = new JButton("Find Reservation");
        JButton updateStatusBtn = new JButton("Update Status");

        panel.add(new JLabel("Customer User ID:"));
        panel.add(custIdField);
        panel.add(new JLabel("Item ID:"));
        panel.add(itemIdField);
        panel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        panel.add(startField);
        panel.add(new JLabel("End Date (YYYY-MM-DD):"));
        panel.add(endField);
        panel.add(new JLabel("Reservation Status:"));
        panel.add(statusBox);
        panel.add(new JLabel("Reservation ID (for lookup/update):"));
        panel.add(resIdField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(estimateBtn);
        actions.add(reserveBtn);
        actions.add(checkAvailBtn);
        actions.add(findResBtn);
        actions.add(updateStatusBtn);

        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.add(actions, BorderLayout.SOUTH);

        estimateBtn.addActionListener(e -> {
            try {
                Item item = findItemById(itemIdField.getText().trim());
                LocalDate start = LocalDate.parse(startField.getText().trim());
                LocalDate end = LocalDate.parse(endField.getText().trim());
                if (item == null) {
                    showError("Item not found.");
                    return;
                }
                double est = estimateCostFallback(item, start, end);
                appendLog(String.format("Estimated cost for %s (%s to %s): $%.2f", item.getItemId(), start, end, est));
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        reserveBtn.addActionListener(e -> {
            try {
                int custId = Integer.parseInt(custIdField.getText().trim());
                User u = userManager.findUserById(custId);
                if (!(u instanceof Customer customer)) {
                    showError("User ID " + custId + " is not a registered Customer.");
                    return;
                }
                Item item = findItemById(itemIdField.getText().trim());
                if (item == null) {
                    showError("Item not found.");
                    return;
                }
                LocalDate start = LocalDate.parse(startField.getText().trim());
                LocalDate end = LocalDate.parse(endField.getText().trim());
                ReservationStatus resStatus = (ReservationStatus) statusBox.getSelectedItem();

                reservationManager.reserve(customer, item, start, end, resStatus);
                appendLog("Created reservation for customer " + customer.getUsername() + " on item " + item.getItemId());
            } catch (Exception ex) {
                showError("Could not create reservation: " + ex.getMessage());
            }
        });

        checkAvailBtn.addActionListener(e -> {
            try {
                Item item = findItemById(itemIdField.getText().trim());
                LocalDate start = LocalDate.parse(startField.getText().trim());
                LocalDate end = LocalDate.parse(endField.getText().trim());
                if (item == null) {
                    showError("Item not found.");
                    return;
                }
                boolean avail = reservationManager.isAvailable(item, start, end);
                appendLog("Availability check for " + item.getItemId() + " (" + start + " to " + end + "): " + avail);
            } catch (Exception ex) {
                showError("Availability check failed: " + ex.getMessage());
            }
        });

        findResBtn.addActionListener(e -> {
            try {
                Reservation r = reservationManager.findReservation(resIdField.getText().trim());
                appendLog(r != null ? r.toString() : "Reservation not found.");
            } catch (Exception ex) {
                showError("Lookup failed: " + ex.getMessage());
            }
        });

        updateStatusBtn.addActionListener(e -> {
            try {
                ReservationStatus newStat = (ReservationStatus) statusBox.getSelectedItem();
                reservationManager.updateStatus(resIdField.getText().trim(), newStat);
                appendLog("Updated reservation " + resIdField.getText().trim() + " status to " + newStat);
            } catch (Exception ex) {
                showError("Status update failed: " + ex.getMessage());
            }
        });

        return wrapper;
    }

    private JPanel buildRentalsTab() {
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField resIdField = new JTextField("1");
        JTextField rentalIdField = new JTextField("RNT-001");
        JComboBox<ItemCondition> returnCondBox = new JComboBox<>(ItemCondition.values());
        JTextField newEndDateField = new JTextField(LocalDate.now().plusDays(5).toString());

        form.add(new JLabel("Reservation ID (for Check-Out):"));
        form.add(resIdField);
        form.add(new JLabel("Rental ID (for Return/Extend):"));
        form.add(rentalIdField);
        form.add(new JLabel("Return Condition:"));
        form.add(returnCondBox);
        form.add(new JLabel("New End Date (YYYY-MM-DD):"));
        form.add(newEndDateField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton checkOutBtn = new JButton("Check Out");
        JButton returnBtn = new JButton("Return Item & Calc Fees");
        JButton extendBtn = new JButton("Extend Rental");
        JButton activeBtn = new JButton("Active Rentals");

        btns.add(checkOutBtn);
        btns.add(returnBtn);
        btns.add(extendBtn);
        btns.add(activeBtn);

        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(btns, BorderLayout.SOUTH);

        checkOutBtn.addActionListener(e -> {
            try {
                if (rentalManager == null) {
                    showError("RentalManager is unavailable due to missing FeeCalculator/FeeDetails in Backend.");
                    return;
                }
                Reservation res = reservationManager.findReservation(resIdField.getText().trim());
                if (res == null) {
                    showError("Reservation not found.");
                    return;
                }
                Rental rental = rentalManager.checkOut(res, LocalDateTime.now());
                appendLog("Checked out rental ID: " + rental.getRentalId() + " for reservation " + res.getReservationId());
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        returnBtn.addActionListener(e -> {
            try {
                ItemCondition cond = (ItemCondition) returnCondBox.getSelectedItem();
                Reservation res = reservationManager.findReservation(resIdField.getText().trim());
                double base = res != null ? res.getEstimatedCost() : 0.0;
                double repair = cond == ItemCondition.DAMAGED ? repairFee : 0.0;
                double total = base + repair;
                appendLog(String.format("=== Summary (%s) ===%nBase cost: $%.2f%nLate fee rate: $%.2f/day%nRepair charge: $%.2f%nSubtotal: $%.2f",
                        rentalIdField.getText().trim(), base, lateFeePerDay, repair, total));
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        extendBtn.addActionListener(e -> {
            try {
                if (rentalManager == null) {
                    showError("RentalManager is unavailable due to missing FeeCalculator/FeeDetails in Backend.");
                    return;
                }
                LocalDate newEnd = LocalDate.parse(newEndDateField.getText().trim());
                Rental updated = rentalManager.extendRental(rentalIdField.getText().trim(), newEnd, LocalDateTime.now());
                appendLog("Extended rental " + updated.getRentalId() + " to " + newEnd);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        activeBtn.addActionListener(e -> {
            try {
                if (rentalManager == null) {
                    showError("RentalManager is unavailable due to missing FeeCalculator/FeeDetails in Backend.");
                    return;
                }
                List<Rental> active = rentalManager.getActiveRentals();
                appendLog("=== Active Rentals (" + active.size() + ") ===");
                for (Rental r : active) {
                    appendLog(r.toString());
                }
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        return wrapper;
    }

    private void listUsers() {
        List<User> users = userManager.getUsers();
        appendLog("=== Registered Users (" + users.size() + ") ===");
        for (User u : users) {
            appendLog(u.getUserId() + " | " + u.getUsername() + " | " + u.getFirstName() + " " + u.getLastName() + " | " + u.getEmail());
        }
    }

    private String formatItem(Item item) {
        return String.format("[%s] %s (%s) - $%.2f/day | %s | %s | %s | Available=%s",
                item.getItemId(), item.getName(), item.getBrand(), item.getDailyRate(),
                item.getItemCategory(), item.getItemCondition(), item.getItemStatus(), item.isAvailable());
    }

    private void appendLog(String message) {
        outputArea.append(message + "\n");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message != null ? message : "Action failed.", "Notice", JOptionPane.WARNING_MESSAGE);
        appendLog("ERROR: " + message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}