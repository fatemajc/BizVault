import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class WelcomePage extends JFrame {

    public WelcomePage(JFrame loginFrameRef) {
        setTitle("Welcome - BizVault");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // মূল ডার্ক ব্যাকগ্রাউন্ড প্যানেল
        JPanel mainPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // ব্যাকগ্রাউন্ড গ্রেডিয়েন্ট
                GradientPaint gp = new GradientPaint(0, 0, new Color(11, 19, 30), getWidth(), getHeight(), new Color(5, 10, 18));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // নিচের গ্রিন গ্লো লাইন
                g2d.setColor(new Color(16, 185, 129, 40));
                g2d.drawArc(-100, 300, getWidth() + 200, 300, 0, 180);
                
                g2d.dispose();
            }
        };

        // ------------------ 1️⃣ Top-Left: Mini Logo & Title ------------------
        JLabel topLeftTitle = new JLabel("BizVault");
        topLeftTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        topLeftTitle.setForeground(new Color(16, 185, 129));
        topLeftTitle.setBounds(40, 30, 120, 25);

        JLabel topLeftSub = new JLabel("Enterprise Resource Manager");
        topLeftSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        topLeftSub.setForeground(new Color(148, 163, 184));
        topLeftSub.setBounds(40, 52, 180, 20);

        mainPanel.add(topLeftTitle);
        mainPanel.add(topLeftSub);

        // ------------------ 2️⃣ Top-Right: Active Companies Box ------------------
        JPanel rightBox = new JPanel();
        rightBox.setLayout(new BoxLayout(rightBox, BoxLayout.Y_AXIS));
        rightBox.setBackground(new Color(15, 23, 42, 200));
        rightBox.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 58, 85), 1, true),
                " Active Companies ",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(16, 185, 129)
        ));

        JPanel innerComp = new JPanel();
        innerComp.setLayout(new BoxLayout(innerComp, BoxLayout.Y_AXIS));
        innerComp.setOpaque(false);
        innerComp.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        String[] companies = {"•  Juthi Enterprise", "•  Rahman Trading", "•  Global Corporation", "•  Enterprise Ltd."};
        for (String comp : companies) {
            JLabel lbl = new JLabel(comp);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setForeground(new Color(226, 232, 240));
            innerComp.add(lbl);
            innerComp.add(Box.createVerticalStrut(8));
        }
        rightBox.add(innerComp);
        mainPanel.add(rightBox);

        // ------------------ 3️⃣ Center Section: Welcome, Title & Quote (বড় ফন্ট) ------------------
        JLabel welcomeTop = new JLabel("W E L C O M E", SwingConstants.CENTER);
        welcomeTop.setFont(new Font("SansSerif", Font.BOLD, 18)); // ফন্ট বড় করা হয়েছে
        welcomeTop.setForeground(new Color(148, 163, 184));

        JLabel mainTitle = new JLabel("BizVault", SwingConstants.CENTER);
        mainTitle.setFont(new Font("SansSerif", Font.BOLD, 82)); // প্রজেক্টের নাম আরও আকর্ষণীয় ও বড় করা হয়েছে
        mainTitle.setForeground(Color.WHITE);

        JLabel quoteLabel = new JLabel("<html><div style='text-align: center; color: #cbd5e1; font-size: 15px;'><i>\"The secret of successful retailing is<br>to give your customers what they want.\"</i><br><br><b style='color: #10b981;'>— Sam Walton</b></div></html>", SwingConstants.CENTER);

        mainPanel.add(welcomeTop);
        mainPanel.add(mainTitle);
        mainPanel.add(quoteLabel);

        // ------------------ 4️⃣ Center-Bottom: Enter Button (বড় সাইজ) ------------------
        JButton enterBtn = new JButton("Enter Application ➔") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(16, 185, 129));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        enterBtn.setFont(new Font("SansSerif", Font.BOLD, 16)); // বাটন টেক্সট বড় করা হয়েছে
        enterBtn.setForeground(Color.WHITE);
        enterBtn.setContentAreaFilled(false);
        enterBtn.setBorderPainted(false);
        enterBtn.setFocusPainted(false);
        enterBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        enterBtn.addActionListener(e -> {
            dispose();
            if (loginFrameRef != null) {
                loginFrameRef.setVisible(true);
            }
        });

        mainPanel.add(enterBtn);

        // ------------------ 5️⃣ Bottom Footer Features ------------------
        String[] features = {"✔ Secure\nEnterprise-grade security", "⚡ Smart\nIntelligent tools", "⏱ Efficient\nAutomate processes", "👥 Reliable\nBuilt for performance"};
        
        JLabel[] featLabels = new JLabel[features.length];
        for (int i = 0; i < features.length; i++) {
            String[] parts = features[i].split("\n");
            featLabels[i] = new JLabel("<html><div style='text-align: center;'><b style='color: #10b981; font-size: 12px;'>" + parts[0] + "</b><br><span style='color: #94a3b8; font-size: 11px;'>" + parts[1] + "</span></div></html>", SwingConstants.CENTER);
            mainPanel.add(featLabels[i]);
        }

        // ------------------ ডাইনামিক সেন্টারিং ও রিসাইজ লজিক ------------------
        mainPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int panelWidth = mainPanel.getWidth();
                int panelHeight = mainPanel.getHeight();

                // ডান পাশের কোম্পানি বক্স ফিক্সড
                rightBox.setBounds(panelWidth - 245, 25, 215, 155);

                // বড় ফন্ট অনুযায়ী মাঝখানের পজিশন নিখুঁতভাবে সেট করা হলো
                int totalGroupHeight = 30 + 95 + 20 + 105 + 55; 
                int startY = (panelHeight - totalGroupHeight) / 2 - 25;

                welcomeTop.setBounds((panelWidth - 500) / 2, startY, 500, 30);
                mainTitle.setBounds((panelWidth - 600) / 2, startY + 35, 600, 90);
                quoteLabel.setBounds((panelWidth - 550) / 2, startY + 135, 550, 100);
                enterBtn.setBounds((panelWidth - 300) / 2, startY + 245, 300, 50);

                // নিচের ফিচারগুলো
                int footerWidth = 800;
                int startX = (panelWidth - footerWidth) / 2;
                for (int i = 0; i < featLabels.length; i++) {
                    featLabels[i].setBounds(startX + (i * 205), panelHeight - 75, 185, 45);
                }
            }
        });

        add(mainPanel);
    }
}