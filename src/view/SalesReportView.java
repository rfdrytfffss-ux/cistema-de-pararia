package view;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import model.Sale;
import model.SaleItem;
import service.SupermarketService;

public class SalesReportView extends JPanel {
    private SupermarketService service;
    private JPanel cardsPanel;
    private JTable salesTable;
    private JTable rankingTable;
    private DefaultTableModel salesModel;
    private DefaultTableModel rankingModel;
    private JComboBox<String> filterCombo;

    public SalesReportView(SupermarketService service) {
        this.service = service;
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- TOP AREA: Title, Filter, and Buttons ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftHeader.setOpaque(false);
        JLabel title = new JLabel("Relatório de Vendas Profissional");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(15, 23, 42));
        
        filterCombo = new JComboBox<>(new String[]{"Tudo", "Diário", "Mensal", "Anual"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filterCombo.addActionListener(e -> updateData());
        
        leftHeader.add(title);
        leftHeader.add(Box.createHorizontalStrut(20));
        leftHeader.add(filterCombo);
        
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);
        
        final Color refreshColor = new Color(37, 99, 235);
        JButton refreshBtn = new JButton("🔄 Atualizar Dados") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(0, 0, refreshColor.brighter(), 0, getHeight(), refreshColor.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
                
                g2d.setColor(new Color(255,255,255,40));
                g2d.fillRoundRect(5, 5, getWidth()-10, getHeight()/3, 10, 10);
                
                super.paintComponent(g);
            }
        };
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshBtn.setContentAreaFilled(false);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> updateData());
        
        final Color resetColor = new Color(59, 130, 246);
        JButton resetBtn = new JButton("🗑️ Resetar Relatórios") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(0, 0, resetColor.brighter(), 0, getHeight(), resetColor.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
                
                g2d.setColor(new Color(255,255,255,40));
                g2d.fillRoundRect(5, 5, getWidth()-10, getHeight()/3, 10, 10);
                
                super.paintComponent(g);
            }
        };
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.setContentAreaFilled(false);
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFocusPainted(false);
        resetBtn.setBorderPainted(false);
        resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetBtn.addActionListener(e -> resetSales());
        
        rightHeader.add(refreshBtn);
        rightHeader.add(resetBtn);
        
        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- CENTER AREA: Cards & Tables ---
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setOpaque(false);

        // 1. Dashboard Cards
        cardsPanel = new JPanel(new GridLayout(1, 6, 20, 0));
        cardsPanel.setOpaque(false);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // 2. Split Pane for Tables
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        tablesPanel.setOpaque(false);

        // Sales History Table
        JPanel historyPanel = createTablePanel("📋 Histórico de Vendas Recentes", 
            new String[]{"ID", "Data/Hora", "Pagamento", "Total", "Lucro"});
        salesTable = (JTable) ((JScrollPane) historyPanel.getComponent(1)).getViewport().getView();
        salesModel = (DefaultTableModel) salesTable.getModel();
        tablesPanel.add(historyPanel);

        // Ranking Table
        JPanel rankPanel = createTablePanel("🏆 Produtos Mais Vendidos (Ranking)", 
            new String[]{"Posição", "Produto", "Qtd Vendida", "Receita", "Lucro"});
        rankingTable = (JTable) ((JScrollPane) rankPanel.getComponent(1)).getViewport().getView();
        rankingModel = (DefaultTableModel) rankingTable.getModel();
        tablesPanel.add(rankPanel);

        centerPanel.add(tablesPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Initial Data Load
        updateData();
    }

    private JPanel createTablePanel(String title, String[] columns) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel l = new JLabel(title);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(new Color(51, 65, 85));
        p.add(l, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    private void resetSales() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Tem certeza que deseja resetar todos os relatórios? Isso apagará todas as vendas!", 
            "Confirmar Reset", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.clearSales();
            updateData();
            JOptionPane.showMessageDialog(this, "Relatórios resetados com sucesso!");
        }
    }

    private List<Sale> getFilteredSales() {
        List<Sale> allSales = service.getSales();
        String filter = (String) filterCombo.getSelectedItem();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        switch (filter) {
            case "Diário":
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                Date today = cal.getTime();
                return allSales.stream()
                    .filter(s -> sdf.format(s.getTimestamp()).equals(sdf.format(today)))
                    .collect(Collectors.toList());
            case "Mensal":
                int currentMonth = cal.get(Calendar.MONTH);
                int currentYear = cal.get(Calendar.YEAR);
                return allSales.stream()
                    .filter(s -> {
                        Calendar saleCal = Calendar.getInstance();
                        saleCal.setTime(s.getTimestamp());
                        return saleCal.get(Calendar.MONTH) == currentMonth && 
                               saleCal.get(Calendar.YEAR) == currentYear;
                    })
                    .collect(Collectors.toList());
            case "Anual":
                int year = cal.get(Calendar.YEAR);
                return allSales.stream()
                    .filter(s -> {
                        Calendar saleCal = Calendar.getInstance();
                        saleCal.setTime(s.getTimestamp());
                        return saleCal.get(Calendar.YEAR) == year;
                    })
                    .collect(Collectors.toList());
            default:
                return allSales;
        }
    }

    private double calculateProfit(Sale sale) {
        double profit = 0;
        for (SaleItem item : sale.getItems()) {
            double itemProfit = (item.getProduct().getPrice() - item.getProduct().getCostPrice()) * item.getQuantity();
            profit += itemProfit;
        }
        return profit;
    }

    private void updateData() {
        List<Sale> sales = getFilteredSales();
        
        Map<String, Double> productQty = new HashMap<>();
        Map<String, Double> productRevenue = new HashMap<>();
        Map<String, Double> productProfit = new HashMap<>();
        
        double totalRevenue = 0;
        double totalProfit = 0;
        
        for (Sale s : sales) {
            totalRevenue += s.getTotal();
            totalProfit += calculateProfit(s);
            
            for (SaleItem si : s.getItems()) {
                String name = si.getProduct().getName();
                double qty = si.getQuantity();
                double revenue = si.getSubtotal();
                double profit = (si.getProduct().getPrice() - si.getProduct().getCostPrice()) * qty;
                
                productQty.put(name, productQty.getOrDefault(name, 0.0) + qty);
                productRevenue.put(name, productRevenue.getOrDefault(name, 0.0) + revenue);
                productProfit.put(name, productProfit.getOrDefault(name, 0.0) + profit);
            }
        }

        List<String> sortedProducts = productQty.keySet().stream()
            .sorted((p1, p2) -> productQty.get(p2).compareTo(productQty.get(p1)))
            .limit(10)
            .collect(Collectors.toList());
        String topProductName = sortedProducts.isEmpty() ? "Nenhum" : sortedProducts.get(0);
        
        // --- UPDATE CARDS ---
        cardsPanel.removeAll();
        
        cardsPanel.add(createStatCard("Faturamento Total", String.format("R$ %.2f", totalRevenue), new Color(37, 99, 235)));
        cardsPanel.add(createStatCard("Lucro Total", String.format("R$ %.2f", totalProfit), new Color(16, 185, 129)));
        cardsPanel.add(createStatCard("Total de Vendas", String.valueOf(sales.size()), new Color(5, 150, 105)));
        cardsPanel.add(createStatCard("Ticket Médio", String.format("R$ %.2f", sales.size() > 0 ? totalRevenue / sales.size() : 0), new Color(249, 115, 22)));
        cardsPanel.add(createStatCard("Lucro Médio/Venda", String.format("R$ %.2f", sales.size() > 0 ? totalProfit / sales.size() : 0), new Color(139, 92, 246)));
        cardsPanel.add(createStatCard("Mais Vendido", topProductName, new Color(113, 63, 212)));
        
        cardsPanel.revalidate();
        cardsPanel.repaint();

        // --- UPDATE SALES TABLE ---
        salesModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        // Show last 50 sales
        List<Sale> lastSales = sales.stream()
            .sorted((s1, s2) -> s2.getTimestamp().compareTo(s1.getTimestamp()))
            .limit(50)
            .collect(Collectors.toList());

        for (Sale s : lastSales) {
            salesModel.addRow(new Object[]{
                "#" + s.getId(),
                sdf.format(s.getTimestamp()),
                s.getPaymentMethod(),
                String.format("R$ %.2f", s.getTotal()),
                String.format("R$ %.2f", calculateProfit(s))
            });
        }

        // --- UPDATE RANKING TABLE ---
        rankingModel.setRowCount(0);

        int pos = 1;
        for (String name : sortedProducts) {
            rankingModel.addRow(new Object[]{
                pos++ + "º",
                name,
                String.format("%.1f", productQty.get(name)),
                String.format("R$ %.2f", productRevenue.get(name)),
                String.format("R$ %.2f", productProfit.get(name))
            });
        }
    }

    private JPanel createStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, 8, getHeight(), 8, 8); // Side bar
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel lLabel = new JLabel(label.toUpperCase());
        lLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lLabel.setForeground(new Color(100, 116, 139));
        
        JLabel lValue = new JLabel(value);
        lValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lValue.setForeground(new Color(15, 23, 42));

        card.add(lLabel, BorderLayout.NORTH);
        card.add(lValue, BorderLayout.CENTER);

        return card;
    }
}
