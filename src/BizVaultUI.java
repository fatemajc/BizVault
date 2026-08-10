import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BizVaultUI extends JFrame {

    private JComboBox<String> companyDropdown;
    private JTextField nameField, minSellField, maxSellField, sellField, qtyField;
    private JPasswordField buyField;
    private JToggleButton showBuyBtn;
    private JLabel selectedMemoLabel, rangeHintLabel;
    private JTable table;
    private DefaultTableModel tableModel;

    private File selectedMemoFile = null;
    private List<Transaction> currentTransactionList = new ArrayList<>();
    private Map<String, DataManager.ProductInfo> productCatalog;
    private int selectedRowIndex = -1;

    private CustomerSalesPanel customerSalesPanel;
    private ProductCatalogPanel productCatalogPanel;

   public BizVaultUI() {
        setTitle("BizVault - Multi-Company Ledger & Bill Tracker");
        setSize(1050, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 🟢 অবজেক্ট দুটি ইনিশিয়ালাইজ করো (কারেন্ট সিলেক্টেড কোম্পানি দিয়ে)
        String defaultCompany = "Jase Enterprise";
        customerSalesPanel = new CustomerSalesPanel(defaultCompany);
        productCatalogPanel = new ProductCatalogPanel(defaultCompany);

        // ---------------- ১. টপ হেডার ----------------
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        headerPanel.setBackground(new Color(240, 244, 248));
        
        JLabel companyLabel = new JLabel("Select Company:");
        companyLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        String[] companies = {"Jase Enterprise", "Sammam Enterprise", "Juthi Enterprise", "Mahi Enterprise", "Rafi Enterprise"};
        companyDropdown = new JComboBox<>(companies);
        companyDropdown.setFont(new Font("SansSerif", Font.PLAIN, 14));

        companyDropdown.addActionListener(e -> {
            String selectedCompany = (String) companyDropdown.getSelectedItem();

            if (customerSalesPanel != null) {
                customerSalesPanel.setCompany(selectedCompany);
            }
            if (productCatalogPanel != null) {
                productCatalogPanel.setCompany(selectedCompany);
            }

            loadCompanyData(); 
        });

        headerPanel.add(companyLabel);
        headerPanel.add(companyDropdown);
        add(headerPanel, BorderLayout.NORTH);
        // ---------------- ২. ইনপুট ফর্ম প্যানেল ----------------
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Product & Sales Entry"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(12);
        
        buyField = new JPasswordField(8);
        buyField.setEchoChar('•');

        showBuyBtn = new JToggleButton("Show");
        showBuyBtn.setPreferredSize(new Dimension(60, 22));
        showBuyBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        showBuyBtn.addActionListener(e -> {
            if (showBuyBtn.isSelected()) {
                buyField.setEchoChar((char) 0);
                showBuyBtn.setText("Hide");
            } else {
                buyField.setEchoChar('•');
                showBuyBtn.setText("Show");
            }
        });

        JPanel buyPanel = new JPanel(new BorderLayout(4, 0));
        buyPanel.add(buyField, BorderLayout.CENTER);
        buyPanel.add(showBuyBtn, BorderLayout.EAST);

        minSellField = new JTextField(5);
        maxSellField = new JTextField(5);
        JPanel rangePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        rangePanel.add(minSellField);
        rangePanel.add(new JLabel(" - "));
        rangePanel.add(maxSellField);

        rangeHintLabel = new JLabel("Status: New Product");
        rangeHintLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        rangeHintLabel.setForeground(new Color(100, 100, 100));

        sellField = new JTextField(12);
        qtyField = new JTextField(12);
        selectedMemoLabel = new JLabel("No image selected");
        selectedMemoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));

        nameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
            public void removeUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
            public void changedUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
        });

        JButton uploadBtn = new JButton("Upload/Change Memo");
        JButton addBtn = new JButton("Add Record");
        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);

        JButton updateBtn = new JButton("Update Record");
        updateBtn.setBackground(new Color(255, 193, 7));
        updateBtn.setForeground(Color.BLACK);

        JButton deleteBtn = new JButton("Delete Record");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);

        addFormRow(formPanel, gbc, 0, "Product Name:", nameField);
        addFormRow(formPanel, gbc, 1, "Actual Buy Price (TK):", buyPanel);
        addFormRow(formPanel, gbc, 2, "Target Range (Min-Max):", rangePanel);
        addFormRow(formPanel, gbc, 3, "Catalog Info:", rangeHintLabel);
        addFormRow(formPanel, gbc, 4, "Selling Price (TK):", sellField);
        addFormRow(formPanel, gbc, 5, "Quantity:", qtyField);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(uploadBtn, gbc);
        gbc.gridx = 1;
        formPanel.add(selectedMemoLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        formPanel.add(addBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 1;
        formPanel.add(updateBtn, gbc);
        gbc.gridx = 1;
        formPanel.add(deleteBtn, gbc);

        add(formPanel, BorderLayout.WEST);

        // ---------------- ৩. টেবিল প্যানেল ----------------
        String[] columns = {"Date", "Product", "Buy (TK)", "Sell (TK)", "Qty", "Profit/Loss (TK)", "Memo Path"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);

        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    try {
                        double val = Double.parseDouble(value.toString());
                        if (val > 0) {
                            c.setBackground(new Color(40, 167, 69));
                            c.setForeground(Color.WHITE);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                        } else if (val < 0) {
                            c.setBackground(new Color(220, 53, 69));
                            c.setForeground(Color.WHITE);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                        } else {
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                        }
                    } catch (NumberFormatException e) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                return c;
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedRowIndex = table.getSelectedRow();
                int col = table.getSelectedColumn();

                if (selectedRowIndex != -1) {
                    Transaction t = currentTransactionList.get(selectedRowIndex);
                    nameField.setText(t.getProductName());
                    buyField.setText(String.valueOf(t.getBuyingPrice()));
                    sellField.setText(String.valueOf(t.getSellingPrice()));
                    qtyField.setText(String.valueOf(t.getQuantity()));
                    selectedMemoLabel.setText(t.getMemoImagePath().equals("No Memo") ? "No Memo" : "Existing Memo Loaded");

                    if (col == 6) {
                        String memoPath = t.getMemoImagePath();
                        if (!memoPath.equals("No Memo")) {
                            File imgFile = new File(memoPath);
                            if (imgFile.exists()) {
                                ImageIcon icon = new ImageIcon(memoPath);
                                Image img = icon.getImage().getScaledInstance(450, 550, Image.SCALE_SMOOTH);
                                JOptionPane.showMessageDialog(null, 
                                        new JLabel(new ImageIcon(img)), 
                                        "Saved Memo View - " + t.getProductName(), 
                                        JOptionPane.PLAIN_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(null, "Photo not found!", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------------- ৪. বটম অ্যাকশন প্যানেল ----------------
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));

        JButton historyBtn = new JButton("View Action History Log");
        historyBtn.setBackground(new Color(108, 117, 125));
        historyBtn.setForeground(Color.WHITE);

        JButton exportPdfBtn = new JButton("Download Monthly PDF Report");
        exportPdfBtn.setBackground(new Color(0, 123, 255));
        exportPdfBtn.setForeground(Color.WHITE);

        bottomPanel.add(historyBtn);
        bottomPanel.add(exportPdfBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        uploadBtn.addActionListener(e -> selectMemoImage());
        addBtn.addActionListener(e -> handleAddTransaction());
        updateBtn.addActionListener(e -> handleUpdateTransaction());
        deleteBtn.addActionListener(e -> handleDeleteTransaction());
        historyBtn.addActionListener(e -> showHistoryLog());

        exportPdfBtn.addActionListener(e -> {
            try {
                String company = (String) companyDropdown.getSelectedItem();
                String filePath = DataManager.generateMonthlyReport(company);
                
                JOptionPane.showMessageDialog(this, 
                        "Report generated successfully!\nFile location: " + filePath, 
                        "Report Downloaded", 
                        JOptionPane.INFORMATION_MESSAGE);
                        
            } catch (InvalidTransactionException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Warning", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to generate report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadCompanyData();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(labelText), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void checkCatalogAndAutoFill() {
        String inputName = nameField.getText().trim().toLowerCase();
        if (productCatalog != null && productCatalog.containsKey(inputName)) {
            DataManager.ProductInfo info = productCatalog.get(inputName);
            buyField.setText(String.valueOf(info.buyPrice));
            minSellField.setText(String.valueOf(info.minSellPrice));
            maxSellField.setText(String.valueOf(info.maxSellPrice));
            rangeHintLabel.setText("Catalog Loaded (Range: " + info.minSellPrice + "-" + info.maxSellPrice + " TK)");
            rangeHintLabel.setForeground(new Color(0, 128, 0));
        } else {
            rangeHintLabel.setText("Status: New Product");
            rangeHintLabel.setForeground(new Color(100, 100, 100));
        }
    }

    private void selectMemoImage() {
        JFileChooser chooser = new JFileChooser();
        javax.swing.filechooser.FileNameExtensionFilter filter = 
            new javax.swing.filechooser.FileNameExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg");
        chooser.setFileFilter(filter);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedMemoFile = chooser.getSelectedFile();
            selectedMemoLabel.setText(selectedMemoFile.getName());

            try {
                ImageIcon icon = new ImageIcon(selectedMemoFile.getAbsolutePath());
                Image img = icon.getImage().getScaledInstance(400, 500, Image.SCALE_SMOOTH);
                JOptionPane.showMessageDialog(this, 
                        new JLabel(new ImageIcon(img)), 
                        "Selected Memo Preview: " + selectedMemoFile.getName(), 
                        JOptionPane.PLAIN_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to display image preview!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAddTransaction() {
        try {
            String company = (String) companyDropdown.getSelectedItem();
            String name = nameField.getText().trim();
            String buyText = new String(buyField.getPassword()).trim();
            String minSellText = minSellField.getText().trim();
            String maxSellText = maxSellField.getText().trim();
            String sellText = sellField.getText().trim();
            String qtyText = qtyField.getText().trim();

            if (name.isEmpty() || buyText.isEmpty() || sellText.isEmpty() || qtyText.isEmpty()) {
                throw new InvalidTransactionException("Please fill in all required fields!");
            }

            double buy = Double.parseDouble(buyText);
            double minSell = minSellText.isEmpty() ? buy : Double.parseDouble(minSellText);
            double maxSell = maxSellText.isEmpty() ? minSell : Double.parseDouble(maxSellText);
            double sell = Double.parseDouble(sellText);
            int qty = Integer.parseInt(qtyText);

            if (buy <= 0 || sell <= 0 || qty <= 0) {
                throw new InvalidTransactionException("Price and quantity must be greater than 0!");
            }

            if (sell < minSell || sell < buy) {
                JOptionPane.showMessageDialog(this, "Warning: Selling price is below the minimum range/buying price (Loss Deal)!", "Loss Warning", JOptionPane.WARNING_MESSAGE);
            }

            String memoPath = "No Memo";
            if (selectedMemoFile != null) {
                memoPath = DataManager.copyMemoImage(company, selectedMemoFile);
            }

            String date = LocalDate.now().toString();
            Transaction t = new Transaction(date, name, buy, sell, qty, memoPath);

            // 🟢 ৬ষ্ঠ প্যারামিটার '0' যোগ করে এরর ফিক্স করা হলো
            DataManager.saveTransaction(company, t);
            DataManager.saveProductCatalog(company, name, buy, minSell, maxSell, 0);

            JOptionPane.showMessageDialog(this, "Record added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCompanyData();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and quantity!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidTransactionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateTransaction() {
        if (selectedRowIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record from the table to edit!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String company = (String) companyDropdown.getSelectedItem();
            Transaction oldTrans = currentTransactionList.get(selectedRowIndex);

            String name = nameField.getText().trim();
            double buy = Double.parseDouble(new String(buyField.getPassword()).trim());
            double minSell = minSellField.getText().trim().isEmpty() ? buy : Double.parseDouble(minSellField.getText().trim());
            double maxSell = maxSellField.getText().trim().isEmpty() ? minSell : Double.parseDouble(maxSellField.getText().trim());
            double sell = Double.parseDouble(sellField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());

            String memoPath = oldTrans.getMemoImagePath();
            if (selectedMemoFile != null) {
                memoPath = DataManager.copyMemoImage(company, selectedMemoFile);
            }

            Transaction updatedTrans = new Transaction(oldTrans.getDate(), name, buy, sell, qty, memoPath);
            currentTransactionList.set(selectedRowIndex, updatedTrans);

            DataManager.updateAllTransactions(company, currentTransactionList);
            // 🟢 ৬ষ্ঠ প্যারামিটার '0' যোগ করে এরর ফিক্স করা হলো
            DataManager.saveProductCatalog(company, name, buy, minSell, maxSell, 0);
            DataManager.logActivity(company, "EDITED Product: " + oldTrans.getProductName() + " -> Updated to: " + name);

            JOptionPane.showMessageDialog(this, "Record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCompanyData();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteTransaction() {
        if (selectedRowIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record from the table to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String company = (String) companyDropdown.getSelectedItem();
                Transaction removed = currentTransactionList.remove(selectedRowIndex);

                DataManager.updateAllTransactions(company, currentTransactionList);
                DataManager.logActivity(company, "DELETED Product: " + removed.getProductName() + " | Buy: " + removed.getBuyingPrice() + " TK");

                JOptionPane.showMessageDialog(this, "Record deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadCompanyData();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showHistoryLog() {
        try {
            String company = (String) companyDropdown.getSelectedItem();
            String logText = DataManager.loadActivityHistory(company);

            JTextArea textArea = new JTextArea(20, 50);
            textArea.setText(logText);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(this, scrollPane, "Activity & History Logs - " + company, JOptionPane.PLAIN_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load history: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCompanyData() {
        tableModel.setRowCount(0);
        String company = (String) companyDropdown.getSelectedItem();

        try {
            currentTransactionList = DataManager.loadTransactions(company);
            productCatalog = DataManager.loadProductCatalog(company);

            for (Transaction t : currentTransactionList) {
                tableModel.addRow(new Object[]{
                        t.getDate(),
                        t.getProductName(),
                        t.getBuyingPrice(),
                        t.getSellingPrice(),
                        t.getQuantity(),
                        t.getProfitOrLoss(),
                        t.getMemoImagePath()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        buyField.setText("");
        minSellField.setText("");
        maxSellField.setText("");
        sellField.setText("");
        qtyField.setText("");
        selectedMemoFile = null;
        selectedRowIndex = -1;
        selectedMemoLabel.setText("No image selected");
        showBuyBtn.setSelected(false);
        buyField.setEchoChar('•');
        showBuyBtn.setText("Show");
        rangeHintLabel.setText("Status: New Product");
        rangeHintLabel.setForeground(new Color(100, 100, 100));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BizVaultUI().setVisible(true));
    }
}