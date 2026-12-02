package Backend.Managers;
import Backend.Entity.*;
import Backend.Enumeration.*;
import Backend.SubClasses.Item.*;
import Backend.SubClasses.User.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class DataManager {
    private final UserManager userManager = new UserManager();
    private final InventoryManager inventoryManager = new InventoryManager();
    private final ReservationManager reservationManager = new ReservationManager();
    private final RentalManager rentalManager;
    private final Path file;
    public DataManager() { this(Path.of("data", "miles-ahead.ser")); }
    public DataManager(Path file) {
        this.file = file.toAbsolutePath();
        try { rentalManager = new RentalManager(); } catch (Exception e) { throw new IllegalStateException(e); }
        rentalManager.setReservationManager(reservationManager);
    }
    public UserManager getUserManager() { return userManager; }
    public InventoryManager getInventoryManager() { return inventoryManager; }
    public ReservationManager getReservationManager() { return reservationManager; }
    public RentalManager getRentalManager() { return rentalManager; }
    public List<Item> getItems() { return inventoryManager.getItems(); }
    public void addItem(Item item) { inventoryManager.addItem(item); }
    public Item findItemById(String id) { return inventoryManager.findItemById(id); }
    private record Snapshot(List<User> users, List<Item> items, List<Reservation> reservations, List<Rental> rentals) implements Serializable { private static final long serialVersionUID = 1L; }
    public void loadAll() {
        if (!Files.exists(file)) { seedInitialData(); saveAll(); return; }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("maxdepth=40;maxrefs=100000;maxbytes=20000000;Backend.**;java.base/*;!*"));
            Snapshot snapshot = (Snapshot) in.readObject();
            userManager.restore(snapshot.users()); inventoryManager.restore(snapshot.items());
            reservationManager.restore(snapshot.reservations()); rentalManager.restore(snapshot.rentals());
        } catch (IOException | ClassNotFoundException | ClassCastException e) { throw new IllegalStateException("Cannot load saved data: " + file, e); }
    }
    public void saveAll() {
        Path temp = file.resolveSibling(file.getFileName()+".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(new Snapshot(userManager.getUsers(), inventoryManager.getItems(), reservationManager.getReservations(), rentalManager.getRentals()));
            }
            try { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { throw new IllegalStateException("Cannot save application data: " + file,e); }
    }
    private void seedInitialData() {
        Item item1 = new Laptop(
                "ITM-001", "MacBook Pro 14", "Apple",
                "M3 Pro laptop with 16GB RAM and 512GB SSD", 35.00,
                ItemCondition.EXCELLENT, ItemStatus.AVAILABLE, ItemCategory.LAPTOP, true, "Apple M3 Pro", 16, 512, 14
        );
        Item item2 = new Camera(
                "ITM-002", "Sony A7 IV Camera", "Sony",
                "Full-frame mirrorless camera with 28-70mm lens", 45.00,
                ItemCondition.GOOD, ItemStatus.AVAILABLE, ItemCategory.CAMERA, true, 33, "28-70mm"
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

        inventoryManager.addItem(item1);
        inventoryManager.addItem(item2);
        inventoryManager.addItem(sampleLaptop);
        inventoryManager.addItem(sampleCamera);
        inventoryManager.addItem(sampleProjector);
        inventoryManager.addItem(sampleAudio);

        Customer demoCustomer = new Customer(
                "101", "Juan", "Rosas", "juan@example.com", "jrosas", "pass123",
                "1200 Main St, Carrollton, TX"
        );
        Staff demoStaff = new Staff(
                "201", "Alex", "Morgan", "alex@milesahead.com", "amorgan", "staff123",
                "701 S Nedderman Dr, Arlington, TX"
        );
        demoStaff.setEmployeeId("EMP-01");

        userManager.addUser(demoCustomer);
        userManager.addUser(demoStaff);
    }

}
