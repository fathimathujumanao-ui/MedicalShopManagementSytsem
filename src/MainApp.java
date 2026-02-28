import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;


public class MainApp extends JFrame {
    private JTextField tfName, tfBrand, tfMRP, tfQty, tfMFG, tfEXP, tfGST, tfSearch;
    private DefaultTableModel tableModel;
    private JTable table;

    // Sales components
    private JPanel salesPanel;
    private JTable salesTable;
    private DefaultTableModel salesModel;
    private JButton btnAddToBill, btnGenerateBill;
    private JTextField tfSaleQty;

    public MainApp() {
        setTitle("Medical Shop Management System");
        setSize(1200, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        // ---------- TITLE BAR ----------
        JLabel lblTitle = new JLabel("MEDLINK MEDICINES", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(220, 235, 250));
        lblTitle.setForeground(new Color(30, 70, 130));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lblTitle, BorderLayout.NORTH);


        // ---------- LEFT SIDEBAR ----------
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(new Color(230, 240, 250));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton btnAddMed = new JButton("Add Medicine");
        JButton btnUpdateMed = new JButton("Update Medicine");
        JButton btnDeleteMed = new JButton("Delete Medicine");
        JButton btnTotalMed = new JButton("Total Medicines");
        JButton btnSales = new JButton("Sales / Billing");
        JButton btnLogout = new JButton("Logout");

        JButton[] sideButtons = {btnAddMed, btnUpdateMed, btnDeleteMed, btnTotalMed, btnSales, btnLogout};
        for (JButton b : sideButtons) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(160, 40));
            b.setFocusPainted(false);
            b.setBackground(new Color(180, 205, 230));
            b.setFont(new Font("Segoe UI", Font.BOLD, 13));
            b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            sidePanel.add(b);
            sidePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        add(sidePanel, BorderLayout.WEST);

        // ---------- RIGHT MAIN PANEL ----------
        JPanel rightPanel = new JPanel(new CardLayout());

        // ---------- Medicine Panel ----------
        JPanel medicinePanel = new JPanel(new BorderLayout(10, 10));

        // ---------- TOP INPUT PANEL ----------
        JPanel panelTop = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfName = new JTextField(10);
        tfBrand = new JTextField(10);
        tfMRP = new JTextField(10);
        tfQty = new JTextField(10);
        tfMFG = new JTextField(10);
        tfEXP = new JTextField(10);
        tfGST = new JTextField(10);
        tfSearch = new JTextField(10);

        // Row 1 - Labels
        gbc.gridx = 0; gbc.gridy = 0; panelTop.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; panelTop.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 2; panelTop.add(new JLabel("MRP:"), gbc);
        gbc.gridx = 3; panelTop.add(new JLabel("Qty:"), gbc);
        gbc.gridx = 4; panelTop.add(new JLabel("MFG Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 5; panelTop.add(new JLabel("EXP Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 6; panelTop.add(new JLabel("GST:"), gbc);
        gbc.gridx = 7; panelTop.add(new JLabel("Search:"), gbc);

        // Row 2 - TextFields
        gbc.gridy = 1;
        gbc.gridx = 0; panelTop.add(tfName, gbc);
        gbc.gridx = 1; panelTop.add(tfBrand, gbc);
        gbc.gridx = 2; panelTop.add(tfMRP, gbc);
        gbc.gridx = 3; panelTop.add(tfQty, gbc);
        gbc.gridx = 4; panelTop.add(tfMFG, gbc);
        gbc.gridx = 5; panelTop.add(tfEXP, gbc);
        gbc.gridx = 6; panelTop.add(tfGST, gbc);
        gbc.gridx = 7; panelTop.add(tfSearch, gbc);

        medicinePanel.add(panelTop, BorderLayout.NORTH);

        // ---------- TABLE ----------
        tableModel = new DefaultTableModel(new Object[]{"ID","No","Name","Brand","MFG","Expiry","Qty","MRP","GST"},0){
            public boolean isCellEditable(int row,int column){ return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.removeColumn(table.getColumnModel().getColumn(0)); // hide ID
        medicinePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        rightPanel.add(medicinePanel, "MEDICINE");

        // ---------- SALES PANEL ----------
        salesPanel = new JPanel(new BorderLayout(10,10));

        salesModel = new DefaultTableModel(new Object[]{"No","Name","Brand","MFG","EXP","Qty","MRP","GST","Amount"},0){
            public boolean isCellEditable(int row,int column){ return false; }
        };
        salesTable = new JTable(salesModel);
        salesTable.setRowHeight(25);
        salesPanel.add(new JScrollPane(salesTable), BorderLayout.CENTER);

        JPanel panelBottom = new JPanel();
        panelBottom.add(new JLabel("Enter Qty:"));
        tfSaleQty = new JTextField(5);
        panelBottom.add(tfSaleQty);

        btnAddToBill = new JButton("Add to Bill");
        btnGenerateBill = new JButton("Generate Bill");

        panelBottom.add(btnAddToBill);
        panelBottom.add(btnGenerateBill);

        salesPanel.add(panelBottom, BorderLayout.SOUTH);

        rightPanel.add(salesPanel, "SALES");

        add(rightPanel, BorderLayout.CENTER);

        CardLayout cl = (CardLayout) rightPanel.getLayout();

        // ---------- LOAD DATA ----------
        loadMedicines();

        // ---------- ACTIONS ----------
        tfSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchMedicines(tfSearch.getText());
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if(row!=-1){
                    tfName.setText(tableModel.getValueAt(row,2).toString());
                    tfBrand.setText(tableModel.getValueAt(row,3).toString());
                    tfMFG.setText(tableModel.getValueAt(row,4).toString());
                    tfEXP.setText(tableModel.getValueAt(row,5).toString());
                    tfQty.setText(tableModel.getValueAt(row,6).toString());
                    tfMRP.setText(tableModel.getValueAt(row,7).toString());
                    tfGST.setText(tableModel.getValueAt(row,8).toString());
                }
            }
        });

        // Sidebar button actions
        btnAddMed.addActionListener(e -> { cl.show(rightPanel,"MEDICINE"); addMedicine(); });
        btnUpdateMed.addActionListener(e -> { cl.show(rightPanel,"MEDICINE"); updateMedicine(); });
        btnDeleteMed.addActionListener(e -> { cl.show(rightPanel,"MEDICINE"); deleteMedicine(); });
        btnTotalMed.addActionListener(e -> { cl.show(rightPanel,"MEDICINE"); showTotalMedicines(); });

        btnSales.addActionListener(e -> cl.show(rightPanel,"SALES"));
        btnLogout.addActionListener(e -> { dispose(); JOptionPane.showMessageDialog(null,"Logged out successfully!"); });

        // ---------- SALES BUTTON ACTIONS ----------
        btnAddToBill.addActionListener(e -> addToBill());
        btnGenerateBill.addActionListener(e -> generateBill());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ------------- Medicine Methods (unchanged) -------------
    private void loadMedicines() {
        tableModel.setRowCount(0);
        try(Connection conn = DBConnection.getConnection()){
            String sql = "SELECT * FROM medicines ORDER BY id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            int no=1;
            while(rs.next()){
                tableModel.addRow(new Object[]{
                        rs.getInt("id"), // hidden ID
                        no++, // No
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getString("mfg_date"),
                        rs.getString("exp_date"),
                        rs.getInt("qty"),
                        rs.getDouble("MRP"),
                        rs.getDouble("gst")
                });
            }
        }catch(SQLException e){ }
    }

    private void addMedicine(){
        String name=tfName.getText();
        String brand=tfBrand.getText();
        String mrpStr=tfMRP.getText();
        String qtyStr=tfQty.getText();
        String mfg=tfMFG.getText();
        String exp=tfEXP.getText();
        String gstStr=tfGST.getText();

        if(name.isEmpty() || brand.isEmpty() || mrpStr.isEmpty() || qtyStr.isEmpty() || mfg.isEmpty() || exp.isEmpty() || gstStr.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please fill all fields");
            return;
        }

        try{
            double mrp=Double.parseDouble(mrpStr);
            int qty=Integer.parseInt(qtyStr);
            double gst=Double.parseDouble(gstStr);

            try(Connection conn=DBConnection.getConnection()){
                String sql="INSERT INTO medicines(name,brand,MRP,qty,mfg_date,exp_date,gst) VALUES(?,?,?,?,?,?,?)";
                PreparedStatement pst=conn.prepareStatement(sql);
                pst.setString(1,name);
                pst.setString(2,brand);
                pst.setDouble(3,mrp);
                pst.setInt(4,qty);
                pst.setString(5,mfg);
                pst.setString(6,exp);
                pst.setDouble(7,gst);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this,"Medicine added successfully!");
                clearForm();
                loadMedicines();
            }

        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Invalid number format");
        }catch(SQLException e){
            JOptionPane.showMessageDialog(this,"Database error: "+e.getMessage());
        }
    }

    private void updateMedicine(){
        int row=table.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select a medicine to update"); return; }
        int id=Integer.parseInt(tableModel.getValueAt(row,0).toString());

        String name=tfName.getText();
        String brand=tfBrand.getText();
        String mrpStr=tfMRP.getText();
        String qtyStr=tfQty.getText();
        String mfg=tfMFG.getText();
        String exp=tfEXP.getText();
        String gstStr=tfGST.getText();

        if(name.isEmpty() || brand.isEmpty() || mrpStr.isEmpty() || qtyStr.isEmpty() || mfg.isEmpty() || exp.isEmpty() || gstStr.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please fill all fields");
            return;
        }

        try{
            double mrp=Double.parseDouble(mrpStr);
            int qty=Integer.parseInt(qtyStr);
            double gst=Double.parseDouble(gstStr);

            try(Connection conn=DBConnection.getConnection()){
                String sql="UPDATE medicines SET name=?,brand=?,MRP=?,qty=?,mfg_date=?,exp_date=?,gst=? WHERE id=?";
                PreparedStatement pst=conn.prepareStatement(sql);
                pst.setString(1,name);
                pst.setString(2,brand);
                pst.setDouble(3,mrp);
                pst.setInt(4,qty);
                pst.setString(5,mfg);
                pst.setString(6,exp);
                pst.setDouble(7,gst);
                pst.setInt(8,id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this,"Medicine updated successfully!");
                clearForm();
                loadMedicines();
            }

        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Invalid number format");
        }catch(SQLException e){
            JOptionPane.showMessageDialog(this,"Database error: "+e.getMessage());
        }
    }

    private void deleteMedicine(){
        int row=table.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select a medicine to delete"); return; }

        int confirm=JOptionPane.showConfirmDialog(this,"Are you sure you want to delete?","Confirm",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION) return;

        int id=Integer.parseInt(tableModel.getValueAt(row,0).toString());

        try(Connection conn=DBConnection.getConnection()){
            String sql="DELETE FROM medicines WHERE id=?";
            PreparedStatement pst=conn.prepareStatement(sql);
            pst.setInt(1,id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this,"Medicine deleted successfully!");
            clearForm();
            loadMedicines();
        }catch(SQLException e){
            JOptionPane.showMessageDialog(this,"Database error: "+e.getMessage());
        }
    }

    private void searchMedicines(String keyword){
        tableModel.setRowCount(0);
        try(Connection conn=DBConnection.getConnection()){
            String sql="SELECT * FROM medicines WHERE name LIKE ? OR brand LIKE ? ORDER BY id";
            PreparedStatement pst=conn.prepareStatement(sql);
            pst.setString(1,"%"+keyword+"%");
            pst.setString(2,"%"+keyword+"%");
            ResultSet rs=pst.executeQuery();
            int no=1;
            while(rs.next()){
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        no++,
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getString("mfg_date"),
                        rs.getString("exp_date"),
                        rs.getInt("qty"),
                        rs.getDouble("MRP"),
                        rs.getDouble("gst")
                });
            }
        }catch(SQLException e){ }
    }

    private void showTotalMedicines(){
        loadMedicines();
        JOptionPane.showMessageDialog(this,"Total medicines: "+tableModel.getRowCount());
    }

    private void clearForm(){
        tfName.setText("");
        tfBrand.setText("");
        tfMRP.setText("");
        tfQty.setText("");
        tfMFG.setText("");
        tfEXP.setText("");
        tfGST.setText("");
    }

    // ------------- Sales/Billing Methods -------------
    private void addToBill(){
        int row = table.getSelectedRow();
        if(row==-1){
            JOptionPane.showMessageDialog(this,"Select a medicine to add to bill");
            return;
        }

        int qtyToBuy;
        try{
            qtyToBuy = Integer.parseInt(tfSaleQty.getText());
        }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this,"Invalid quantity");
            return;
        }

        int availableQty = Integer.parseInt(tableModel.getValueAt(row,6).toString());
        if(qtyToBuy>availableQty){
            JOptionPane.showMessageDialog(this,"Not enough stock available");
            return;
        }

        String name = tableModel.getValueAt(row,2).toString();
        String brand = tableModel.getValueAt(row,3).toString();
        String mfg = tableModel.getValueAt(row,4).toString();
        String exp = tableModel.getValueAt(row,5).toString();
        int qty = qtyToBuy;
        double mrp = Double.parseDouble(tableModel.getValueAt(row,7).toString());
        double gst = Double.parseDouble(tableModel.getValueAt(row,8).toString());
        double amount = qty * mrp * (1 + gst/100);

        int no = salesModel.getRowCount()+1;
        salesModel.addRow(new Object[]{no,name,brand,mfg,exp,qty,mrp,gst,amount});
    }

    private void generateBill(){
        if(salesModel.getRowCount()==0){
            JOptionPane.showMessageDialog(this,"No items in bill");
            return;
        }

        double total=0;
        StringBuilder bill = new StringBuilder("********** BILL **********\n\n");
        for(int i=0;i<salesModel.getRowCount();i++){
            bill.append("No: ").append(salesModel.getValueAt(i,0))
                .append(", Name: ").append(salesModel.getValueAt(i,1))
                .append(", Qty: ").append(salesModel.getValueAt(i,5))
                .append(", Amount: ").append(String.format("%.2f",salesModel.getValueAt(i,8)))
                .append("\n");
            total += Double.parseDouble(salesModel.getValueAt(i,8).toString());
        }
        bill.append("\nTotal Amount: ").append(String.format("%.2f",total));

        JOptionPane.showMessageDialog(this,bill.toString(),"Bill",JOptionPane.INFORMATION_MESSAGE);

        // Reduce stock after billing
        try(Connection conn = DBConnection.getConnection()){
            for(int i=0;i<salesModel.getRowCount();i++){
                String medName = salesModel.getValueAt(i,1).toString();
                int qtySold = Integer.parseInt(salesModel.getValueAt(i,5).toString());

                String sql = "UPDATE medicines SET qty = qty - ? WHERE name=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setInt(1,qtySold);
                pst.setString(2,medName);
                pst.executeUpdate();
            }
        }catch(SQLException e){ }

        salesModel.setRowCount(0);
        loadMedicines();
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->new MainApp().setVisible(true));
    }
}
