package view;

import java.awt.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import model.Product;
import model.User;
import service.SupermarketService;

public class InventoryView extends JPanel {
    private SupermarketService service;
    private JTable table;
    private DefaultTableModel model;
    private JTextField barField, nameField, catField, priceField, costPriceField, stockField, fabField, minStockField, locationField;
    private JCheckBox weightedCheckBox;
    private Product selectedProduct;
    private boolean isAdmin;

    public InventoryView(SupermarketService service) {
        this.service = service;
        this.isAdmin = service.getCurrentUser() != null && service.getCurrentUser().getRole() == User.Role.ADMIN;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // --- TOOLBAR SUPERIOR ---
        add(createInventoryToolbar(), BorderLayout.NORTH);

        // --- PAINEL DE FORMULÁRIO ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Padrão", createMainForm());
        tabs.addTab("Dados Adicionais", new JPanel());
        tabs.addTab("Ficha Técnica", new JPanel());

        // --- LISTA DE PRODUTOS ---
        JPanel tablePanel = new JPanel(new BorderLayout());
        String[] cols = {"Cód. Barras", "Nome", "Categoria", "Preço", "Estoque", "Alerta"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> selectProduct());
        updateTable();
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, tablePanel);
        split.setDividerLocation(300);
        add(split, BorderLayout.CENTER);

        // Atualiza automaticamente quando o painel é exibido
        addHierarchyListener(e -> {
            if (e.getChanged().isShowing()) {
                updateTable();
            }
        });
    }

    private JPanel createInventoryToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbar.setBackground(new Color(240, 240, 240));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));

        JButton newBtn = addToolbarButton(toolbar, "➕ Cadastrar Novo Produto", e -> openProductRegistrationDialog());
        JButton searchBtn = addToolbarButton(toolbar, "🔍 Buscar Produtos", e -> openProductSearchDialog());
        JButton saveBtn = addToolbarButton(toolbar, "✔️ Salvar", e -> saveProduct());
        JButton clearBtn = addToolbarButton(toolbar, "🧹 Limpar", e -> clearForm());
        JButton deleteBtn = addToolbarButton(toolbar, "❌ Excluir", e -> deleteProduct());

        if (!isAdmin) {
            newBtn.setEnabled(false);
            saveBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            clearBtn.setEnabled(false);
            JLabel info = new JLabel("Apenas ADMIN pode alterar produtos", SwingConstants.CENTER);
            info.setFont(new Font("Arial", Font.ITALIC, 12));
            info.setForeground(new Color(120, 0, 0));
            toolbar.add(info);
        }

        return toolbar;
    }

    private JButton addToolbarButton(JPanel toolbar, String text, java.awt.event.ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(170, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(al);

        // Define cores baseado no tipo de botão
        if (text.contains("Cadastrar")) {
            btn.setBackground(new Color(76, 175, 80)); // Verde
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Buscar")) {
            btn.setBackground(new Color(33, 150, 243)); // Azul
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Salvar")) {
            btn.setBackground(new Color(56, 142, 60)); // Verde escuro
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Limpar")) {
            btn.setBackground(new Color(158, 158, 158)); // Cinza
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Excluir")) {
            btn.setBackground(new Color(244, 67, 54)); // Vermelho
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Editar")) {
            btn.setBackground(new Color(255, 152, 0)); // Laranja
            btn.setForeground(Color.WHITE);
        } else if (text.contains("Atualizar")) {
            btn.setBackground(new Color(103, 58, 183)); // Roxo
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(63, 81, 181)); // Azul índigo
            btn.setForeground(Color.WHITE);
        }

        // Adiciona efeito hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setOpaque(true);
                Color current = btn.getBackground();
                btn.setBackground(new Color(
                    Math.min(255, current.getRed() + 30),
                    Math.min(255, current.getGreen() + 30),
                    Math.min(255, current.getBlue() + 30)
                ));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setOpaque(true);
                Color current = btn.getBackground();
                btn.setBackground(new Color(
                    Math.max(0, current.getRed() - 30),
                    Math.max(0, current.getGreen() - 30),
                    Math.max(0, current.getBlue() - 30)
                ));
            }
        });

        btn.setOpaque(true);
        toolbar.add(btn);
        return btn;
    }

    private JPanel createMainForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(15, 15, 15, 15));
        form.setBackground(new Color(240, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Linha 1: Código Interno e Código de Barras
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        form.add(createFieldGroup("CÓDIGO INTERNO", new JTextField("1")), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        barField = new JTextField();
        form.add(createFieldGroup("CÓDIGO DE BARRAS", barField), gbc);

        // Linha 2: Descrição
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        nameField = new JTextField();
        form.add(createFieldGroup("DESCRIÇÃO DO PRODUTO", nameField), gbc);

        // Linha 3: Categoria e Fabricante
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.weightx = 0.5;
        catField = new JTextField();
        form.add(createFieldGroup("CATEGORIA", catField), gbc);
        
        gbc.gridx = 1;
        fabField = new JTextField();
        form.add(createFieldGroup("FABRICANTE", fabField), gbc);

        // Linha 4: Tipo e Localização
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.5;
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

        // Linha 5: Preços e Estoque
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 1.0;
        JPanel footerForm = new JPanel(new GridLayout(1, 5, 10, 0));
        footerForm.setOpaque(false);
        priceField = new JTextField();
        costPriceField = new JTextField();
        stockField = new JTextField();
        minStockField = new JTextField();
        footerForm.add(createFieldGroup("PREÇO VENDA", priceField));
        footerForm.add(createFieldGroup("PREÇO CUSTO", costPriceField));
        footerForm.add(createFieldGroup("ESTOQUE ATUAL", stockField));
        footerForm.add(createFieldGroup("LIMIAR ALERTA", minStockField));
        footerForm.add(new JPanel());

        form.add(footerForm, gbc);

        if (!isAdmin) {
            barField.setEnabled(false);
            nameField.setEnabled(false);
            catField.setEnabled(false);
            priceField.setEnabled(false);
            costPriceField.setEnabled(false);
            stockField.setEnabled(false);
            fabField.setEnabled(false);
            minStockField.setEnabled(false);
            locationField.setEnabled(false);
            weightedCheckBox.setEnabled(false);
        }

        return form;
    }

    private JPanel createFieldGroup(String label, JComponent component) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 10));
        l.setForeground(new Color(30, 58, 138));
        component.setBorder(new LineBorder(Color.GRAY));
        component.setPreferredSize(new Dimension(0, 25));
        p.add(l, BorderLayout.NORTH);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    private void updateTable() {
        model.setRowCount(0);
        for (Product p : service.getProducts()) {
            String stockStr = p.isWeighted() ? String.format("%.3f kg", p.getStock()) : String.format("%.0f un", p.getStock());
            String alert = p.isLowStock() ? "⚠️ Baixo" : "";
            model.addRow(new Object[]{
                p.getBarcode(), p.getName(), p.getCategory(), 
                String.format("R$ %.2f", p.getPrice()), stockStr, alert
            });
        }
    }

    private void selectProduct() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String barcode = model.getValueAt(row, 0).toString();
            selectedProduct = service.getProductByBarcode(barcode);
            if (selectedProduct != null) {
                barField.setText(selectedProduct.getBarcode());
                nameField.setText(selectedProduct.getName());
                catField.setText(selectedProduct.getCategory());
                priceField.setText(String.valueOf(selectedProduct.getPrice()));
                costPriceField.setText(String.valueOf(selectedProduct.getCostPrice()));
                stockField.setText(String.valueOf(selectedProduct.getStock()));
                minStockField.setText(String.valueOf(selectedProduct.getMinStock()));
                weightedCheckBox.setSelected(selectedProduct.isWeighted());
            }
        }
    }

    private void startNewProductRegistration() {
        selectedProduct = null;
        clearForm();
        barField.requestFocus();
        JOptionPane.showMessageDialog(this, "Cadastro pronto. Preencha os dados e clique em Salvar para cadastrar outro produto.");
    }

    private void saveProduct() {
        try {
            if (selectedProduct != null) {
                // Update existing
                selectedProduct.setBarcode(barField.getText());
                selectedProduct.setName(nameField.getText());
                selectedProduct.setCategory(catField.getText());
                selectedProduct.setPrice(Double.parseDouble(priceField.getText().replace(",", ".")));
                try {
                    selectedProduct.setCostPrice(Double.parseDouble(costPriceField.getText().replace(",", ".")));
                } catch (Exception ex) {
                    // If cost price is invalid, use 70% of selling price
                    selectedProduct.setCostPrice(Double.parseDouble(priceField.getText().replace(",", ".")) * 0.7);
                }
                selectedProduct.setStock(Double.parseDouble(stockField.getText().replace(",", ".")));
                try {
                    selectedProduct.setMinStock(Double.parseDouble(minStockField.getText().replace(",", ".")));
                } catch (Exception ex) {
                    selectedProduct.setMinStock(1.0);
                }
                selectedProduct.setWeighted(weightedCheckBox.isSelected());
                service.updateProduct(selectedProduct);
                JOptionPane.showMessageDialog(this, "Produto Atualizado!");
            } else {
                // Create new
                Product p = new Product(
                    barField.getText(),
                    nameField.getText(),
                    catField.getText(),
                    Double.parseDouble(priceField.getText().replace(",", ".")),
                    Double.parseDouble(stockField.getText().replace(",", ".")),
                    new Date()
                );
                try {
                    p.setCostPrice(Double.parseDouble(costPriceField.getText().replace(",", ".")));
                } catch (Exception ex) {
                    // If cost price is invalid, use 70% of selling price
                    p.setCostPrice(Double.parseDouble(priceField.getText().replace(",", ".")) * 0.7);
                }
                p.setWeighted(weightedCheckBox.isSelected());
                try {
                    p.setMinStock(Double.parseDouble(minStockField.getText().replace(",", ".")));
                } catch (Exception ex) {
                    p.setMinStock(1.0);
                }
                service.addProduct(p);
                JOptionPane.showMessageDialog(this, "Produto Salvo!");
            }
            updateTable();
            clearForm();
            barField.requestFocus();
            if (selectedProduct == null) {
                JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso! Você pode cadastrar outro agora.");
            }
        } catch (IllegalStateException ise) {
            JOptionPane.showMessageDialog(this, ise.getMessage(), "Permissão Negada", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro nos dados!");
        }
    }

    private void editProduct() {
        if (selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na lista para editar!");
        } else {
            nameField.requestFocus();
            JOptionPane.showMessageDialog(this, "Você agora pode editar o produto: " + selectedProduct.getName());
        }
    }

    private void deleteProduct() {
        if (selectedProduct == null) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na lista!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Tem certeza que deseja excluir o produto " + selectedProduct.getName() + "?", 
            "Confirmar Exclusão", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteProduct(selectedProduct);
                updateTable();
                clearForm();
            } catch (IllegalStateException ise) {
                JOptionPane.showMessageDialog(this, ise.getMessage(), "Permissão Negada", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedProduct = null;
        barField.setText("");
        nameField.setText("");
        catField.setText("");
        priceField.setText("");
        costPriceField.setText("");
        stockField.setText("");
        fabField.setText("");
        minStockField.setText("");
        locationField.setText("");
        weightedCheckBox.setSelected(false);
    }

    private void openProductRegistrationDialog() {
        // Encontra o Frame pai
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        ProductRegistrationDialog dialog = new ProductRegistrationDialog(parentFrame, service);
        dialog.setVisible(true);
        // Atualiza a tabela após fechar o diálogo
        updateTable();
    }

    private void openProductSearchDialog() {
        // Encontra o Frame pai
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        ProductSearchDialog dialog = new ProductSearchDialog(parentFrame, service);
        dialog.setVisible(true);
    }
}
