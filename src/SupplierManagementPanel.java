import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SupplierManagementPanel extends JPanel {

    private JTextField supplierNameField, phoneField, addressField;
    private JTextField prodNameField, buyPriceField, qtyField;
    private JLabel selectedMemoLabel;
    
    private JTable table;
    private DefaultTableModel tableModel;

    private String currentCompany;
    private File selectedMemoFile = null;
    private List<SupplierPurchase> purchaseList = new ArrayList<>();

    public static class SupplierPurchase {
        String date;
        String supplierName;
        String phone;
        String address;
        String productName;
        double buyPrice;
        int quantity;
        String memoPath;

        public SupplierPurchase(String date, String supplierName, String phone, String address, 
                                String productName, double buyPrice, int quantity, String memoPath) {
            this.date = date;
            this.supplierName = supplierName;
            this.phone = phone;
            this.address = address;
            this.productName = productName;
            this.buyPrice = buyPrice;
            this.quantity = quantity;
            this.memoPath = memoPath;
        }

        public double getTotalCost() { return buyPrice * quantity; }

        public String toFileString() {
            return date + ";" + supplierName + ";" + phone + ";" + address + ";" + 
                   productName + ";" + buyPrice + ";" + quantity + ";" + memoPath;
        }

      public static SupplierPurchase fromFileString(String line) {
            String[] parts = line.split(";");
            // পুরোনো বা নতুন যেকোনো ফরম্যাটের ডেটা নিরাপদে হ্যান্ডেল করার জন্য
            if (parts.length >= 10) {
                // পুরোনো ফরম্যাট (রেঞ্জ সহ): Date, Name, Phone, Address, Product, BuyPrice, MinSell, MaxSell, Qty, Memo
                return new SupplierPurchase(parts[0], parts[1], parts[2], parts[3], parts[4], 
                                            Double.parseDouble(parts[5]), Integer.parseInt(parts[8]), parts[9]);
            } else if (parts.length >= 8) {
                // নতুন আপডেট করা ফরম্যাট (রেঞ্জ ছাড়া): Date, Name, Phone, Address, Product, BuyPrice, Qty, Memo
                return new SupplierPurchase(parts[0], parts[1], parts[2], parts[3], parts[4], 
                                            Double.parseDouble(parts[5]), Integer.parseInt(parts[6]), parts[7]);
            }
            return null;
        }
    }

    public SupplierManagementPanel(String companyName) {
        this.currentCompany = companyName;
        setLayout(new BorderLayout(12, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        addAncestorListener(new AncestorListener() {
            @Override public void ancestorAdded(AncestorEvent event) { refreshData(); }
            @Override public void ancestorRemoved(AncestorEvent event) {}
            @Override public void ancestorMoved(AncestorEvent event) {}
        });

        // ---------------- ১. ইনপুট ফর্ম ----------------
        JPanel leftContainer = new JPanel(new BorderLayout(10, 10));
        leftContainer.setBackground(Color.WHITE);

        JPanel supplierPanel = new JPanel(new GridBagLayout());
        supplierPanel.setBackground(Color.WHITE);
        supplierPanel.setBorder(BorderFactory.createTitledBorder("1. Supplier / Vendor Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        supplierNameField = new JTextField(14);
        phoneField = new JTextField(14);
        addressField = new JTextField(14);

        addFormRow(supplierPanel, gbc, 0, "Supplier Name:", supplierNameField);
        addFormRow(supplierPanel, gbc, 1, "Phone Number:", phoneField);
        addFormRow(supplierPanel, gbc, 2, "Address / Market:", addressField);

        JPanel purchasePanel = new JPanel(new GridBagLayout());
        purchasePanel.setBackground(Color.WHITE);
        purchasePanel.setBorder(BorderFactory.createTitledBorder("2. Purchase & Stock Import"));

        prodNameField = new JTextField(12);
        buyPriceField = new JTextField(8);
        qtyField = new JTextField(8);

        JButton uploadMemoBtn = new JButton("Upload Buying Memo");
        uploadMemoBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        uploadMemoBtn.addActionListener(e -> selectMemoImage());

        selectedMemoLabel = new JLabel("No memo selected");
        selectedMemoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel memoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        memoPanel.setBackground(Color.WHITE);
        memoPanel.add(uploadMemoBtn);
        memoPanel.add(selectedMemoLabel);

        JButton saveRecordBtn = new JButton("Save Purchase & Update Stock");
        saveRecordBtn.setBackground(new Color(16, 185, 129));
        saveRecordBtn.setForeground(Color.WHITE);
        saveRecordBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        saveRecordBtn.addActionListener(e -> handleSavePurchase());

        addFormRow(purchasePanel, gbc, 0, "Product Name:", prodNameField);
        addFormRow(purchasePanel, gbc, 1, "Buying Price (TK):", buyPriceField);
        addFormRow(purchasePanel, gbc, 2, "Quantity Bought:", qtyField);
        addFormRow(purchasePanel, gbc, 3, "Purchase Memo:", memoPanel);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        purchasePanel.add(saveRecordBtn, gbc);

        leftContainer.add(supplierPanel, BorderLayout.NORTH);
        leftContainer.add(purchasePanel, BorderLayout.CENTER);

        add(leftContainer, BorderLayout.WEST);

        // ---------------- ২. টেবিল ও ইতিহাস ----------------
        String[] columns = {"Date", "Supplier", "Phone", "Product", "Qty", "Buy Price", "Total Cost", "Memo Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1 && row < purchaseList.size()) {
                    SupplierPurchase p = purchaseList.get(row);
                    if (e.getClickCount() == 2) {
                        showPurchaseDetails(p);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Supplier Purchase Records (Double click row to view memo)"));

        add(scrollPane, BorderLayout.CENTER);
        refreshData();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void selectMemoImage() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedMemoFile = chooser.getSelectedFile();
            selectedMemoLabel.setText(selectedMemoFile.getName());

            // 🟢 মেমো সিলেক্ট করার সাথে সাথে সঠিক মেমো প্রিভিউ দেখানোর পপ-আপ
            try {
                ImageIcon icon = new ImageIcon(selectedMemoFile.getAbsolutePath());
                Image img = icon.getImage().getScaledInstance(350, 450, Image.SCALE_SMOOTH);
                JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(img)), "Memo Preview Check", JOptionPane.PLAIN_MESSAGE);
            } catch (Exception ex) {
                System.err.println("Could not preview image: " + ex.getMessage());
            }
        }
    }

    private void handleSavePurchase() {
        try {
            String sName = supplierNameField.getText().trim();
            String sPhone = phoneField.getText().trim();
            String sAddress = addressField.getText().trim();

            String pName = prodNameField.getText().trim();
            String buyText = buyPriceField.getText().trim();
            String qtyText = qtyField.getText().trim();

            if (sName.isEmpty() || sPhone.isEmpty() || pName.isEmpty() || buyText.isEmpty() || qtyText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Supplier Name, Phone, Product, Buy Price, and Quantity!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double buyPrice = Double.parseDouble(buyText);
            int qty = Integer.parseInt(qtyText);

            String memoPath = "No Memo";
            if (selectedMemoFile != null) {
                memoPath = DataManager.copyMemoImage(currentCompany, selectedMemoFile);
            }

            String date = LocalDate.now().toString();
            SupplierPurchase purchase = new SupplierPurchase(date, sName, sPhone, sAddress, pName, buyPrice, qty, memoPath);

            // ১. স্টক বাড়ানো ও ক্যাটালগে সেভ (ডিফল্ট রেঞ্জ ফাঁকা বা জিরো রেখে আপডেট করা হচ্ছে)
            Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);
            String searchKey = pName.toLowerCase();
            double existingMinSell = 0;
            double existingMaxSell = 0;
            int currentStock = 0;

            if (catalog.containsKey(searchKey)) {
                DataManager.ProductInfo info = catalog.get(searchKey);
                currentStock = info.stockQuantity;
                existingMinSell = info.minSellPrice;
                existingMaxSell = info.maxSellPrice;
            }

            int newStock = currentStock + qty; 
            DataManager.saveProductCatalog(currentCompany, pName, buyPrice, existingMinSell, existingMaxSell, newStock);

            // ২. সাপ্লায়ারের লেনদেন ফাইলে সেভ
            saveSupplierPurchase(purchase);

            JOptionPane.showMessageDialog(this, "Supplier purchase recorded and stock updated (+ " + qty + " pcs)!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            refreshData();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error processing purchase: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSupplierPurchase(SupplierPurchase purchase) throws IOException {
        File dir = new File("data/suppliers");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "data/suppliers/" + currentCompany.replaceAll("\\s+", "_") + "_suppliers.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(purchase.toFileString());
            writer.newLine();
        }
    }

    public void setCompany(String companyName) {
        this.currentCompany = companyName;
        refreshData();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        purchaseList.clear();

        if (currentCompany == null || currentCompany.isEmpty()) return;

        File file = new File("data/suppliers/" + currentCompany.replaceAll("\\s+", "_") + "_suppliers.txt");
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    SupplierPurchase p = SupplierPurchase.fromFileString(line);
                    if (p != null) {
                        purchaseList.add(p);
                        tableModel.addRow(new Object[]{
                            p.date, p.supplierName, p.phone, p.productName, p.quantity, p.buyPrice, p.getTotalCost(),
                            p.memoPath.equals("No Memo") ? "No Memo" : "View Image"
                        });
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load supplier records: " + e.getMessage());
        }
    }

  private void showPurchaseDetails(SupplierPurchase p) {
        StringBuilder sb = new StringBuilder();
        sb.append("Supplier Name : ").append(p.supplierName).append("\n");
        sb.append("Phone Number  : ").append(p.phone).append("\n");
        sb.append("Address       : ").append(p.address).append("\n");
        sb.append("Product Name  : ").append(p.productName).append("\n");
        sb.append("Quantity      : ").append(p.quantity).append(" pcs\n");
        sb.append("Buy Price     : ").append(p.buyPrice).append(" TK\n");
        sb.append("Total Cost    : ").append(p.getTotalCost()).append(" TK\n");

        // মেমো ইমেজ দেখানোর লজিক
        if (p.memoPath != null && !p.memoPath.equals("No Memo") && !p.memoPath.trim().isEmpty()) {
            File imgFile = new File(p.memoPath);
            
            // যদি সরাসরি পাথ না পাওয়া যায়, তবে বর্তমান ডিরেক্টরি বা প্রজেক্ট পাথ চেক করা
            if (!imgFile.exists()) {
                imgFile = new File(System.getProperty("user.dir"), p.memoPath);
            }

            if (imgFile.exists()) {
                try {
                    ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                    Image img = icon.getImage().getScaledInstance(400, 500, Image.SCALE_SMOOTH);
                    
                    // প্যানেল বা ডায়ালগে ইমেজ দেখানোর ব্যবস্থা
                    JOptionPane.showMessageDialog(
                        this, 
                        new JLabel(new ImageIcon(img)), 
                        "Buying Memo Preview - " + p.supplierName, 
                        JOptionPane.PLAIN_MESSAGE
                    );
                    return;
                } catch (Exception e) {
                    System.err.println("Error loading memo image: " + e.getMessage());
                }
            } else {
                System.err.println("Memo file not found at path: " + imgFile.getAbsolutePath());
            }
        }

        // ছবি না থাকলে শুধু টেক্সট ডিটেইলস দেখাবে
        JOptionPane.showMessageDialog(this, sb.toString(), "Supplier Details - " + p.supplierName, JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearFields() {
        supplierNameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        prodNameField.setText("");
        buyPriceField.setText("");
        qtyField.setText("");
        selectedMemoFile = null;
        selectedMemoLabel.setText("No memo selected");
    }
}
