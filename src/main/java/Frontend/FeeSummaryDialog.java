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

public class FeeSummaryDialog {
    private final MainGUI gui; private final FeeBreakdown fees;
    public FeeSummaryDialog(MainGUI gui,FeeBreakdown fees){this.gui=gui;this.fees=fees;}
    public void displayItemizedFees(){gui.info("Return receipt",fees.getItemizedSummary());}
}
