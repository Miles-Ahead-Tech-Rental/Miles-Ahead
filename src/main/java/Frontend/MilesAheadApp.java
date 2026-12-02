package Frontend;
import javax.swing.*;
public class MilesAheadApp {
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");}catch(Exception ignored){}try{new MainGUI().setVisible(true);}catch(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"Startup error",JOptionPane.ERROR_MESSAGE);}});}
}
