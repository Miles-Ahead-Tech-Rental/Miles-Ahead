package Frontend;

import Backend.Entity.*;
import Backend.Enumeration.*;
import Backend.Managers.*;
import Backend.SubClasses.Item.*;
import Backend.SubClasses.User.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class MainGUI extends JFrame {
    static final Color NAVY = new Color(23, 38, 57), TEAL = new Color(0, 109, 112), BG = new Color(241, 245, 249), INK = new Color(30, 45, 62), MUTED = new Color(91, 108, 125);
    final DataManager dataManager = new DataManager();
    final UserManager userManager = dataManager.getUserManager();
    final ReservationManager reservationManager = dataManager.getReservationManager();
    final InventoryManager inventoryManager = dataManager.getInventoryManager();
    final RentalManager rentalManager = dataManager.getRentalManager();
    
    User currentUser;
    JTabbedPane tabs;
    JLabel feedback;
    JTable catalogTable, reservationTable, rentalTable;
    JTextField keyword, minRate, maxRate;
    JComboBox<String> categoryFilter;
    final FeeCalculator fees = new FeeCalculator();

    final LoginPanel loginPanel = new LoginPanel(this);
    final CatalogPanel catalogPanel = new CatalogPanel(this);
    final DashboardPanel dashboardPanel = new DashboardPanel(this);
    final StaffPanel staffPanel = new StaffPanel(this);
    public void showLogin(){showAuth(false);}
    public void showPanel(UserRole role){if(currentUser==null || currentUser.getRole()!=role)throw new IllegalStateException("Access denied.");showDashboard();}
    public void showError(String message){JOptionPane.showMessageDialog(this,message,"Please check your entry",JOptionPane.WARNING_MESSAGE);}
    void showAuth(boolean register){loginPanel.showAuth(register);}
    JPanel inventoryTab(){return catalogPanel.inventoryTab();}
    void refreshCatalog(){catalogPanel.searchCatalog();}
    JPanel reservationsTab(){return dashboardPanel.reservationsTab();}
    JPanel rentalsTab(){return dashboardPanel.rentalsTab();}
    void refreshReservations(){dashboardPanel.refreshReservations();}
    void refreshRentals(){dashboardPanel.refreshRentals();}
    void rentalDetails(){dashboardPanel.rentalDetails();}
    void extendRental(){dashboardPanel.extendRental();}
    void cancelReservation(){dashboardPanel.cancelReservation();}
    void checkout(){staffPanel.checkout();}
    void returnRental(){staffPanel.returnRental();}
    void updateEquipment(){staffPanel.updateEquipment();}
    void listUsers(){staffPanel.listUsers();}
    void addStaff(){staffPanel.addStaff();}
    void addEquipment(){new ItemFormDialog(this,inventoryManager).addItem();}
    void reserveDialog(Item initial){new ReservationDialog(this).reserveDialog(initial);}
    public MainGUI() {
        super("Miles Ahead | Equipment Rental");
        dataManager.loadAll();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setSize(1160, 760);
        setLocationRelativeTo(null);
        showLogin();
    }
    void addItemToCatalog(Item item) { inventoryManager.addItem(item); }
    Item findItemById(String id) { return inventoryManager.findItemById(id); }
    boolean staff() { return currentUser != null && currentUser.getRole() == UserRole.STAFF; }
    void requireStaff() { if (!staff()) throw new IllegalStateException("Staff access required."); }
    boolean owns(Reservation r) { return currentUser != null && (staff() || r.getCustomer().getUserId().equals(currentUser.getUserId())); }
    String person(User u) { return u.getFirstName() + " " + u.getLastName(); }
    String money(double n) { return String.format(java.util.Locale.US, "$%,.2f", n); }
    JLabel label(String value, int size, Color color, boolean bold) {
        JLabel l = new JLabel(value); l.setForeground(color); l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size)); return l;
    }
    JPanel panel(LayoutManager layout, Color color) { JPanel p = new JPanel(layout); p.setBackground(color); return p; }
    JPanel padded(LayoutManager layout, Color color, int n) { JPanel p = panel(layout,color); p.setBorder(BorderFactory.createEmptyBorder(n,n,n,n)); return p; }
    JButton button(String text, boolean primary, Runnable action) {
        JButton b = new JButton(text); b.setFont(new Font("SansSerif", Font.BOLD, 13)); b.setForeground(primary ? Color.WHITE : INK); b.setBackground(primary ? TEAL : Color.WHITE); b.setOpaque(true); b.setContentAreaFilled(true); b.setFocusPainted(false); b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? TEAL : new Color(205,215,225)), BorderFactory.createEmptyBorder(10,14,10,14))); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e -> run(action)); return b;
    }
    void run(Runnable action) { try { action.run(); dataManager.saveAll(); } catch (Exception e) { showError(e.getMessage() == null ? "Action failed." : e.getMessage()); } }
    void notice(String s) { if (feedback != null) feedback.setText(s); }
    void info(String title, String s) { JOptionPane.showMessageDialog(this,s,title,JOptionPane.INFORMATION_MESSAGE); }
    JTextField field(String value) { JTextField f = new JTextField(value, 19); f.setPreferredSize(new Dimension(220,34)); return f; }
    JPanel form() { return padded(new GridLayout(0,2,12,10), Color.WHITE,12); }
    void row(JPanel p,String title,JComponent c) { p.add(label(title,13,INK,true)); p.add(c); }
    String required(JTextField f,String name) { String s=f.getText().trim(); if(s.isEmpty()) throw new IllegalArgumentException(name+" is required."); return s; }
    boolean confirm(String title, Object content) { return JOptionPane.showConfirmDialog(this,content,title,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION; }
    void createUser(JTextField first,JTextField last,JTextField email,JTextField username,JPasswordField password,JTextField extra,JTextField phone,boolean employee) {
        if(employee) requireStaff();
        String f=required(first,"First name"), l=required(last,"Last name"), em=required(email,"Email"), un=required(username,"Username"), pw=new String(password.getPassword()), ex=required(extra,employee?"Employee ID":"Address");
        if(!em.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Enter a valid email address.");
        if(pw.isBlank()) throw new IllegalArgumentException("Password is required.");
        String id=userManager.nextUserId();
        User u;
        if(employee){Staff s=new Staff(id,f,l,em,un,pw,ex);s.setEmployeeId(ex);u=s;}else u=new Customer(id,f,l,em,un,pw,ex);
        u.setPhone(required(phone,"Phone")); loginPanel.registerAccount(u);
    }
    void showDashboard() {
        getRootPane().setDefaultButton(null);
        JPanel root=panel(new BorderLayout(),BG); JPanel header=padded(new BorderLayout(18,0),NAVY,20);
        JPanel brand=panel(new GridLayout(0,1,0,4),NAVY);brand.add(label("MILES / AHEAD",23,Color.WHITE,true));brand.add(label(staff()?"Staff workspace":"Customer workspace",13,new Color(151,210,209),false));header.add(brand,BorderLayout.WEST);
        JPanel account=panel(new FlowLayout(FlowLayout.RIGHT,10,5),NAVY);account.add(label(person(currentUser)+"  /  "+(staff()?"STAFF":"CUSTOMER"),13,Color.WHITE,true));
        if(staff()){account.add(button("List All Users",false,this::listUsers));account.add(button("Add Staff",false,this::addStaff));}account.add(button("Sign out",false,()->showAuth(false)));header.add(account,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        tabs=new JTabbedPane();tabs.setFont(new Font("SansSerif",Font.BOLD,14));tabs.setBackground(BG);tabs.addTab("Inventory & Catalog",inventoryTab());tabs.addTab("Reservations",reservationsTab());tabs.addTab("Rentals & Returns",rentalsTab());tabs.addChangeListener(e->refreshAll());
        JPanel body=padded(new BorderLayout(),BG,18);body.add(tabs);root.add(body,BorderLayout.CENTER);
        feedback=label("Welcome, "+currentUser.getFirstName()+". Select a tab to get started.",13,MUTED,false);JPanel footer=padded(new BorderLayout(),Color.WHITE,12);footer.add(feedback);root.add(footer,BorderLayout.SOUTH);setContentPane(root);refreshAll();revalidate();repaint();
    }
    JPanel page(String title,String subtitle) {
        JPanel p=padded(new BorderLayout(0,16),BG,18); JPanel top=panel(new GridLayout(0,1,0,5),BG);top.add(label(title,27,INK,true));top.add(label(subtitle,14,MUTED,false));p.add(top,BorderLayout.NORTH);return p;
    }
    JTable table(String... columns) {
        JTable t=new JTable(new DefaultTableModel(columns,0){@Override public boolean isCellEditable(int r,int c){return false;}});t.setRowHeight(39);t.setFont(new Font("SansSerif",Font.PLAIN,13));t.setForeground(INK);t.setSelectionBackground(new Color(211,236,235));t.setSelectionForeground(INK);t.setShowVerticalLines(false);t.setGridColor(new Color(229,235,240));t.setFillsViewportHeight(true);t.setAutoCreateRowSorter(true);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));t.getTableHeader().setReorderingAllowed(false);return t;
    }
    JScrollPane scroll(JTable t){JScrollPane s=new JScrollPane(t);s.setBorder(BorderFactory.createLineBorder(new Color(215,225,234)));return s;}
    DefaultTableModel model(JTable t){return (DefaultTableModel)t.getModel();}
    String selected(JTable t){int r=t.getSelectedRow();if(r<0)throw new IllegalArgumentException("Select a row first.");return String.valueOf(t.getModel().getValueAt(t.convertRowIndexToModel(r),0));}
    JPanel toolbar(){return panel(new FlowLayout(FlowLayout.LEFT,8,4),BG);}
    Item selectedItem(){return findItemById(selected(catalogTable));}
    Reservation selectedReservation(){Reservation r=reservationManager.findReservation(selected(reservationTable));if(r==null||!owns(r))throw new IllegalArgumentException("Reservation not accessible.");return r;}
    Rental selectedRental(){Rental r=rentalManager.findRental(selected(rentalTable));if(r==null||!owns(r.getReservation()))throw new IllegalArgumentException("Rental not accessible.");return r;}
    void refreshAll(){if(currentUser==null)return;try{refreshCatalog();}catch(IllegalArgumentException ignored){}refreshReservations();refreshRentals();}
    public static void main(String[] args){MilesAheadApp.main(args);}
}
