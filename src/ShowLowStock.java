import service.SupermarketService;
import model.Product;

public class ShowLowStock {
    public static void main(String[] args) {
        SupermarketService svc = new SupermarketService();
        System.out.println("Produtos e alerta (estoque <= minStock):");
        for (Product p : svc.getProducts()) {
            System.out.printf("%s | estoque=%.2f | minStock=%.2f | low=%b\n",
                p.getName(), p.getStock(), p.getMinStock(), p.isLowStock());
        }
    }
}
