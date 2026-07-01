import java.util.HashMap;
import java.util.Map;

public class Cart {
    private Map<Product, Integer> items;

    public Cart() {
        this.items = new HashMap<>();
    }

    public void addProduct(Product product, int quantity) {
        items.put(product, items.getOrDefault(product, 0) + quantity);
    }

    public double calculateTotal() {
        double total = 0;
        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    public void displayCart() {
        if (items.isEmpty()) {
            System.out.println("\nSeu carrinho está vazio.");
            return;
        }
        System.out.println("\n--- SEU CARRINHO ---");
        for (Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product p = entry.getKey();
            int qty = entry.getValue();
            System.out.printf("%-15s | Qtd: %d | Subtotal: R$ %6.2f\n", p.getName(), qty, p.getPrice() * qty);
        }
        System.out.printf("TOTAL: R$ %6.2f\n", calculateTotal());
        System.out.println("--------------------");
    }

    public Map<Product, Integer> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
