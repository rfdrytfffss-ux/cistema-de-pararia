package view;

import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import model.User;
import service.SupermarketService;

public class MainView extends JFrame {
    private SupermarketService service;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainView(SupermarketService service) {
        this.service = service;
        
        setTitle("Sistema de PDV - ConnectPDV Pro");
        setSize(1280, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Setup main layout
        setLayout(new BorderLayout());

        // NORTH = Menu + Toolbar
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(createMainMenuBar(), BorderLayout.NORTH);
        northPanel.add(createToolbar(), BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        // Content area with gradient background
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                int w = getWidth();
                int h = getHeight();
                
                // Gradient purple-blue like in the reference
                GradientPaint gp = new GradientPaint(0, 0, new Color(75, 0, 130), 0, h, new Color(135, 206, 235));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);


                // Central logo/text area
                g2d.setColor(new Color(255,255,255,40));
                g2d.setFont(new Font("Arial", Font.BOLD, 70));
                String logoText = "connect";
                FontMetrics fm = g2d.getFontMetrics();
                int textW = fm.stringWidth(logoText);
                g2d.drawString(logoText, (w - textW)/2, h/2 - 30);
                
                g2d.setFont(new Font("Arial", Font.BOLD, 35));
                g2d.setColor(new Color(255,0,0,80));
                g2d.drawString("PDV", (w + textW)/2 + 10, h/2 - 20);
            }
        };
        
        contentPanel.add(new PDVView(service), "PDV");
        contentPanel.add(new InventoryView(service), "PRODUCTS");
        contentPanel.add(new SalesReportView(service), "REPORTS");
        contentPanel.add(new UserManagementView(service), "USERS");

        add(contentPanel, BorderLayout.CENTER);
        
        cardLayout.show(contentPanel, "PDV");
    }

    private JMenuBar createMainMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(235, 235, 235));
        
        // Exact items from reference image
        String[] menus = {"Cadastro", "Vendas", "Estoque", "Financeiro", "Usuários", "Relatórios"};
        for(String m : menus) {
            JMenu menu = new JMenu(m);
            menu.setFont(new Font("Arial", Font.PLAIN, 12));
            menuBar.add(menu);
        }

        return menuBar;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        toolbar.setBackground(new Color(245, 245, 245));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        boolean isAdmin = service.getCurrentUser() != null && service.getCurrentUser().getRole() == User.Role.ADMIN;

        addToolbarButton(toolbar, "Produtos", "PRODUCTS", new Color(244, 67, 54));
        addToolbarButton(toolbar, "Caixa", "PDV", new Color(255, 193, 7));
        if (isAdmin) {
            addToolbarButton(toolbar, "A Receber", "REPORTS", new Color(76, 175, 80));
            addToolbarButton(toolbar, "Usuários", "USERS", new Color(33, 150, 243));
        }
        addToolbarButton(toolbar, "Sair", "EXIT", new Color(244, 67, 54));

        return toolbar;
    }

    private void addToolbarButton(JPanel toolbar, String text, String cardName, Color color) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(getModel().isPressed() ? new Color(225, 225, 225) : getModel().isRollover() ? new Color(235, 235, 235) : new Color(245, 245, 245));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());

                int rectW = 58;
                int rectH = 46;
                int rx = (getWidth() - rectW) / 2;
                int ry = 8;

                GradientPaint bg = new GradientPaint(
                    rx, ry, color.brighter().brighter(),
                    rx, ry + rectH, color.darker().darker()
                );
                g2d.setPaint(bg);
                g2d.fillRoundRect(rx, ry, rectW, rectH, 14, 14);

                g2d.setColor(color.darker());
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(rx, ry, rectW, rectH, 14, 14);

                int ix = rx + 16;
                int iy = ry + 15;

                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));

                String lower = text.toLowerCase(Locale.ROOT);
                switch (lower) {
                    case "produtos":
                        g2d.drawRoundRect(ix - 2, iy - 2, 20, 18, 4, 4);
                        g2d.drawLine(ix - 2, iy + 4, ix + 18, iy + 4);
                        g2d.drawLine(ix + 8, iy - 2, ix + 8, iy + 16);
                        break;
                    case "caixa":
                    case "pdv":
                        g2d.fillRoundRect(ix - 3, iy + 2, 24, 10, 4, 4);
                        g2d.fillRect(ix + 6, iy - 4, 10, 6);
                        break;
                    case "a receber":
                        g2d.drawOval(ix - 2, iy - 2, 22, 20);
                        g2d.setFont(new Font("Arial", Font.BOLD, 12));
                        g2d.drawString("R$", ix + 1, iy + 8);
                        break;
                    case "sair":
                        g2d.drawLine(ix - 2, iy - 2, ix + 16, iy + 18);
                        g2d.drawLine(ix + 16, iy - 2, ix - 2, iy + 18);
                        break;
                    default:
                        g2d.fillOval(ix, iy - 2, 16, 16);
                        break;
                }

                g2d.setColor(new Color(40, 40, 40));
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int textW = fm.stringWidth(text);
                g2d.drawString(text, (getWidth() - textW) / 2, getHeight() - 12);
            }
        };
        btn.setPreferredSize(new Dimension(102, 98));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);

        btn.addActionListener(e -> {
            if (cardName.equals("EXIT")) {
                System.exit(0);
            } else {
                cardLayout.show(contentPanel, cardName);
            }
        });
        
        toolbar.add(btn);
    }
}
