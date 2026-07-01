package view;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import model.Product;
import model.Sale;
import model.SaleItem;
import service.SupermarketService;

public class PDVView extends JPanel {
    private SupermarketService service;
    private JTextField barcodeField, qtyField, unitPriceField, totalPriceField;
    private JTextArea receiptArea;
    private JLabel subtotalLabel, productNameLabel, dateLabel, cashierLabel;
    private Sale currentSale;
    private DefaultTableModel itemsModel;
    private JTable itemsTable;

    public PDVView(SupermarketService service) {
        this.service = service;
        this.currentSale = new Sale(service.getSales().size() + 1, service.getCurrentUser());

        setLayout(new BorderLayout());
        setBackground(new Color(230, 230, 230));

        // --- TOP BAR (PDV 001, Vendedor) ---
        add(createTopBar(), BorderLayout.NORTH);

        // --- CENTER PANEL (Layout da Imagem) ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Left: Cupom (Amarelo)
        JPanel receiptPanel = createReceiptPanel();
        gbc.gridx = 0; gbc.weightx = 0.4;
        centerPanel.add(receiptPanel, gbc);

        // Center: Inputs
        JPanel inputsPanel = createInputsPanel();
        gbc.gridx = 1; gbc.weightx = 0.3;
        centerPanel.add(inputsPanel, gbc);

        // Right: Botões (Azul)
        JPanel buttonsPanel = createButtonsPanel();
        gbc.gridx = 2; gbc.weightx = 0.3;
        centerPanel.add(buttonsPanel, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // --- BOTTOM BAR (Venda, Subtotal) ---
        add(createBottomBar(), BorderLayout.SOUTH);

        setupKeyBindings();
        updateReceipt();
        startClock();
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        // F2 - RECEBIMENTO
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "recebimento");
        am.put("recebimento", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showPaymentDialog();
            }
        });

        // F3 - CANCELAMENTO
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "cancelamento");
        am.put("cancelamento", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelSale();
            }
        });

        // F5 - REMOVER
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "remover");
        am.put("remover", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedItem();
            }
        });

        // F6 - LIMPAR
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0), "limpar");
        am.put("limpar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelSale();
            }
        });
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel pdvLabel = new JLabel("PDV", SwingConstants.LEFT);
        pdvLabel.setFont(new Font("Arial", Font.ITALIC | Font.BOLD, 28));
        pdvLabel.setForeground(new Color(30, 58, 138));
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.setOpaque(false);
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        cashierLabel = new JLabel("  |  Vendedor: " + service.getCurrentUser().getUsername() + "  |  PDV 001", SwingConstants.RIGHT);
        cashierLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(dateLabel);
        infoPanel.add(cashierLabel);
        
        bar.add(pdvLabel, BorderLayout.WEST);
        bar.add(infoPanel, BorderLayout.EAST);
        return bar;
    }

    private JPanel createReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(254, 249, 195));
        panel.setBorder(new LineBorder(Color.GRAY, 2));
        
        // --- Painel da LOGO da Padaria "Ateliê dos Pães"
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                setBackground(new Color(254, 249, 195));
                int centerX = getWidth() / 2;
                
                // --- COR MARROM DA PADARIA
                Color corMarrom = new Color(101, 67, 33);
                Color corMarromClaro = new Color(160, 120, 80);
                Color corBege = new Color(245, 235, 215);
                
                // --- DESENHAR PÃO NO CENTRO
                // Corpo do pão (oval)
                g2d.setColor(corMarromClaro);
                g2d.fillOval(centerX - 50, 15, 100, 70);
                
                // Textura do pão (listras)
                g2d.setColor(corMarrom);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawArc(centerX - 30, 20, 60, 50, 0, 180);
                g2d.drawArc(centerX - 35, 30, 70, 40, 0, 180);
                
                // --- TRIGO (esquerda)
                g2d.setColor(corMarrom);
                g2d.setStroke(new BasicStroke(2));
                // Talho do trigo
                g2d.drawLine(centerX - 70, 50, centerX - 85, 30);
                g2d.drawLine(centerX - 70, 50, centerX - 80, 55);
                g2d.drawLine(centerX - 70, 50, centerX - 85, 70);
                // Grãos do trigo
                g2d.fillOval(centerX - 78, 28, 6, 6);
                g2d.fillOval(centerX - 75, 35, 6, 6);
                g2d.fillOval(centerX - 82, 40, 6, 6);
                
                // --- TRIGO (direita)
                g2d.drawLine(centerX + 70, 50, centerX + 85, 30);
                g2d.drawLine(centerX + 70, 50, centerX + 80, 55);
                g2d.drawLine(centerX + 70, 50, centerX + 85, 70);
                g2d.fillOval(centerX + 75, 28, 6, 6);
                g2d.fillOval(centerX + 78, 35, 6, 6);
                g2d.fillOval(centerX + 73, 40, 6, 6);
                
                // --- TEXTO "ATELIÊ dos Pães"
                g2d.setColor(corMarrom);
                // "ATELIÊ" - fonte grande
                g2d.setFont(new Font("Serif", Font.BOLD, 32));
                FontMetrics fm1 = g2d.getFontMetrics();
                String textAtelie = "ATELIÊ";
                g2d.drawString(textAtelie, centerX - fm1.stringWidth(textAtelie)/2, 90);
                
                // "dos Pães" - fonte cursiva menor
                g2d.setFont(new Font("Serif", Font.ITALIC, 20));
                FontMetrics fm2 = g2d.getFontMetrics();
                String textPao = "dos Pães";
                g2d.drawString(textPao, centerX - fm2.stringWidth(textPao)/2, 110);
                
                // --- ROLO DE MASSA (abaixo)
                g2d.setColor(corMarromClaro);
                g2d.fillRect(centerX - 40, 118, 80, 12);
                g2d.setColor(corMarrom);
                g2d.fillOval(centerX - 45, 115, 12, 18);
                g2d.fillOval(centerX + 33, 115, 12, 18);
                
                // --- Linha separadora
                g2d.setColor(Color.GRAY);
                g2d.drawLine(20, 138, getWidth()-20, 138);
            }
        };
        logoPanel.setPreferredSize(new Dimension(0, 145));
        logoPanel.setBackground(new Color(254, 249, 195));
        
        // Painel do cupom
        receiptArea = new JTextArea();
        receiptArea.setBackground(new Color(254, 249, 195));
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setEditable(false);
        receiptArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(null);
        
        panel.add(logoPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createInputsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 20, 0, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Product Name Label
        productNameLabel = new JLabel("CAIXA LIVRE", SwingConstants.CENTER);
        productNameLabel.setFont(new Font("Arial", Font.BOLD, 22));
        productNameLabel.setForeground(Color.WHITE);
        productNameLabel.setBackground(new Color(30, 58, 138));
        productNameLabel.setOpaque(true);
        productNameLabel.setPreferredSize(new Dimension(0, 60));
        productNameLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(productNameLabel, gbc);

        // Input Fields
        barcodeField = new JTextField();
        qtyField = new JTextField("1");
        unitPriceField = new JTextField();
        totalPriceField = new JTextField();
        
        unitPriceField.setEditable(false);
        totalPriceField.setEditable(false);
        
        gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(createStyledFieldGroup("CÓDIGO", barcodeField), gbc);
        
        gbc.gridy = 2;
        panel.add(createStyledFieldGroup("QUANTIDADE", qtyField), gbc);
        
        gbc.gridy = 3;
        panel.add(createStyledFieldGroup("PREÇO UNITÁRIO", unitPriceField), gbc);
        
        gbc.gridy = 4;
        panel.add(createStyledFieldGroup("PREÇO TOTAL", totalPriceField), gbc);

        // Key Bindings
        barcodeField.addActionListener(e -> processBarcode());
        qtyField.addActionListener(e -> processBarcode());

        return panel;
    }

    private JPanel createStyledFieldGroup(String label, JTextField tf) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setForeground(new Color(80, 80, 80));
        
        tf.setFont(new Font("Arial", Font.BOLD, 20));
        tf.setHorizontalAlignment(JTextField.RIGHT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(150, 150, 150), 2),
            new EmptyBorder(8, 10, 8, 10)
        ));
        
        p.add(l, BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        return p;
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Buttons
        addActionButton(panel, gbc, "F2\nRECEBIMENTO", 0, 0, new Color(76, 175, 80), e -> showPaymentDialog());
        addActionButton(panel, gbc, "F3\nCANCELAMENTO", 1, 0, new Color(244, 67, 54), e -> cancelSale());
        addActionButton(panel, gbc, "F5\nREMOVER", 2, 0, new Color(255, 193, 7), e -> removeSelectedItem());
        addActionButton(panel, gbc, "F6\nLIMPAR", 3, 0, new Color(158, 158, 158), e -> cancelSale());

        return panel;
    }

    private void addActionButton(JPanel parent, GridBagConstraints gbc, String text, int gridy, int gridx, Color color, ActionListener action) {
        final Color buttonColor = color;
        
        JButton btn = new JButton("<html><center>" + text.replace("\n", "<br>") + "</center></html>") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient bonito
                GradientPaint gp = new GradientPaint(0, 0, buttonColor.brighter(), 0, getHeight(), buttonColor.darker());
                g2d.setPaint(gp);
                g2d.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
                
                // Efeito gloss
                g2d.setColor(new Color(255,255,255,40));
                g2d.fillRoundRect(5, 5, getWidth()-10, getHeight()/3, 10, 10);
                
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.addActionListener(action);

        gbc.gridx = gridx; gbc.gridy = gridy;
        parent.add(btn, gbc);
    }

    private JPanel createBottomBar() {
        JPanel bar = new JPanel(new GridLayout(1, 2));
        bar.setPreferredSize(new Dimension(0, 80));
        
        JLabel vendaLabel = new JLabel("Venda", SwingConstants.CENTER);
        vendaLabel.setFont(new Font("Arial", Font.BOLD, 32));
        vendaLabel.setForeground(Color.WHITE);
        vendaLabel.setBackground(new Color(30, 58, 138));
        vendaLabel.setOpaque(true);
        
        JPanel subtotalPanel = new JPanel(new BorderLayout());
        subtotalPanel.setBackground(new Color(30, 58, 138));
        
        JLabel stText = new JLabel("Subtotal", SwingConstants.RIGHT);
        stText.setForeground(Color.WHITE);
        stText.setFont(new Font("Arial", Font.BOLD, 14));
        stText.setBorder(new EmptyBorder(5, 0, 0, 20));
        
        subtotalLabel = new JLabel("R$ 0,00", SwingConstants.RIGHT);
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 48));
        subtotalLabel.setForeground(Color.WHITE);
        subtotalLabel.setOpaque(false);
        subtotalLabel.setBorder(new EmptyBorder(0, 0, 10, 20));
        
        subtotalPanel.add(stText, BorderLayout.NORTH);
        subtotalPanel.add(subtotalLabel, BorderLayout.CENTER);

        bar.add(vendaLabel);
        bar.add(subtotalPanel);
        return bar;
    }

    private void processBarcode() {
        String code = barcodeField.getText();
        Product p = service.getProductByBarcode(code);
        
        if (p != null) {
            double qty = 1.0;
            if (p.isWeighted()) {
                String input = JOptionPane.showInputDialog(this, 
                    "PRODUTO PESÁVEL: " + p.getName() + "\nInforme o peso (kg):", 
                    "Balança", JOptionPane.QUESTION_MESSAGE);
                if (input == null || input.isEmpty()) {
                    barcodeField.requestFocus();
                    return;
                }
                try {
                    qty = Double.parseDouble(input.replace(",", "."));
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Peso inválido!");
                    barcodeField.requestFocus();
                    return;
                }
            } else {
                try {
                    qty = Double.parseDouble(qtyField.getText().replace(",", "."));
                } catch(Exception e) {
                    qty = 1.0;
                }
            }

            addItemToSale(p, qty);
            barcodeField.setText("");
            qtyField.setText("1");
            barcodeField.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this, "Produto não encontrado!");
            barcodeField.setText("");
            barcodeField.requestFocus();
        }
    }

    private void addItemToSale(Product p, double qty) {
        currentSale.addItem(p, qty);
        productNameLabel.setText(p.getName().toUpperCase());
        unitPriceField.setText(String.format("%.2f", p.getPrice()));
        totalPriceField.setText(String.format("%.2f", p.getPrice() * qty));
        updateReceipt();
    }

    private void removeSelectedItem() {
        if(currentSale.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum item para remover!");
            return;
        }
        
        Object[] options = currentSale.getItems().stream()
            .map(item -> item.getProduct().getName() + " (x" + 
                (item.getProduct().isWeighted() ? String.format("%.3f", item.getQuantity()) + "kg" : String.format("%.0f", item.getQuantity())) + ")")
            .toArray();
        
        String selected = (String) JOptionPane.showInputDialog(this, 
            "Selecione o item para remover:", 
            "Remover Item", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        
        if(selected != null) {
            for(int i = 0; i < currentSale.getItems().size(); i++) {
                SaleItem item = currentSale.getItems().get(i);
                String desc = item.getProduct().getName() + " (x" + 
                    (item.getProduct().isWeighted() ? String.format("%.3f", item.getQuantity()) + "kg" : String.format("%.0f", item.getQuantity())) + ")";
                
                if(selected.equals(desc)) {
                    currentSale.getItems().remove(i);
                    updateReceipt();
                    break;
                }
            }
        }
    }

    private void showPaymentDialog() {
        if (currentSale.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione itens para finalizar a venda!");
            return;
        }

        JDialog paymentDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Forma de Pagamento", true);
        paymentDialog.setLayout(new BorderLayout());
        paymentDialog.setSize(500, 350);
        paymentDialog.setLocationRelativeTo(this);
        paymentDialog.getContentPane().setBackground(Color.WHITE);

        // Total Panel
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(new Color(30, 58, 138));
        totalPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel totalText = new JLabel("Total da Venda", SwingConstants.CENTER);
        totalText.setForeground(Color.BLACK);
        totalText.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel totalValue = new JLabel(String.format("R$ %.2f", currentSale.getTotal()), SwingConstants.CENTER);
        totalValue.setForeground(Color.BLACK);
        totalValue.setFont(new Font("Arial", Font.BOLD, 36));
        totalPanel.add(totalText, BorderLayout.NORTH);
        totalPanel.add(totalValue, BorderLayout.CENTER);
        paymentDialog.add(totalPanel, BorderLayout.NORTH);

        // Payment Options
        JPanel optionsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        optionsPanel.setBackground(Color.WHITE);
        optionsPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        final String[] selectedMethod = {null};

        JButton dinheiroBtn = createPaymentButton("💵 DINHEIRO", new Color(76, 175, 80), e -> {
            selectedMethod[0] = "DINHEIRO";
            showMoneyDialog(paymentDialog);
        });
        JButton cartaoBtn = createPaymentButton("💳 CARTÃO (Crédito/Débito)", new Color(33, 150, 243), e -> {
            selectedMethod[0] = "CARTÃO";
            finalizeWithPayment(paymentDialog, "CARTÃO", 0);
        });
        JButton pixBtn = createPaymentButton("📱 PIX", new Color(156, 39, 176), e -> {
            selectedMethod[0] = "PIX";
            showPixDialog(paymentDialog);
        });

        optionsPanel.add(dinheiroBtn);
        optionsPanel.add(cartaoBtn);
        optionsPanel.add(pixBtn);
        paymentDialog.add(optionsPanel, BorderLayout.CENTER);

        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setBackground(new Color(244, 67, 54));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> paymentDialog.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(cancelBtn);
        paymentDialog.add(btnPanel, BorderLayout.SOUTH);

        paymentDialog.setVisible(true);
    }

    private JButton createPaymentButton(String text, Color color, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 22));
        btn.setBackground(color);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(color.darker(), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        btn.addActionListener(action);
        return btn;
    }

    private void showMoneyDialog(JDialog parent) {
        JDialog moneyDialog = new JDialog(parent, "Pagamento em Dinheiro", true);
        moneyDialog.setLayout(new BorderLayout());
        moneyDialog.setSize(400, 250);
        moneyDialog.setLocationRelativeTo(parent);
        moneyDialog.getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel totalLabel = new JLabel("Total: " + String.format("R$ %.2f", currentSale.getTotal()));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 22));
        totalLabel.setForeground(Color.BLACK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(totalLabel, gbc);

        JLabel payLabel = new JLabel("Valor Pago:");
        payLabel.setFont(new Font("Arial", Font.BOLD, 18));
        payLabel.setForeground(Color.BLACK);
        gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(payLabel, gbc);

        JTextField payField = new JTextField();
        payField.setFont(new Font("Arial", Font.BOLD, 26));
        payField.setForeground(Color.BLACK);
        gbc.gridx = 1;
        panel.add(payField, gbc);

        JLabel changeLabel = new JLabel("Troco: R$ 0,00");
        changeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        changeLabel.setForeground(Color.BLACK);
        gbc.gridy = 2; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(changeLabel, gbc);

        payField.addActionListener(e -> {
            try {
                double paid = Double.parseDouble(payField.getText().replace(",", "."));
                double change = paid - currentSale.getTotal();
                changeLabel.setForeground(Color.BLACK);
                if (change < 0) {
                    changeLabel.setText(String.format("Troco: R$ %.2f (Faltando!)", change));
                } else {
                    changeLabel.setText(String.format("Troco: R$ %.2f", change));
                }
            } catch (Exception ex) {
                changeLabel.setText("Troco: R$ 0,00");
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(Color.WHITE);
        
        JButton confirmBtn = new JButton("Confirmar");
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 14));
        confirmBtn.setBackground(new Color(76, 175, 80));
        confirmBtn.setForeground(Color.BLACK);
        confirmBtn.setFocusPainted(false);
        confirmBtn.addActionListener(e -> {
            try {
                double paid = Double.parseDouble(payField.getText().replace(",", "."));
                if(paid >= currentSale.getTotal()) {
                    double change = paid - currentSale.getTotal();
                    finalizeWithPayment(moneyDialog, "DINHEIRO", change);
                    moneyDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(moneyDialog, "Valor insuficiente!");
                }
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(moneyDialog, "Informe o valor pago!");
            }
        });
        
        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setBackground(new Color(158, 158, 158));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> moneyDialog.dispose());
        
        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        gbc.gridy = 3;
        panel.add(btnPanel, gbc);

        moneyDialog.add(panel, BorderLayout.CENTER);
        payField.requestFocus();
        moneyDialog.setVisible(true);
    }

    private void showPixDialog(JDialog parent) {
        JDialog pixDialog = new JDialog(parent, "Pagamento via PIX", true);
        pixDialog.setLayout(new BorderLayout());
        pixDialog.setSize(400, 250);
        pixDialog.setLocationRelativeTo(parent);
        pixDialog.getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel totalLabel = new JLabel("Total: " + String.format("R$ %.2f", currentSale.getTotal()));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 22));
        totalLabel.setForeground(Color.BLACK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(totalLabel, gbc);

        JLabel infoLabel = new JLabel("Confirme o pagamento via PIX", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        infoLabel.setForeground(Color.BLACK);
        gbc.gridy = 1;
        panel.add(infoLabel, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(Color.WHITE);
        
        JButton confirmBtn = new JButton("Confirmar Pagamento");
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 14));
        confirmBtn.setBackground(new Color(76, 175, 80));
        confirmBtn.setForeground(Color.BLACK);
        confirmBtn.setFocusPainted(false);
        confirmBtn.addActionListener(e -> {
            finalizeWithPayment(pixDialog, "PIX", 0);
            pixDialog.dispose();
        });
        
        JButton cancelBtn = new JButton("Cancelar");
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 14));
        cancelBtn.setBackground(new Color(158, 158, 158));
        cancelBtn.setForeground(Color.BLACK);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> pixDialog.dispose());
        
        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        gbc.gridy = 2;
        panel.add(btnPanel, gbc);

        pixDialog.add(panel, BorderLayout.CENTER);
        pixDialog.setVisible(true);
    }

    private void finalizeWithPayment(JDialog paymentDialog, String method, double change) {
        currentSale.setPaymentMethod(method);
        service.registerSale(currentSale);
        
        // Mensagem final com textos em preto
        String message = "<html><body style='width: 300px; padding: 10px;'>" +
            "<h2 style='color: #000000; margin-bottom: 15px;'>Venda Finalizada!</h2>" +
            "<p style='font-size: 14px; color: #000000;'>Forma de Pagamento: <b style='font-size: 18px;'>" + method + "</b></p>";
        
        if (change > 0) {
            message += "<p style='font-size: 14px; color: #000000;'>Troco: <b style='font-size: 18px;'>R$ " + String.format("%.2f", change) + "</b></p>";
        }
        
        message += "<hr><p style='text-align: center; margin-top: 15px; font-weight: bold; color: #000000;'>Obrigado pela Preferência!</p>" +
            "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Venda Concluída", JOptionPane.INFORMATION_MESSAGE);
        
        if (paymentDialog != null) {
            if (paymentDialog.getOwner() instanceof JDialog) {
                ((JDialog) paymentDialog.getOwner()).dispose();
            }
            paymentDialog.dispose();
        }
        cancelSale();
    }

    private void printQuotation() {
        if(currentSale.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione itens para gerar orçamento!");
            return;
        }
        JOptionPane.showMessageDialog(this, 
            "Orçamento Gerado!\nTotal: " + String.format("R$ %.2f", currentSale.getTotal()), 
            "Orçamento", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelSale() {
        currentSale = new Sale(service.getSales().size() + 1, service.getCurrentUser());
        productNameLabel.setText("CAIXA LIVRE");
        unitPriceField.setText("");
        totalPriceField.setText("");
        barcodeField.setText("");
        qtyField.setText("1");
        updateReceipt();
        barcodeField.requestFocus();
    }

    private void updateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("      DADOS DA EMPRESA\n");
        sb.append("      CUPOM NÃO FISCAL\n");
        sb.append("------------------------------\n");
        sb.append("ITEM CÓD DESCRIÇÃO QTD VL UN VL ITEM\n");
        sb.append("------------------------------\n");
        
        int i = 1;
        for (SaleItem item : currentSale.getItems()) {
            String qtyStr = item.getProduct().isWeighted() ? 
                String.format("%.3fkg", item.getQuantity()) : 
                String.format("%.0f", item.getQuantity());

            sb.append(String.format("%03d %s %-10s %s %.2f %.2f\n", 
                i++, 
                item.getProduct().getBarcode().substring(Math.max(0, item.getProduct().getBarcode().length()-4)),
                item.getProduct().getName(),
                qtyStr,
                item.getUnitPrice(),
                item.getSubtotal()));
        }
        
        sb.append("\n------------------------------\n");
        sb.append(String.format("TOTAL: R$ %.2f\n", currentSale.getTotal()));
        
        receiptArea.setText(sb.toString());
        subtotalLabel.setText(String.format("R$ %.2f", currentSale.getTotal()));
    }

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            dateLabel.setText(sdf.format(new Date()));
        });
        timer.start();
    }
}
