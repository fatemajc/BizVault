import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class ProductCatalogPanel extends JPanel {

    private JTextField nameField, minSellField, maxSellField, stockField;
    private JPasswordField buyField;
    private JToggleButton showBuyBtn;
    private JTable table;
    private DefaultTableModel tableModel;
    private String currentCompany;

   public ProductCatalogPanel(String companyName) {
        this.currentCompany = companyName;
        
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 🟢 প্যানেল স্ক্রিনে আসার সাথে সাথেই অটো স্টক রিলোড হবে (একবার রাখাই যথেষ্ট)
        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                loadCatalogData();
            }
            @Override public void ancestorRemoved(AncestorEvent event) {}
            @Override public void ancestorMoved(AncestorEvent event) {}
        });

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)), "Add / Manage Product Catalog"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(14);

        buyField = new JPasswordField(10);
        buyField.setEchoChar('•');

        showBuyBtn = new JToggleButton("Show");
        showBuyBtn.setPreferredSize(new Dimension(60, 24));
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

        JPanel buyPanel = new JPanel(new BorderLayout(5, 0));
        buyPanel.setBackground(Color.WHITE);
        buyPanel.add(buyField, BorderLayout.CENTER);
        buyPanel.add(showBuyBtn, BorderLayout.EAST);

        minSellField = new JTextField(6);
        maxSellField = new JTextField(6);

        JPanel rangePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rangePanel.setBackground(Color.WHITE);
        rangePanel.add(minSellField);
        rangePanel.add(new JLabel(" to "));
        rangePanel.add(maxSellField);

        stockField = new JTextField(14);

        JButton saveBtn = new JButton("Save to Catalog");
        saveBtn.setBackground(new Color(16, 185, 129));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> saveProductToCatalog());

        addFormRow(formPanel, gbc, 0, "Product Name:", nameField);
        addFormRow(formPanel, gbc, 1, "Actual Buy Price (TK):", buyPanel);
        addFormRow(formPanel, gbc, 2, "Selling Range (Min-Max TK):", rangePanel);
        addFormRow(formPanel, gbc, 3, "Initial Stock Quantity:", stockField);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(saveBtn, gbc);

        add(formPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(Color.WHITE);

        String[] columns = {"Product Name", "Buy Price (TK)", "Min Sell (TK)", "Max Sell (TK)", "Available Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Saved Catalog Products"));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        // 🟢 রিফ্রেশ বাটন
        JButton refreshBtn = new JButton("🔄 Refresh Stock Table");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        refreshBtn.addActionListener(e -> loadCatalogData());
        rightPanel.add(refreshBtn, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);
        loadCatalogData();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void saveProductToCatalog() {
        try {
            String name = nameField.getText().trim();
            String buyText = new String(buyField.getPassword()).trim();
            String minText = minSellField.getText().trim();
            String maxText = maxSellField.getText().trim();
            String stockText = stockField.getText().trim();

            if (name.isEmpty() || buyText.isEmpty() || minText.isEmpty() || maxText.isEmpty() || stockText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields including stock quantity!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double buy = Double.parseDouble(buyText);
            double minSell = Double.parseDouble(minText);
            double maxSell = Double.parseDouble(maxText);
            int stock = Integer.parseInt(stockText);

            if (buy <= 0 || minSell <= 0 || maxSell <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Valid positive values required!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DataManager.saveProductCatalog(currentCompany, name, buy, minSell, maxSell, stock);
            
            JOptionPane.showMessageDialog(this, "Product added to catalog successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadCatalogData();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadCatalogData() {
        tableModel.setRowCount(0);
        try {
            Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);
            for (DataManager.ProductInfo info : catalog.values()) {
                tableModel.addRow(new Object[]{info.productName, info.buyPrice, info.minSellPrice, info.maxSellPrice, info.stockQuantity});
            }
        } catch (Exception e) {
            System.err.println("Failed to load catalog data: " + e.getMessage());
        }
    }

    public void setCompany(String companyName) {
        this.currentCompany = companyName;
        loadCatalogData();
    }

    private void clearFields() {
        nameField.setText("");
        buyField.setText("");
        minSellField.setText("");
        maxSellField.setText("");
        stockField.setText("");
        showBuyBtn.setSelected(false);
        buyField.setEchoChar('•');
        showBuyBtn.setText("Show");
    }
}