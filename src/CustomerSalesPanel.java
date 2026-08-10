import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomerSalesPanel extends JPanel {

    private JTextField custNameField, custPhoneField;
    private JComboBox<String> paymentStatusBox; // 🟢 Paid / Due সিলেক্ট করার জন্য
    private JTextField prodNameField, sellField, qtyField;
    private JPasswordField buyField;
    private JToggleButton showBuyBtn;
    private JLabel rangeHintLabel;

    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel cartTotalLabel;

    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    private String currentCompany;
    private List<CartItem> cartList = new ArrayList<>();

    private static class CartItem {
        String productName;
        double buyPrice;
        double minSellPrice;
        double sellPrice;
        int quantity;

        public CartItem(String productName, double buyPrice, double minSellPrice, double sellPrice, int quantity) {
            this.productName = productName;
            this.buyPrice = buyPrice;
            this.minSellPrice = minSellPrice;
            this.sellPrice = sellPrice;
            this.quantity = quantity;
        }

        public double getTotalPrice() { return sellPrice * quantity; }
        
        public double getProfitOrLoss() { 
            double baseCost = (minSellPrice > 0) ? minSellPrice : buyPrice;
            return (sellPrice - baseCost) * quantity; 
        }
        
        public boolean isBelowRange() { return minSellPrice > 0 && sellPrice < minSellPrice; }
    }

    public CustomerSalesPanel(String companyName) {
        this.currentCompany = companyName;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) { refreshData(); }
            @Override public void ancestorRemoved(AncestorEvent event) {}
            @Override public void ancestorMoved(AncestorEvent event) {}
        });

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Color.WHITE);

        // ------------------ Customer Details & Payment Status ------------------
        JPanel custPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        custPanel.setBackground(Color.WHITE);
        custPanel.setBorder(BorderFactory.createTitledBorder("Customer & Order Details"));

        custNameField = new JTextField(12);
        custPhoneField = new JTextField(11);
        paymentStatusBox = new JComboBox<>(new String[]{"PAID", "DUE"});
        paymentStatusBox.setFont(new Font("SansSerif", Font.BOLD, 12));

        custPanel.add(new JLabel("Customer Name:"));
        custPanel.add(custNameField);
        custPanel.add(new JLabel("Phone:"));
        custPanel.add(custPhoneField);
        custPanel.add(new JLabel("Payment Status:"));
        custPanel.add(paymentStatusBox);

        topPanel.add(custPanel, BorderLayout.NORTH);

        // ------------------ Form Panel ------------------
        JPanel itemFormPanel = new JPanel(new GridBagLayout());
        itemFormPanel.setBackground(Color.WHITE);
        itemFormPanel.setBorder(BorderFactory.createTitledBorder("Add Item to Customer Cart"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        prodNameField = new JTextField(12);

        buyField = new JPasswordField(8);
        buyField.setEchoChar('•');
        buyField.setEditable(false);

        showBuyBtn = new JToggleButton("Show");
        showBuyBtn.setPreferredSize(new Dimension(55, 22));
        showBuyBtn.setFont(new Font("SansSerif", Font.PLAIN, 10));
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
        buyPanel.setBackground(Color.WHITE);
        buyPanel.add(buyField, BorderLayout.CENTER);
        buyPanel.add(showBuyBtn, BorderLayout.EAST);

        rangeHintLabel = new JLabel("Catalog Status: N/A");
        rangeHintLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        rangeHintLabel.setForeground(new Color(100, 116, 139));

        sellField = new JTextField(8);
        qtyField = new JTextField(6);

        JButton addToCartBtn = new JButton("+ Add to Cart");
        addToCartBtn.setBackground(new Color(0, 122, 255));
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        addToCartBtn.addActionListener(e -> addItemToCart());

        prodNameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
            public void removeUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
            public void changedUpdate(DocumentEvent e) { checkCatalogAndAutoFill(); }
        });

        addFormRow(itemFormPanel, gbc, 0, "Product Name:", prodNameField);
        addFormRow(itemFormPanel, gbc, 1, "Buy Price (TK):", buyPanel);
        addFormRow(itemFormPanel, gbc, 2, "Catalog Status:", rangeHintLabel);
        addFormRow(itemFormPanel, gbc, 3, "Sell Price (TK):", sellField);
        addFormRow(itemFormPanel, gbc, 4, "Quantity:", qtyField);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        itemFormPanel.add(addToCartBtn, gbc);

        topPanel.add(itemFormPanel, BorderLayout.WEST);

        // ------------------ Cart Table Panel ------------------
        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBackground(Color.WHITE);
        cartPanel.setBorder(BorderFactory.createTitledBorder("Current Order Cart (Items)"));

        String[] cartColumns = {"Product Name", "Sell Price", "Qty", "Total (TK)", "Profit/Loss"};
        cartTableModel = new DefaultTableModel(cartColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(26);

        DefaultTableCellRenderer cartLossRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (row < cartList.size()) {
                    CartItem item = cartList.get(row);
                    if (item.isBelowRange()) {
                        c.setBackground(new Color(239, 68, 68));
                        c.setForeground(Color.WHITE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (item.getProfitOrLoss() >= 0) {
                        c.setBackground(new Color(34, 197, 94));
                        c.setForeground(Color.WHITE);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        };

        cartTable.getColumnModel().getColumn(4).setCellRenderer(cartLossRenderer);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartPanel.add(cartScroll, BorderLayout.CENTER);

        JPanel cartBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        cartBottom.setBackground(Color.WHITE);

        cartTotalLabel = new JLabel("Total Amount: 0.00 TK");
        cartTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        cartTotalLabel.setForeground(new Color(16, 185, 129));

        JButton completeSaleBtn = new JButton("Complete & Record Order");
        completeSaleBtn.setBackground(new Color(16, 185, 129));
        completeSaleBtn.setForeground(Color.WHITE);
        completeSaleBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        completeSaleBtn.addActionListener(e -> completeOrderSale());

        cartBottom.add(cartTotalLabel);
        cartBottom.add(completeSaleBtn);
        cartPanel.add(cartBottom, BorderLayout.SOUTH);
        topPanel.add(cartPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ------------------ Ledger History ------------------
        String[] historyColumns = {"Date", "Customer Name", "Phone", "Product", "Qty", "Sell Price", "Profit/Loss (TK)"};
        historyTableModel = new DefaultTableModel(historyColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        historyTable = new JTable(historyTableModel);
        historyTable.setRowHeight(26);

        historyTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    try {
                        double val = Double.parseDouble(value.toString());
                        if (val < 0) {
                            c.setBackground(new Color(239, 68, 68));
                            c.setForeground(Color.WHITE);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                        } else if (val > 0) {
                            c.setBackground(new Color(34, 197, 94));
                            c.setForeground(Color.WHITE);
                            c.setFont(c.getFont().deriveFont(Font.BOLD));
                        } else {
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                        }
                    } catch (Exception e) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Sales Ledger History"));

        add(historyScroll, BorderLayout.CENTER);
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

    private void checkCatalogAndAutoFill() {
        String pName = prodNameField.getText().trim().toLowerCase();
        if (pName.isEmpty()) {
            buyField.setText("");
            rangeHintLabel.setText("Catalog Status: N/A");
            rangeHintLabel.setForeground(new Color(100, 116, 139));
            return;
        }

        try {
            Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);
            if (catalog.containsKey(pName)) {
                DataManager.ProductInfo info = catalog.get(pName);
                buyField.setText(String.valueOf(info.buyPrice));
                rangeHintLabel.setText("Stock: " + info.stockQuantity + " pcs | Min Price: " + info.minSellPrice + " TK");
                rangeHintLabel.setForeground(new Color(16, 185, 129));
            } else {
                buyField.setText("");
                rangeHintLabel.setText("Not in Catalog!");
                rangeHintLabel.setForeground(new Color(239, 68, 68));
            }
        } catch (Exception e) {
            System.err.println("Catalog load failed: " + e.getMessage());
        }
    }

    private void addItemToCart() {
        try {
            String rawPName = prodNameField.getText().trim();
            String pNameLower = rawPName.toLowerCase();
            String sellText = sellField.getText().trim();
            String qtyText = qtyField.getText().trim();

            if (rawPName.isEmpty() || sellText.isEmpty() || qtyText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all product sale fields!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);
            double buy = 0.0;
            double minSell = 0.0;
            int availableStock = 0;

            if (catalog.containsKey(pNameLower)) {
                DataManager.ProductInfo info = catalog.get(pNameLower);
                buy = info.buyPrice;
                minSell = info.minSellPrice;
                availableStock = info.stockQuantity;
            } else {
                String buyText = new String(buyField.getPassword()).trim();
                if (!buyText.isEmpty()) buy = Double.parseDouble(buyText);
            }

            double sell = Double.parseDouble(sellText);
            int qty = Integer.parseInt(qtyText);

            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int totalInCart = 0;
            for (CartItem item : cartList) {
                if (item.productName.equalsIgnoreCase(rawPName)) {
                    totalInCart += item.quantity;
                }
            }

            if (catalog.containsKey(pNameLower) && (qty + totalInCart) > availableStock) {
                JOptionPane.showMessageDialog(this, "Insufficient Stock! Available stock: " + (availableStock - totalInCart) + " pcs", "Stock Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (minSell > 0 && sell < minSell) {
                JOptionPane.showMessageDialog(this, 
                        "⚠️ BELOW RANGE WARNING!\nSelling Price (" + sell + " TK) is lower than Minimum Range Price (" + minSell + " TK)!", 
                        "Below Range Alert", 
                        JOptionPane.WARNING_MESSAGE);
            }

            CartItem item = new CartItem(rawPName, buy, minSell, sell, qty);
            cartList.add(item);

            cartTableModel.addRow(new Object[]{item.productName, item.sellPrice, item.quantity, item.getTotalPrice(), item.getProfitOrLoss()});

            updateCartTotal();
            clearProductInput();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error processing item: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCartTotal() {
        double total = 0;
        for (CartItem item : cartList) total += item.getTotalPrice();
        cartTotalLabel.setText("Total Amount: " + total + " TK");
    }

    private void completeOrderSale() {
        String cName = custNameField.getText().trim();
        String cPhone = custPhoneField.getText().trim();
        String payStatus = (String) paymentStatusBox.getSelectedItem();

        if (cName.isEmpty() || cPhone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Customer Name and Phone Number!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cartList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty! Add products to cart first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String date = LocalDate.now().toString();
            double grandTotal = 0;

            for (CartItem item : cartList) {
                grandTotal += item.getTotalPrice();

                String fullProdName = item.productName + " (Cust: " + cName + " - " + cPhone + ")";
                
                // 🟢 ট্রানজ্যাকশন অবজেক্ট তৈরি
                Transaction t = new Transaction(date, fullProdName, item.buyPrice, item.sellPrice, item.quantity, payStatus);
                
                // 🟢 আবশ্যিক: এই লাইনটি মুছে গিয়েছিল, তাই নতুন রেকর্ড সেভ হচ্ছিল না!
                DataManager.saveTransaction(currentCompany, t);

                Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);
                String searchKey = item.productName.trim().toLowerCase();

                if (catalog.containsKey(searchKey)) {
                    DataManager.ProductInfo info = catalog.get(searchKey);
                    int updatedStock = Math.max(0, info.stockQuantity - item.quantity);

                    DataManager.saveProductCatalog(currentCompany, info.productName, info.buyPrice, info.minSellPrice, info.maxSellPrice, updatedStock);
                }
            }

            // 🟢 ব্যাকগ্রাউন্ডে ওয়াটারমার্কসহ নতুন ইনভয়েস দেখাবে
            showAutoGeneratedBill(cName, cPhone, new ArrayList<>(cartList), grandTotal, payStatus);

            cartList.clear();
            cartTableModel.setRowCount(0);
            custNameField.setText("");
            custPhoneField.setText("");
            paymentStatusBox.setSelectedIndex(0);
            clearProductInput();
            cartTotalLabel.setText("Total Amount: 0.00 TK");

            refreshData();
        }
        catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving order: " + ex.toString(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🟢 ব্যাকগ্রাউন্ডে ওয়াটারমার্কসহ ইনভয়েস জেনারেটর মেথড
    private void showAutoGeneratedBill(String customerName, String customerPhone, List<CartItem> items, double totalAmount, String status) {
        StringBuilder bill = new StringBuilder();

        bill.append("=========================================================================\n");
        bill.append("                       ").append(currentCompany.toUpperCase()).append("\n");
        bill.append("                     OFFICIAL SALES RECEIPT / INVOICE                   \n");
        bill.append("=========================================================================\n");
        bill.append(String.format("DATE    : %-25s  STATUS : [ %s ]\n", LocalDate.now(), status.toUpperCase()));
        bill.append(String.format("BILL TO : %-25s  PHONE  : %s\n", customerName, customerPhone));
        bill.append("-------------------------------------------------------------------------\n");
        bill.append(String.format("%-28s | %-8s | %-12s | %-12s\n", "DESCRIPTION / ITEM", "QTY", "PRICE (TK)", "AMOUNT (TK)"));
        bill.append("-------------------------------------------------------------------------\n");

        for (CartItem item : items) {
            bill.append(String.format("%-28s | %-8d | %-12.2f | %-12.2f\n",
                    item.productName, item.quantity, item.sellPrice, item.getTotalPrice()));
        }

        bill.append("-------------------------------------------------------------------------\n");
        bill.append(String.format("%55s : %10.2f TK\n", "SUBTOTAL", totalAmount));
        bill.append(String.format("%55s : %10.2f TK\n", "TOTAL PAYABLE", totalAmount));
        bill.append(String.format("%55s : %s\n", "PAYMENT STATUS", status.toUpperCase()));
        bill.append("=========================================================================\n");
        bill.append("                  Thank You For Your Business!                           \n");
        bill.append("=========================================================================\n");

        // 🟢 বড় ডায়াগনাল ওয়াটারমার্ক রেন্ডারিং
        JTextArea textArea = new JTextArea(22, 58) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if ("DUE".equalsIgnoreCase(status)) {
                    g2d.setColor(new Color(239, 68, 68, 50)); // হালকা লাল
                } else {
                    g2d.setColor(new Color(100, 116, 139, 50)); // হালকা গ্রে
                }

                g2d.setFont(new Font("SansSerif", Font.BOLD, 85));
                g2d.rotate(Math.toRadians(-30), getWidth() / 2.0, getHeight() / 2.0);

                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(status.toUpperCase());
                int textHeight = fm.getAscent();

                int x = (getWidth() - textWidth) / 2;
                int y = (getHeight() + textHeight) / 2;

                g2d.drawString(status.toUpperCase(), x, y);
                g2d.dispose();
            }
        };

        textArea.setText(bill.toString());
        textArea.setFont(new Font("Monospaced", Font.BOLD, 12));
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);

        Object[] options = {"🖨️ Print Receipt", "Close"};
        int choice = JOptionPane.showOptionDialog(
                this,
                scrollPane,
                "Invoice Receipt - " + customerName + " (" + status + ")",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            try {
                boolean complete = textArea.print();
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Invoice printed successfully!", "Print Complete", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void setCompany(String companyName) {
        this.currentCompany = companyName;
        refreshData();
    }

    public void refreshData() {
        historyTableModel.setRowCount(0);
        try {
            if (currentCompany == null || currentCompany.isEmpty()) return;

            List<Transaction> historyList = DataManager.loadTransactions(currentCompany);
            Map<String, DataManager.ProductInfo> catalog = DataManager.loadProductCatalog(currentCompany);

            for (Transaction t : historyList) {
                String rawName = t.getProductName();
                String pName = rawName;
                String cName = "N/A";
                String cPhone = "N/A";

                if (rawName.contains("(Cust:")) {
                    int custIndex = rawName.indexOf("(Cust:");
                    pName = rawName.substring(0, custIndex).trim();
                    
                    String custInfo = rawName.substring(custIndex + 6, rawName.length() - 1).trim();
                    String[] parts = custInfo.split("-", 2);
                    
                    if (parts.length >= 1) cName = parts[0].trim();
                    if (parts.length >= 2) cPhone = parts[1].trim();
                }

                double baseCost = t.getSellingPrice();
                String searchKey = pName.toLowerCase();
                if (catalog.containsKey(searchKey) && catalog.get(searchKey).minSellPrice > 0) {
                    baseCost = catalog.get(searchKey).minSellPrice;
                }

                double calculatedProfitOrLoss = (t.getSellingPrice() - baseCost) * t.getQuantity();

                historyTableModel.addRow(new Object[]{
                        t.getDate(), cName, cPhone, pName, t.getQuantity(), t.getSellingPrice(), calculatedProfitOrLoss
                });
            }
        } catch (Exception e) {
            System.err.println("Failed to refresh sales data: " + e.getMessage());
        }
    }

    private void clearProductInput() {
        prodNameField.setText("");
        buyField.setText("");
        sellField.setText("");
        qtyField.setText("");
        showBuyBtn.setSelected(false);
        buyField.setEchoChar('•');
        showBuyBtn.setText("Show");
    }
}