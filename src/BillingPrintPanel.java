import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillingPrintPanel extends JPanel {

    private String currentCompany;
    private JTextField searchField;
    private JTable searchTable;
    private DefaultTableModel searchTableModel;
    private JTextArea invoicePreviewArea;
    private List<Transaction> allTransactions = new ArrayList<>();
    private String currentInvoiceStatus = "PAID"; // 🟢 কারেন্ট সিলেক্টেড স্ট্যাটাস রাখার জন্য

    public BillingPrintPanel(String companyName) {
        this.currentCompany = companyName;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override
            public void ancestorAdded(javax.swing.event.AncestorEvent event) { loadAllData(); }
            @Override public void ancestorRemoved(javax.swing.event.AncestorEvent event) {}
            @Override public void ancestorMoved(javax.swing.event.AncestorEvent event) {}
        });

        // ------------------ Top Panel: Search Bar ------------------
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Customer Invoice"));

        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search (Phone / Name)");
        searchBtn.setBackground(new Color(0, 122, 255));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.addActionListener(e -> performSearch());

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> loadAllData());

        searchPanel.add(new JLabel("Customer Phone/Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        add(searchPanel, BorderLayout.NORTH);

        // ------------------ Center Split Panel ------------------
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Left Side: Transaction List Table (Status কলাম সহ)
        String[] columns = {"Date", "Customer Name", "Phone", "Product", "Qty", "Sell Price", "Status"};
        searchTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        searchTable = new JTable(searchTableModel);
        searchTable.setRowHeight(24);
        searchTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                generateSelectedInvoice();
            }
        });

        JScrollPane tableScroll = new JScrollPane(searchTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Sales Records"));
        splitPane.setLeftComponent(tableScroll);

        // Right Side: Invoice Preview & Print Section
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createTitledBorder("Invoice Preview"));

        // 🟢 বড় ডায়াগনাল ওয়াটারমার্ক সহ JTextArea
        invoicePreviewArea = new JTextArea() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().trim().isEmpty()) return;

                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if ("DUE".equalsIgnoreCase(currentInvoiceStatus)) {
                    g2d.setColor(new Color(239, 68, 68, 45)); // হালকা লাল
                } else {
                    g2d.setColor(new Color(100, 116, 139, 45)); // হালকা গ্রে
                }

                g2d.setFont(new Font("SansSerif", Font.BOLD, 75));
                g2d.rotate(Math.toRadians(-30), getWidth() / 2.0, getHeight() / 2.0);

                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(currentInvoiceStatus.toUpperCase());
                int textHeight = fm.getAscent();

                int x = (getWidth() - textWidth) / 2;
                int y = (getHeight() + textHeight) / 2;

                g2d.drawString(currentInvoiceStatus.toUpperCase(), x, y);
                g2d.dispose();
            }
        };

        invoicePreviewArea.setFont(new Font("Monospaced", Font.BOLD, 12));
        invoicePreviewArea.setEditable(false);
        JScrollPane previewScroll = new JScrollPane(invoicePreviewArea);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.WHITE);

        JButton printBtn = new JButton("🖨️ Print Invoice");
        printBtn.setBackground(new Color(16, 185, 129));
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        printBtn.addActionListener(e -> printInvoice());

        actionPanel.add(printBtn);

        rightPanel.add(previewScroll, BorderLayout.CENTER);
        rightPanel.add(actionPanel, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        loadAllData();
    }

    public void setCompany(String companyName) {
        this.currentCompany = companyName;
        loadAllData();
    }

    private void loadAllData() {
        searchTableModel.setRowCount(0);
        invoicePreviewArea.setText("");
        searchField.setText("");
        allTransactions.clear();

        try {
            if (currentCompany == null || currentCompany.isEmpty()) return;
            allTransactions = DataManager.loadTransactions(currentCompany);

            for (Transaction t : allTransactions) {
                String rawName = t.getProductName();
                String pName = rawName;
                String cName = "N/A";
                String cPhone = "N/A";
                String status = "PAID"; // ডিফল্ট

                if (rawName.contains("(Cust:")) {
                    int custIndex = rawName.indexOf("(Cust:");
                    pName = rawName.substring(0, custIndex).trim();

                    String custInfo = rawName.substring(custIndex + 6, rawName.length() - 1).trim();
                    String[] parts = custInfo.split("-", 2);

                    if (parts.length >= 1) cName = parts[0].trim();
                    if (parts.length >= 2) cPhone = parts[1].trim();
                }

                // নোট বা পেমেন্ট মুড চেক
               if (t.getMemoImagePath() != null) {
    String savedStatus = t.getMemoImagePath().trim().toUpperCase();
    if (savedStatus.contains("DUE")) {
        status = "DUE";
    }
}
                searchTableModel.addRow(new Object[]{
                        t.getDate(), cName, cPhone, pName, t.getQuantity(), t.getSellingPrice(), status
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading billing data: " + e.getMessage());
        }
    }

    private void performSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadAllData();
            return;
        }

        searchTableModel.setRowCount(0);
        for (Transaction t : allTransactions) {
            String rawName = t.getProductName().toLowerCase();
            if (rawName.contains(query)) {
                String pName = t.getProductName();
                String cName = "N/A";
                String cPhone = "N/A";
                String status = "PAID";

                if (pName.contains("(Cust:")) {
                    int custIndex = pName.indexOf("(Cust:");
                    String custInfo = pName.substring(custIndex + 6, pName.length() - 1).trim();
                    pName = pName.substring(0, custIndex).trim();
                    String[] parts = custInfo.split("-", 2);
                    if (parts.length >= 1) cName = parts[0].trim();
                    if (parts.length >= 2) cPhone = parts[1].trim();
                }

                if (t.getMemoImagePath() != null && t.getMemoImagePath().toUpperCase().contains("DUE")) {
                    status = "DUE";
                }

                searchTableModel.addRow(new Object[]{
                        t.getDate(), cName, cPhone, pName, t.getQuantity(), t.getSellingPrice(), status
                });
            }
        }
    }

    private void generateSelectedInvoice() {
        int selectedRow = searchTable.getSelectedRow();
        if (selectedRow == -1) return;

        String date = searchTableModel.getValueAt(selectedRow, 0).toString();
        String cName = searchTableModel.getValueAt(selectedRow, 1).toString();
        String cPhone = searchTableModel.getValueAt(selectedRow, 2).toString();
        String pName = searchTableModel.getValueAt(selectedRow, 3).toString();
        int qty = Integer.parseInt(searchTableModel.getValueAt(selectedRow, 4).toString());
        double price = Double.parseDouble(searchTableModel.getValueAt(selectedRow, 5).toString());
        String status = searchTableModel.getValueAt(selectedRow, 6).toString();
        double total = qty * price;

        this.currentInvoiceStatus = status; // 🟢 ওয়াটারমার্কের জন্য স্ট্যাটাস আপডেট

        StringBuilder bill = new StringBuilder();
        bill.append("=========================================================================\n");
        bill.append("                       ").append(currentCompany.toUpperCase()).append("\n");
        bill.append("                     OFFICIAL SALES RECEIPT / INVOICE                   \n");
        bill.append("=========================================================================\n");
        bill.append(String.format("DATE    : %-25s  STATUS : [ %s ]\n", date, status.toUpperCase()));
        bill.append(String.format("BILL TO : %-25s  PHONE  : %s\n", cName, cPhone));
        bill.append("-------------------------------------------------------------------------\n");
        bill.append(String.format("%-28s | %-8s | %-12s | %-12s\n", "DESCRIPTION / ITEM", "QTY", "PRICE (TK)", "AMOUNT (TK)"));
        bill.append("-------------------------------------------------------------------------\n");
        bill.append(String.format("%-28s | %-8d | %-12.2f | %-12.2f\n", pName, qty, price, total));
        bill.append("-------------------------------------------------------------------------\n");
        bill.append(String.format("%55s : %10.2f TK\n", "SUBTOTAL", total));
        bill.append(String.format("%55s : %10.2f TK\n", "TOTAL PAYABLE", total));
        bill.append(String.format("%55s : %s\n", "PAYMENT STATUS", status.toUpperCase()));
        bill.append("=========================================================================\n");
        bill.append("                  Thank You For Your Business!                           \n");
        bill.append("=========================================================================\n");

        invoicePreviewArea.setText(bill.toString());
        invoicePreviewArea.repaint(); // 🟢 ওয়াটারমার্ক আবার ড্র করবে
    }

    private void printInvoice() {
        if (invoicePreviewArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an invoice record first to print!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean complete = invoicePreviewArea.print();
            if (complete) {
                JOptionPane.showMessageDialog(this, "Invoice sent to printer successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}