package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import model.Product;
import service.SupermarketService;

public class ProductDetailsWindow extends JDialog {
    private SupermarketService service;
    private Product product;
    private JTextField barField, nameField, catField, priceField, costPriceField;
    private JTextField stockField, minStockField, fabField, locationField;
    private JCheckBox weightedCheckBox;
    private boolean isAdmin;

    public ProductDetailsWindow(Frame parent, Product product, SupermarketService service, boolean isAdmin) {
        super(parent, "📦 Detalhes do Produto", true);
        this.product = product;
        this.service = service;
        this.isAdmin = isAdmin;
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(650, 700);
        setLocationRelativeTo(parent);
        setResizable(true);
        
        initializeComponents();
        loadProductData();
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 248, 251));

        // --- HEADER COM TÍTULO ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("📦 Detalhes do Produto", JLabel.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(15, 23, 42));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- PAINEL COM SCROLL ---
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // --- PAINEL DE BOTÕES ---
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;

        // --- SEÇÃO 1: IDENTIFICAÇÃO ---
        JLabel secTitle1 = new JLabel("1️⃣ IDENTIFICAÇÃO");
        secTitle1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        secTitle1.setForeground(new Color(30, 58, 138));
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        formPanel.add(secTitle1, gbc);
        gbc.insets = new Insets(10, 10, 10, 10);

        // Código de Barras
        gbc.gridx = 0; gbc.gridy = row++;
        barField = createTextField();
        formPanel.add(createFieldLabel("Código de Barras:"), gbc);
        gbc.gridx = 1;
        formPanel.add(barField, gbc);

        // Código Interno
        gbc.gridx = 0; gbc.gridy = row++;
        nameField = createTextField();
        formPanel.add(createFieldLabel("Descrição do Produto:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        // Categoria e Fabricante
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.5;
        catField = createTextField();
        formPanel.add(createFieldLabel("Categoria:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        fabField = createTextField();
        formPanel.add(fabField, gbc);
        gbc.gridx = 0; gbc.gridy = ++row;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createFieldLabel("Categoria:"), gbc);
        gbc.gridx = 1;
        formPanel.add(catField, gbc);

        gbc.gridx = 0; gbc.gridy = ++row;
        formPanel.add(createFieldLabel("Fabricante:"), gbc);
        gbc.gridx = 1;
        formPanel.add(fabField, gbc);

        // Localização
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 1;
        locationField = createTextField();
        formPanel.add(createFieldLabel("Localização:"), gbc);
        gbc.gridx = 1;
        formPanel.add(locationField, gbc);

        // --- SEÇÃO 2: PREÇOS E ESTOQUE ---
        JLabel secTitle2 = new JLabel("2️⃣ PREÇOS E ESTOQUE");
        secTitle2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        secTitle2.setForeground(new Color(30, 58, 138));
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        formPanel.add(secTitle2, gbc);
        gbc.insets = new Insets(10, 10, 10, 10);

        // Preço Venda e Custo
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 1; gbc.weightx = 0.5;
        priceField = createTextField();
        formPanel.add(createFieldLabel("Preço de Venda (R$):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        costPriceField = createTextField();
        formPanel.add(costPriceField, gbc);

        gbc.gridx = 0; gbc.gridy = ++row;
        formPanel.add(createFieldLabel("Preço de Venda (R$):"), gbc);
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = ++row;
        formPanel.add(createFieldLabel("Preço de Custo (R$):"), gbc);
        gbc.gridx = 1;
        formPanel.add(costPriceField, gbc);

        // Estoque
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 1; gbc.weightx = 0.5;
        stockField = createTextField();
        formPanel.add(createFieldLabel("Estoque Atual:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        minStockField = createTextField();
        formPanel.add(minStockField, gbc);

        gbc.gridx = 0; gbc.gridy = ++row;
        formPanel.add(createFieldLabel("Estoque Atual:"), gbc);
        gbc.gridx = 1;
        formPanel.add(stockField, gbc);

        gbc.gridx = 0; gbc.gridy = ++row;
        formPanel.add(createFieldLabel("Estoque Mínimo:"), gbc);
        gbc.gridx = 1;
        formPanel.add(minStockField, gbc);

        // --- SEÇÃO 3: PROPRIEDADES ---
        JLabel secTitle3 = new JLabel("3️⃣ PROPRIEDADES");
        secTitle3.setFont(new Font("Segoe UI", Font.BOLD, 13));
        secTitle3.setForeground(new Color(30, 58, 138));
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 5, 10);
        formPanel.add(secTitle3, gbc);
        gbc.insets = new Insets(10, 10, 10, 10);

        // Produto Pesável
        gbc.gridx = 0; gbc.gridy = ++row;
        weightedCheckBox = new JCheckBox("Produto Pesável (Balança)");
        weightedCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(weightedCheckBox, gbc);

        // Padding final
        gbc.gridx = 0; gbc.gridy = ++row;
        gbc.weighty = 1.0;
        formPanel.add(new JPanel(), gbc);

        return formPanel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        tf.setPreferredSize(new Dimension(0, 32));
        tf.setEnabled(isAdmin);
        return tf;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(new Color(245, 248, 251));
        panel.setBorder(new TopBorder());

        JButton editBtn = new JButton("✏️ Editar");
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        editBtn.setForeground(Color.WHITE);
        editBtn.setBackground(new Color(59, 130, 246));
        editBtn.setOpaque(true);
        editBtn.setBorderPainted(false);
        editBtn.setPreferredSize(new Dimension(100, 36));
        editBtn.setEnabled(isAdmin);
        editBtn.addActionListener(e -> enableEditing());

        JButton saveBtn = new JButton("💾 Salvar");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBackground(new Color(34, 197, 94));
        saveBtn.setOpaque(true);
        saveBtn.setBorderPainted(false);
        saveBtn.setPreferredSize(new Dimension(100, 36));
        saveBtn.setEnabled(false);
        saveBtn.addActionListener(e -> saveChanges(saveBtn, editBtn));

        JButton closeBtn = new JButton("❌ Fechar");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBackground(new Color(107, 114, 128));
        closeBtn.setOpaque(true);
        closeBtn.setBorderPainted(false);
        closeBtn.setPreferredSize(new Dimension(100, 36));
        closeBtn.addActionListener(e -> dispose());

        panel.add(editBtn);
        panel.add(saveBtn);
        panel.add(closeBtn);

        return panel;
    }

    private void loadProductData() {
        if (product != null) {
            barField.setText(product.getBarcode());
            nameField.setText(product.getName());
            catField.setText(product.getCategory());
            priceField.setText(String.format("%.2f", product.getPrice()).replace(".", ","));
            costPriceField.setText(String.format("%.2f", product.getCostPrice()).replace(".", ","));
            stockField.setText(String.format("%.2f", product.getStock()).replace(".", ","));
            minStockField.setText(String.format("%.2f", product.getMinStock()).replace(".", ","));
            if (product.getManufacturer() != null) {
                fabField.setText(product.getManufacturer());
            }
            if (product.getLocation() != null) {
                locationField.setText(product.getLocation());
            }
            weightedCheckBox.setSelected(product.isWeighted());
        }
    }

    private void enableEditing() {
        barField.setEnabled(true);
        nameField.setEnabled(true);
        catField.setEnabled(true);
        priceField.setEnabled(true);
        costPriceField.setEnabled(true);
        stockField.setEnabled(true);
        minStockField.setEnabled(true);
        fabField.setEnabled(true);
        locationField.setEnabled(true);
        weightedCheckBox.setEnabled(true);
    }

    private void saveChanges(JButton saveBtn, JButton editBtn) {
        try {
            product.setBarcode(barField.getText());
            product.setName(nameField.getText());
            product.setCategory(catField.getText());
            product.setPrice(Double.parseDouble(priceField.getText().replace(",", ".")));
            product.setCostPrice(Double.parseDouble(costPriceField.getText().replace(",", ".")));
            product.setStock(Double.parseDouble(stockField.getText().replace(",", ".")));
            product.setMinStock(Double.parseDouble(minStockField.getText().replace(",", ".")));
            product.setManufacturer(fabField.getText());
            product.setLocation(locationField.getText());
            product.setWeighted(weightedCheckBox.isSelected());

            service.updateProduct(product);

            JOptionPane.showMessageDialog(this, "✅ Produto atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            
            // Desabilita campos após salvar
            barField.setEnabled(false);
            nameField.setEnabled(false);
            catField.setEnabled(false);
            priceField.setEnabled(false);
            costPriceField.setEnabled(false);
            stockField.setEnabled(false);
            minStockField.setEnabled(false);
            fabField.setEnabled(false);
            locationField.setEnabled(false);
            weightedCheckBox.setEnabled(false);
            
            saveBtn.setEnabled(false);
            editBtn.setEnabled(true);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "❌ Erro: Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Border personalizado para separar
    private static class TopBorder extends Border {
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 0, 0, 0);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(new Color(229, 231, 235));
            g.drawLine(x, y, x + width, y);
        }
    }
}
