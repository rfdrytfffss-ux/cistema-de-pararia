package view;

import java.awt.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import model.Product;
import service.SupermarketService;

public class ProductRegistrationDialog extends JDialog {
    private SupermarketService service;
    private JTextField barField, nameField, catField, priceField, costPriceField, stockField, fabField, minStockField, locationField;
    private JCheckBox weightedCheckBox;
    private boolean saved = false;

    public ProductRegistrationDialog(Frame parent, SupermarketService service) {
        super(parent, "Cadastrar Novo Produto", true);
        this.service = service;
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // --- FORMULÁRIO ---
        JPanel formPanel = createFormPanel();
        mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        // --- BOTÕES ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));

        JButton saveBtn = new JButton("✔️ Salvar Produto");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
        saveBtn.setBackground(new Color(34, 139, 34));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setPreferredSize(new Dimension(150, 40));
        saveBtn.addActionListener(e -> saveProduct());
        
        JButton cancelBtn = new JButton("❌ Cancelar");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 12));
        cancelBtn.setBackground(new Color(220, 20, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(150, 40));
        cancelBtn.addActionListener(e -> dispose());
        
        JButton clearBtn = new JButton("🧹 Limpar");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearBtn.setBackground(new Color(100, 100, 100));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setPreferredSize(new Dimension(150, 40));
        clearBtn.addActionListener(e -> clearForm());

        buttonPanel.add(saveBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(15, 15, 15, 15));
        form.setBackground(new Color(240, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Linha 1: Código Interno e Código de Barras
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        form.add(createFieldGroup("CÓDIGO INTERNO", new JTextField("AUTO")), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        barField = new JTextField();
        form.add(createFieldGroup("CÓDIGO DE BARRAS *", barField), gbc);

        // Linha 2: Descrição
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        nameField = new JTextField();
        form.add(createFieldGroup("DESCRIÇÃO DO PRODUTO *", nameField), gbc);

        // Linha 3: Categoria e Fabricante
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        catField = new JTextField();
        form.add(createFieldGroup("CATEGORIA *", catField), gbc);

        gbc.gridx = 1;
        fabField = new JTextField();
        form.add(createFieldGroup("FABRICANTE", fabField), gbc);

        // Linha 4: Tipo e Localização
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        weightedCheckBox = new JCheckBox("PRODUTO PESÁVEL (BALANÇA)");
        weightedCheckBox.setFont(new Font("Arial", Font.BOLD, 11));
        weightedCheckBox.setOpaque(false);
        JPanel weightPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        weightPanel.setOpaque(false);
        weightPanel.add(weightedCheckBox);
        form.add(createFieldGroup("TIPO", weightPanel), gbc);

        gbc.gridx = 1;
        locationField = new JTextField();
        form.add(createFieldGroup("LOCALIZAÇÃO", locationField), gbc);

        // Linha 5: Preços
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        priceField = new JTextField();
        form.add(createFieldGroup("PREÇO VENDA (R$) *", priceField), gbc);

        gbc.gridx = 1;
        costPriceField = new JTextField();
        form.add(createFieldGroup("PREÇO CUSTO (R$)", costPriceField), gbc);

        // Linha 6: Estoque
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        stockField = new JTextField("0");
        form.add(createFieldGroup("ESTOQUE ATUAL *", stockField), gbc);

        gbc.gridx = 1;
        minStockField = new JTextField("5");
        form.add(createFieldGroup("LIMIAR ALERTA", minStockField), gbc);

        return form;
    }

    private JPanel createFieldGroup(String label, JComponent component) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 10));
        l.setForeground(new Color(30, 58, 138));
        component.setBorder(new LineBorder(Color.GRAY));
        if (component instanceof JTextField) {
            ((JTextField) component).setPreferredSize(new Dimension(0, 25));
        }
        p.add(l, BorderLayout.NORTH);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    private void saveProduct() {
        try {
            String barcode = barField.getText().trim();
            String name = nameField.getText().trim();
            String category = catField.getText().trim();
            String priceStr = priceField.getText().trim().replace(",", ".");
            String stockStr = stockField.getText().trim().replace(",", ".");

            if (barcode.isEmpty() || name.isEmpty() || category.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Por favor, preencha todos os campos obrigatórios (*)", 
                    "Campos Obrigatórios", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            double price = Double.parseDouble(priceStr);
            double stock = Double.parseDouble(stockStr);
            double costPrice = price * 0.7;

            try {
                costPrice = Double.parseDouble(costPriceField.getText().trim().replace(",", "."));
            } catch (Exception ignored) {
            }

            double minStock = 5.0;
            try {
                minStock = Double.parseDouble(minStockField.getText().trim().replace(",", "."));
            } catch (Exception ignored) {
            }

            Product product = new Product(barcode, name, category, price, stock, new Date());
            product.setCostPrice(costPrice);
            product.setMinStock(minStock);
            product.setWeighted(weightedCheckBox.isSelected());

            if (!fabField.getText().trim().isEmpty()) {
                // Implementar se a classe Product tiver setter para fabricante
            }

            service.addProduct(product);
            saved = true;

            JOptionPane.showMessageDialog(this, 
                "✅ Produto '" + name + "' cadastrado com sucesso!", 
                "Sucesso", 
                JOptionPane.INFORMATION_MESSAGE);

            clearForm();
            barField.requestFocus();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Preço e Estoque devem ser números válidos!", 
                "Erro nos Dados", 
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ise) {
            JOptionPane.showMessageDialog(this, 
                ise.getMessage(), 
                "Permissão Negada", 
                JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar produto: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        barField.setText("");
        nameField.setText("");
        catField.setText("");
        priceField.setText("");
        costPriceField.setText("");
        stockField.setText("0");
        minStockField.setText("5");
        fabField.setText("");
        locationField.setText("");
        weightedCheckBox.setSelected(false);
        barField.requestFocus();
    }

    public boolean isSaved() {
        return saved;
    }
}
