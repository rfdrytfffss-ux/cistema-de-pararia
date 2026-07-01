import java.util.Scanner;

public class SupermarketApp {
    private static Inventory inventory = new Inventory();
    private static Cart cart = new Cart();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("========================================");
        System.out.println("   BEM-VINDO AO SUPERMERCADO TRAE!      ");
        System.out.println("========================================");

        while (running) {
            System.out.println("\nESCOLHA UMA OPÇÃO:");
            System.out.println("1. Ver Estoque");
            System.out.println("2. Adicionar ao Carrinho");
            System.out.println("3. Ver Carrinho");
            System.out.println("4. Finalizar Compra");
            System.out.println("5. Sair");
            System.out.print("Opção: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, digite um número válido.");
                continue;
            }

            switch (choice) {
                case 1:
                    inventory.displayInventory();
                    break;
                case 2:
                    addToCart();
                    break;
                case 3:
                    cart.displayCart();
                    break;
                case 4:
                    checkout();
                    break;
                case 5:
                    running = false;
                    System.out.println("Obrigado por comprar conosco! Até logo.");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void addToCart() {
        inventory.displayInventory();
        System.out.print("\nDigite o ID do produto que deseja: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
            return;
        }

        Product p = inventory.getProductById(id);
        if (p == null) {
            System.out.println("Produto não encontrado.");
            return;
        }

        System.out.print("Digite a quantidade: ");
        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Quantidade inválida.");
            return;
        }

        if (qty <= 0) {
            System.out.println("A quantidade deve ser maior que zero.");
            return;
        }

        if (inventory.updateStock(id, qty)) {
            cart.addProduct(p, qty);
            System.out.println("Produto adicionado ao carrinho com sucesso!");
        } else {
            System.out.println("Erro: Estoque insuficiente!");
        }
    }

    private static void checkout() {
        if (cart.isEmpty()) {
            System.out.println("O carrinho está vazio. Adicione itens antes de finalizar.");
            return;
        }

        cart.displayCart();
        System.out.println("\nConfirmar compra? (S/N)");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("S")) {
            System.out.println("Processando pagamento...");
            System.out.println("Compra realizada com sucesso!");
            System.out.printf("Total pago: R$ %.2f\n", cart.calculateTotal());
            cart.clear();
        } else {
            System.out.println("Compra cancelada.");
        }
    }
}
