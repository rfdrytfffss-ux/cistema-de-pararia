package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Product;
import service.SupermarketService;

public class ProductSearchDialog extends JDialog {
    private SupermarketService service;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ProductSearchDialog(Frame parent, SupermarketService service) {
        super(parent, "Buscar Produtos Cadastrados", true);
        this.service = service;
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        setResizable(true);
        
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // --- PAINEL DE BUSCA ---
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(new Color(240, 240, 240));
        searchPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        searchPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel searchLabel = new JLabel("Buscar por Nome ou Código:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 11));
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 12));
        searchField.setPreferredSize(new Dimension(0, 30));
        
        JButton searchBtn = new JButton("🔍 Buscar");
        searchBtn.setFont(new Font("Arial", Font.BOLD, 11));
        searchBtn.setBackground(new Color(25, 118, 210));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        searchBtn.setPreferredSize(new Dimension(120, 30));
        searchBtn.addActionListener(e -> performSearch());
        
        JButton listAllBtn = new JButton("📋 Listar Todos");
        listAllBtn.setFont(new Font("Arial", Font.BOLD, 11));
        listAllBtn.setBackground(new Color(56, 142, 60));
        listAllBtn.setForeground(Color.WHITE);
        listAllBtn.setFocusPainted(false);
        listAllBtn.setPreferredSize(new Dimension(120, 30));
        listAllBtn.addActionListener(e -> listAllProducts());

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setOpaque(false);
        inputPanel.add(searchLabel, BorderLayout.WEST);
        inputPanel.add(searchField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(searchBtn);
        buttonPanel.add(listAllBtn);

        searchPanel.add(inputPanel, BorderLayout.CENTER);
        searchPanel.add(buttonPanel, BorderLayout.EAST);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // --- TABELA DE RESULTADOS ---
        String[] cols = {"Cód. Barras", "Nome", "Categoria", "Preço", "Estoque", "Min. Estoque", "Tipo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        resultsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // --- PAINEL DE RODAPÉ ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footerPanel.setBackground(new Color(240, 240, 240));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));

        JButton closeBtn = new JButton("Fechar");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 11));
        closeBtn.setPreferredSize(new Dimension(100, 30));
        closeBtn.addActionListener(e -> dispose());

        footerPanel.add(closeBtn);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        
        // Buscar todos os produtos ao abrir
        listAllProducts();
    }

    private void performSearch() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite algo para buscar!", "Campo Vazio", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        int count = 0;

        for (Product p : service.getProducts()) {
            if (p.getName().toLowerCase().contains(searchTerm) || 
                p.getBarcode().toLowerCase().contains(searchTerm)) {
                addProductToTable(p);
                count++;
            }
        }

        if (count == 0) {
            JOptionPane.showMessageDialog(this, "Nenhum produto encontrado!", "Sem Resultados", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, count + " produto(s) encontrado(s)!", "Resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void listAllProducts() {
        tableModel.setRowCount(0);
        
        for (Product p : service.getProducts()) {
            addProductToTable(p);
        }
    }

    private void addProductToTable(Product p) {
        String stockStr = p.isWeighted() ? String.format("%.3f kg", p.getStock()) : String.format("%.0f un", p.getStock());
        String minStockStr = String.format("%.0f", p.getMinStock());
        String tipo = p.isWeighted() ? "Pesável" : "Unitário";

        tableModel.addRow(new Object[]{
            p.getBarcode(),
            p.getName(),
            p.getCategory(),
            String.format("R$ %.2f", p.getPrice()),
            stockStr,
            minStockStr,
            tipo
        });
    }
}
