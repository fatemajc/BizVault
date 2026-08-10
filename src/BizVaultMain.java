import javax.swing.*;
import java.awt.*;

public class BizVaultMain extends JFrame {

    private CardLayout mainCardLayout;
    private JPanel mainContainer;

    private JPanel loginPanel;
    private JPanel dashboardPanel;

    private CardLayout contentCardLayout;
    private JPanel contentArea;

    private JComboBox<String> companyDropdown;
    private JPasswordField passwordField;
    private JLabel currentCompanyLabel;

    private ProductCatalogPanel catalogPanel;
    private CustomerSalesPanel salesPanel;
    private SupplierManagementPanel supplierPanel;
    private BillingPrintPanel billingPanel; // 🟢

    public BizVaultMain() {
        setTitle("BizVault - Enterprise Resource Manager");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainCardLayout = new CardLayout();
        mainContainer = new JPanel(mainCardLayout);

        createWelcomeScreen();
        createDashboardScreen();

        mainContainer.add(loginPanel, "LOGIN_PAGE");
        mainContainer.add(dashboardPanel, "DASHBOARD_PAGE");

        add(mainContainer);
        mainCardLayout.show(mainContainer, "LOGIN_PAGE");
    }

    private void createWelcomeScreen() {
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(15, 23, 42));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(30, 41, 59));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 2),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("BizVault", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(new Color(16, 185, 129));

        JLabel subtitleLabel = new JLabel("Multi-Company Ledger & Inventory System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        JLabel companyLabel = new JLabel("Select Enterprise:");
        companyLabel.setForeground(Color.WHITE);
        String[] companies = {"Jase Enterprise", "Sammam Enterprise", "Juthi Enterprise", "Mahi Enterprise", "Rafi Enterprise"};
        companyDropdown = new JComboBox<>(companies);
        companyDropdown.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JLabel passLabel = new JLabel("Access Password:");
        passLabel.setForeground(Color.WHITE);
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JButton loginBtn = new JButton("Login to Vault");
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginBtn.setBackground(new Color(16, 185, 129));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginBtn.addActionListener(e -> performLogin());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(titleLabel, gbc);

        gbc.gridy = 1;
        card.add(subtitleLabel, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1;
        card.add(companyLabel, gbc);
        gbc.gridx = 1;
        card.add(companyDropdown, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        card.add(passLabel, gbc);
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        card.add(loginBtn, gbc);

        loginPanel.add(card);
    }

    private void performLogin() {
        String company = (String) companyDropdown.getSelectedItem();
        String password = new String(passwordField.getPassword());

        if (password.equals("1234")) {
            currentCompanyLabel.setText("Active: " + company);
            passwordField.setText("");
            
            // 🟢 সিঙ্ক কোম্পানি নাম
            catalogPanel.setCompany(company);
            salesPanel.setCompany(company);
            supplierPanel.setCompany(company);
            billingPanel.setCompany(company); // 🟢
            mainCardLayout.show(mainContainer, "DASHBOARD_PAGE");
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect Password! (Default is 1234)", "Access Denied", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createDashboardScreen() {
        dashboardPanel = new JPanel(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 41, 59));
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel brandLabel = new JLabel("  BizVault");
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        brandLabel.setForeground(new Color(16, 185, 129));
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        currentCompanyLabel = new JLabel("Active: Company Name");
        currentCompanyLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        currentCompanyLabel.setForeground(new Color(148, 163, 184));
        currentCompanyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(currentCompanyLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton btnCatalog = createNavButton("1. Product Catalog");
        JButton btnSales = createNavButton("2. Customer Sales");
        JButton btnBilling = createNavButton("3. Billing & Print");
        JButton btnSupplier = createNavButton("4. Resource/Supplier");
        JButton btnLogout = createNavButton("Logout Company");
        btnLogout.setForeground(new Color(239, 68, 68));

        sidebar.add(btnCatalog);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnSales);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnBilling);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnSupplier);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        contentCardLayout = new CardLayout();
        contentArea = new JPanel(contentCardLayout);

        // 🟢 প্যানেল অবজেক্ট তৈরি
        catalogPanel = new ProductCatalogPanel("");
        salesPanel = new CustomerSalesPanel("");
        supplierPanel = new SupplierManagementPanel("");
        billingPanel = new BillingPrintPanel(""); // 🟢

        // 🟢 কনটেন্ট এরিয়াতে পেইজ যোগ
        contentArea.add(catalogPanel, "PAGE_CATALOG");
        contentArea.add(salesPanel, "PAGE_SALES");
        contentArea.add(billingPanel, "PAGE_BILLING"); // 🟢
        contentArea.add(supplierPanel, "PAGE_SUPPLIER");

        // 🟢 নেভিগেশন বাটন লিসেনারসমূহ
        btnCatalog.addActionListener(e -> {
            catalogPanel.loadCatalogData();
            contentCardLayout.show(contentArea, "PAGE_CATALOG");
        });

        btnSales.addActionListener(e -> {
            salesPanel.refreshData();
            contentCardLayout.show(contentArea, "PAGE_SALES");
        });

        btnBilling.addActionListener(e -> {
            billingPanel.setCompany((String) companyDropdown.getSelectedItem()); // 🟢
            contentCardLayout.show(contentArea, "PAGE_BILLING");
        });

        btnSupplier.addActionListener(e -> {
            supplierPanel.refreshData();
            contentCardLayout.show(contentArea, "PAGE_SUPPLIER");
        });

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                mainCardLayout.show(mainContainer, "LOGIN_PAGE");
            }
        });

        dashboardPanel.add(sidebar, BorderLayout.WEST);
        dashboardPanel.add(contentArea, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(210, 40));
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(51, 65, 85));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    public static void main(String[] args) {
      BizVaultMain loginWindow = new BizVaultMain();
        SwingUtilities.invokeLater(() -> {
            new WelcomePage(loginWindow).setVisible(true);
         });   
    }
}