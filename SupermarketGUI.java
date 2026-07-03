import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SupermarketGUI extends JFrame {
    private Inventory inventory;
    private Cart cart;
    private JTable inventoryTable;
    private JTextArea cartArea;
    private JLabel totalLabel;

    public SupermarketGUI() {
        inventory = new Inventory();
        cart = new Cart();

        setTitle("Supermercado Trae - Sistema de Vendas");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- PAINEL SUPERIOR: TÍTULO ---
        JLabel titleLabel = new JLabel("SUPERMERCADO TRAE", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // --- PAINEL CENTRAL: ESTOQUE E CARRINHO ---
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Lado Esquerdo: Estoque
        JPanel inventoryPanel = new JPanel(new BorderLayout());
        inventoryPanel.setBorder(BorderFactory.createTitledBorder("Produtos Disponíveis"));
        
        String[] columns = {"ID", "Nome", "Preço", "Estoque"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        inventoryTable = new JTable(tableModel);
        updateInventoryTable();
        
        inventoryPanel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        
        JButton addToCartButton = new JButton("Adicionar ao Carrinho");
        addToCartButton.addActionListener(e -> addToCartAction());
        inventoryPanel.add(addToCartButton, BorderLayout.SOUTH);

        // Lado Direito: Carrinho
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Seu Carrinho"));
        
        cartArea = new JTextArea();
        cartArea.setEditable(false);
        cartPanel.add(new JScrollPane(cartArea), BorderLayout.CENTER);
        
        totalLabel = new JLabel("Total: R$ 0,00", JLabel.RIGHT);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cartPanel.add(totalLabel, BorderLayout.SOUTH);

        mainPanel.add(inventoryPanel);
        mainPanel.add(cartPanel);
        add(mainPanel, BorderLayout.CENTER);

        // --- PAINEL INFERIOR: BOTÕES DE AÇÃO ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton checkoutButton = new JButton("Finalizar Compra");
        JButton clearCartButton = new JButton("Limpar Carrinho");
        
        checkoutButton.setBackground(new Color(46, 204, 113));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setOpaque(true);
        checkoutButton.setBorderPainted(false);

        checkoutButton.addActionListener(e -> checkoutAction());
        clearCartButton.addActionListener(e -> clearCartAction());

        actionPanel.add(clearCartButton);
        actionPanel.add(checkoutButton);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void updateInventoryTable() {
        DefaultTableModel model = (DefaultTableModel) inventoryTable.getModel();
        model.setRowCount(0);
        for (Product p : inventory.getProducts()) {
            model.addRow(new Object[]{p.getId(), p.getName(), String.format("R$ %.2f", p.getPrice()), p.getQuantity()});
        }
    }

    private void updateCartDisplay() {
        if (cart.isEmpty()) {
            cartArea.setText("O carrinho está vazio.");
            totalLabel.setText("Total: R$ 0,00");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Resumo do Pedido:\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-20s | %-5s | %-10s\n", "Produto", "Qtd", "Subtotal"));
        sb.append("------------------------------------------\n");

        for (java.util.Map.Entry<Product, Integer> entry : cart.getItems().entrySet()) {
            Product p = entry.getKey();
            int qty = entry.getValue();
            sb.append(String.format("%-20s | %-5d | R$ %8.2f\n", 
                p.getName(), qty, p.getPrice() * qty));
        }

        sb.append("------------------------------------------\n");
        cartArea.setText(sb.toString());
        totalLabel.setText(String.format("Total: R$ %.2f", cart.calculateTotal()));
    }

    private void addToCartAction() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return;
        }

        int productId = (int) inventoryTable.getValueAt(selectedRow, 0);
        Product p = inventory.getProductById(productId);

        String input = JOptionPane.showInputDialog(this, "Quantidade de " + p.getName() + ":", "1");
        if (input == null) return;

        try {
            int qty = Integer.parseInt(input);
            if (qty <= 0) throw new NumberFormatException();

            if (inventory.updateStock(productId, qty)) {
                cart.addProduct(p, qty);
                updateInventoryTable();
                updateCartDisplay();
                JOptionPane.showMessageDialog(this, "Produto adicionado!");
            } else {
                JOptionPane.showMessageDialog(this, "Estoque insuficiente!", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkoutAction() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O carrinho está vazio.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            String.format("Total: R$ %.2f\nConfirmar pagamento?", cart.calculateTotal()), 
            "Finalizar Compra", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Compra realizada com sucesso!\nObrigado por comprar no Supermercado Trae.");
            cart.clear();
            updateCartDisplay();
        }
    }

    private void clearCartAction() {
        // Para simplificar, limpar o carrinho não devolve os itens ao estoque nesta versão simples
        // Em um sistema real, você precisaria estornar o estoque.
        cart.clear();
        updateCartDisplay();
        JOptionPane.showMessageDialog(this, "Carrinho limpo.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SupermarketGUI().setVisible(true);
        });
    }
}
