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

public class LoginPanel extends JPanel {
    private final MainGUI gui;
    public LoginPanel(MainGUI gui){this.gui=gui;userManager=gui.userManager;}
    private final UserManager userManager;
    public void submitLogin(String user,String pass){User u=userManager.login(user,pass);if(u==null)throw new IllegalArgumentException("Incorrect username or password.");gui.currentUser=u;gui.showPanel(u.getRole());}
    public void registerAccount(User newUser){if(newUser.getRole()==UserRole.STAFF)gui.requireStaff();userManager.registerUser(newUser);gui.dataManager.saveAll();}
    public void showAuth(boolean register) {
        gui.userManager.logout(); gui.currentUser=null; gui.feedback=null; gui.getRootPane().setDefaultButton(null);
        JPanel root=gui.panel(new GridLayout(1,2),gui.BG);
        JPanel brand=gui.padded(new GridBagLayout(),gui.NAVY,42);
        JPanel copy=gui.panel(new GridLayout(0,1,0,18),gui.NAVY);
        copy.add(gui.label("MILES / AHEAD",19,new Color(111,224,215),true));
        copy.add(gui.label("Gear up for",38,Color.WHITE,true)); copy.add(gui.label("what's next.",38,Color.WHITE,true));
        copy.add(gui.label("Equipment rental, made simple.",16,new Color(201,215,228),false));
        copy.add(gui.label("Laptops  /  Cameras  /  Audio  /  Projectors",13,new Color(201,215,228),false));
        brand.add(copy); root.add(brand);
        JPanel right=gui.padded(new GridBagLayout(),gui.BG,30); JPanel card=gui.padded(new BorderLayout(0,18),Color.WHITE,26);
        JPanel heading=gui.panel(new GridLayout(0,1,0,6),Color.WHITE);
        heading.add(gui.label(register?"Create your account":"Welcome back",27,gui.INK,true)); heading.add(gui.label(register?"Register as a customer to get started.":"Sign in to access your workspace.",13,gui.MUTED,false)); card.add(heading,BorderLayout.NORTH);
        JPanel fields=gui.form(); JTextField username=gui.field(""); JPasswordField password=new JPasswordField(19);
        JTextField first=gui.field(""),last=gui.field(""),email=gui.field(""),address=gui.field(""),phone=gui.field("");
        if(register){gui.row(fields,"First name",first);gui.row(fields,"Last name",last);gui.row(fields,"Email",email);gui.row(fields,"Address",address);gui.row(fields,"Phone",phone);}
        gui.row(fields,"Username",username);gui.row(fields,"Password",password);card.add(fields,BorderLayout.CENTER);
        JPanel actions=gui.panel(new GridLayout(0,1,0,9),Color.WHITE);
        JButton submit=gui.button(register?"Create account":"Sign in",true,()->{
            if(register){gui.createUser(first,last,email,username,password,address,phone,false); showAuth(false); gui.info("Account created","Your customer account is ready. Sign in with your username and password.");}
            else {submitLogin(username.getText().trim(),new String(password.getPassword()));}
        });
        actions.add(submit); actions.add(gui.button(register?"Back to sign in":"New customer? Create account",false,()->showAuth(!register)));
        card.add(actions,BorderLayout.SOUTH); right.add(card);root.add(right);removeAll();setLayout(new BorderLayout());add(root);gui.setContentPane(this);gui.getRootPane().setDefaultButton(submit);gui.revalidate();gui.repaint();
    }
}
