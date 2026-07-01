import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<Product> products;

    public Inventory() {
        this.products = new ArrayList<>();
        initializeDefaultProducts();
    }

    private void initializeDefaultProducts() {
        products.add(new Product(1, "Arroz 5kg", 25.50, 50));
        products.add(new Product(2, "Feijão 1kg", 8.90, 100));
        products.add(new Product(3, "Macarrão 500g", 4.50, 200));
        products.add(new Product(4, "Leite 1L", 5.20, 150));
        products.add(new Product(5, "Açúcar 1kg", 4.30, 80));
        products.add(new Product(6, "Óleo 900ml", 7.50, 60));
        products.add(new Product(7, "Café 500g", 15.90, 40));
        products.add(new Product(8, "Biscoito", 3.20, 120));
    }

    public List<Product> getProducts() {
        return products;
    }

    public Product getProductById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public void displayInventory() {
        System.out.println("\n--- ESTOQUE DO SUPERMERCADO ---");
        for (Product p : products) {
            System.out.println(p);
        }
        System.out.println("-------------------------------");
    }

    public boolean updateStock(int id, int quantityToReduce) {
        Product p = getProductById(id);
        if (p != null && p.getQuantity() >= quantityToReduce) {
            p.setQuantity(p.getQuantity() - quantityToReduce);
            return true;
        }
        return false;
    }
}
