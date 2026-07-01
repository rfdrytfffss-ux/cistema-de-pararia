package service;

import java.util.List;
import model.*;
import util.DatabaseManager;

public class SupermarketService {
    private List<Product> products;
    private List<User> users;
    private List<Client> clients;
    private List<Sale> sales;
    private User currentUser;

    public SupermarketService() {
        DatabaseManager.init();
        products = DatabaseManager.loadList("products.dat");
        // Ensure products loaded from older serialized data have a sensible minStock
        boolean updated = false;
        for (Product p : products) {
            try {
                if (p.getMinStock() <= 0) {
                    p.setMinStock(1.0);
                    updated = true;
                }
            } catch (Exception ex) {
                // ignore if product doesn't have minStock (older class), set via reflection-safe fallback
                try { p.setMinStock(1.0); updated = true; } catch (Exception e) { }
            }
        }
        if (updated) saveProducts();
        users = DatabaseManager.loadList("users.dat");
        clients = DatabaseManager.loadList("clients.dat");
        sales = DatabaseManager.loadList("sales.dat");

        if (users.isEmpty()) {
            users.add(new User("admin", "admin", User.Role.ADMIN));
            users.add(new User("caixa", "caixa", User.Role.CASHIER));
            saveUsers();
        }
        currentUser = users.get(0); // Default to admin until login is performed
        
        if (products.isEmpty()) {
            initSampleProducts();
        }
    }

    private void initSampleProducts() {
        products.add(new Product("7891000123456", "Arroz Branco 5kg", "Mercearia", 29.90, 150.0, null));
        products.add(new Product("7891000123457", "Feijão Preto 1kg", "Mercearia", 8.90, 300.0, null));
        products.add(new Product("7891000123458", "Macarrão Espaguete 500g", "Mercearia", 4.50, 400.0, null));
        products.add(new Product("7891000123459", "Leite Longa Vida 1L", "Bebidas", 5.99, 200.0, null));
        products.add(new Product("7891000123460", "Pão de Forma 400g", "Padaria", 7.50, 100.0, null));
        products.add(new Product("7891000123461", "Margarina 500g", "Laticínios", 6.90, 150.0, null));
        products.add(new Product("7891000123462", "Açúcar Refinado 1kg", "Mercearia", 5.49, 250.0, null));
        products.add(new Product("7891000123463", "Café Torrado 500g", "Mercearia", 18.90, 80.0, null));
        products.add(new Product("7891000123464", "Óleo de Soja 900ml", "Mercearia", 8.90, 120.0, null));
        products.add(new Product("7891000123465", "Sabão em Pó 1kg", "Limpeza", 12.90, 90.0, null));
        products.add(new Product("7891000123466", "Suco de Laranja 1L", "Bebidas", 6.90, 180.0, null));
        products.add(new Product("7891000123467", "Queijo Mussarela 500g", "Laticínios", 22.50, 60.0, null));
        products.add(new Product("7891000123468", "Refrigerante Cola 2L", "Bebidas", 9.90, 110.0, null));
        products.add(new Product("7891000123469", "Sabonete 90g", "Higiene", 2.99, 200.0, null));
        products.add(new Product("7891000123470", "Pasta de Dente 90g", "Higiene", 4.50, 160.0, null));
        
        // Adicionando produtos de balança
        Product p1 = new Product("101", "Maçã Fuji kg", "Hortifruti", 9.50, 50.0, null);
        p1.setWeighted(true);
        products.add(p1);
        
        Product p2 = new Product("102", "Banana Prata kg", "Hortifruti", 6.90, 40.0, null);
        p2.setWeighted(true);
        products.add(p2);
        
        saveProducts();
    }

    // Auth
    public boolean login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                currentUser = u;
                return true;
            }
        }
        return false;
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }

    // Products
    public List<Product> getProducts() { return products; }
    private void ensureAdmin() {
        if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException("Apenas ADMIN pode realizar esta operação");
        }
    }

    public void addProduct(Product p) {
        ensureAdmin();
        products.add(p);
        saveProducts();
    }
    public void updateProduct(Product p) {
        ensureAdmin();
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getBarcode().equals(p.getBarcode())) {
                products.set(i, p);
                saveProducts();
                return;
            }
        }
    }
    public void deleteProduct(Product p) {
        ensureAdmin();
        products.remove(p);
        saveProducts();
    }
    public Product getProductByBarcode(String barcode) {
        return products.stream().filter(p -> p.getBarcode().equals(barcode)).findFirst().orElse(null);
    }
    public void saveProducts() { DatabaseManager.saveList("products.dat", products); }

    // Sales
    public void registerSale(Sale sale) {
        sales.add(sale);
        DatabaseManager.saveList("sales.dat", sales);
        // Update stock
        for (SaleItem item : sale.getItems()) {
            Product p = item.getProduct();
            p.setStock(p.getStock() - item.getQuantity());
        }
        saveProducts();
    }

    public List<Sale> getSales() { return sales; }
    public void clearSales() { 
        sales.clear();
        DatabaseManager.saveList("sales.dat", sales);
    }

    // Users
    public void addUser(User u) {
        if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException("Apenas ADMIN pode cadastrar usuários");
        }
        users.add(u);
        saveUsers();
    }
    public void saveUsers() { DatabaseManager.saveList("users.dat", users); }
    public List<User> getUsers() { return users; }
}
