package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Product;
import service.SupermarketService;

public class ProductSearchWindow extends JDialog {
    private SupermarketService service;
    private JTextField searchField;
    private JTable table;
    private DefaultTableModel model;
    private Product selectedProduct;
    private JLabel resultLabel;

    public ProductSearchWindow(Frame parent, SupermarketService service) {
        super(parent, "🔍 Buscar Produtos", true);
        this.service = service;
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(parent);
        setResizable(true);

        // --- PAINEL DE BUSCA ---
        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        searchPanel.setBackground(new Color(240, 240, 240));

        JLabel labelBuscar = new JLabel("Digite para buscar:");
        labelBuscar.setFont(new Font("Arial", Font.BOLD, 12));
        
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(0, 30));
        searchField.putClientProperty("JTextField.placeholderText", "Código, nome ou categoria...");
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                performSearch();
            }
        });

        JButton searchBtn = new JButton("🔍 Buscar");
        searchBtn.setPreferredSize(new Dimension(100, 30));
        searchBtn.addActionListener(e -> performSearch());

        JPanel topPanel = new JPanel(new BorderLayout(5, 0));
        topPanel.setOpaque(false);
        topPanel.add(labelBuscar, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchBtn, BorderLayout.EAST);

        searchPanel.add(topPanel, BorderLayout.NORTH);

        // --- TABELA DE RESULTADOS ---
        String[] cols = {"Cód. Barras", "Nome", "Categoria", "Preço", "Estoque"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> selectProduct());
        table.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        resultLabel = new JLabel("Resultados: 0");
        resultLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        resultLabel.setForeground(new Color(100, 100, 100));

        JPanel tablePanel = new JPanel(new BorderLayout(0, 5));
        tablePanel.setBorder(new EmptyBorder(0, 10, 0, 10));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(resultLabel, BorderLayout.SOUTH);

        searchPanel.add(tablePanel, BorderLayout.CENTER);

        // --- PAINEL DE DETALHES ---
        JPanel detailPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        detailPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        detailPanel.setBackground(Color.WHITE);

        detailPanel.add(createDetailLabel("Produto Selecionado:", ""));
        detailPanel.add(createDetailLabel("Preço:", ""));
        detailPanel.add(createDetailLabel("Estoque:", ""));
        detailPanel.add(createDetailLabel("Categoria:", ""));

        // --- PAINEL DE BOTÕES ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton selectBtn = new JButton("✅ Selecionar");
        selectBtn.addActionListener(e -> closeWithSelection());

        JButton closeBtn = new JButton("❌ Fechar");
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(selectBtn);
        buttonPanel.add(closeBtn);

        // --- MONTAGEM FINAL ---
        setLayout(new BorderLayout());
        add(searchPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        searchField.requestFocus();
    }

    private JPanel createDetailLabel(String label, String value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Arial", Font.PLAIN, 11));
        p.add(lbl);
        p.add(val);
        return p;
    }

    private void performSearch() {
        model.setRowCount(0);
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        int resultCount = 0;
        for (Product p : service.getProducts()) {
            if (searchTerm.isEmpty() || 
                p.getBarcode().toLowerCase().contains(searchTerm) ||
                p.getName().toLowerCase().contains(searchTerm) ||
                p.getCategory().toLowerCase().contains(searchTerm)) {
                
                String stockStr = p.isWeighted() ? String.format("%.3f kg", p.getStock()) : String.format("%.0f un", p.getStock());
                model.addRow(new Object[]{
                    p.getBarcode(), 
                    p.getName(), 
                    p.getCategory(), 
                    String.format("R$ %.2f", p.getPrice()), 
                    stockStr
                });
                resultCount++;
            }
        }
        
        resultLabel.setText("Resultados: " + resultCount);
    }

    private void selectProduct() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String barcode = model.getValueAt(row, 0).toString();
            selectedProduct = service.getProductByBarcode(barcode);
        }
    }

    private void closeWithSelection() {
        if (selectedProduct != null) {
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um produto primeiro!", "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    public Product getSelectedProduct() {
        return selectedProduct;
    }
}
