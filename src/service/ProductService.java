package service;

import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductService {
    private List<Product> products;

    public ProductService() {
        this.products = new ArrayList<>();
        seedProducts();
    }

    private void seedProducts() {
        products.add(new Product("G01", "Nike Air Force 1", "Nike", 41, 2500000, 15));
        products.add(new Product("G02", "Adidas Ultraboost", "Adidas", 42, 3200000, 10));
        products.add(new Product("G03", "Biti's Hunter X", "Biti's", 40, 950000, 25));
        products.add(new Product("G04", "Dep Crocs Classic", "Crocs", 39, 1100000, 20));
        products.add(new Product("G05", "Converse Chuck 70", "Converse", 41, 1650000, 12));
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product getProductById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> result = new ArrayList<>();
        String kw = keyword.toLowerCase();
        for (Product p : products) {
            if (p.getId().toLowerCase().contains(kw) ||
                p.getName().toLowerCase().contains(kw) ||
                p.getBrand().toLowerCase().contains(kw)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Product> filterProducts(String nameKeyword, double minPrice, double maxPrice) {
        List<Product> result = new ArrayList<>();
        String kw = nameKeyword.toLowerCase();
        for (Product p : products) {
            boolean matchName = kw.isEmpty() || p.getName().toLowerCase().contains(kw);
            boolean matchPrice = p.getPrice() >= minPrice && p.getPrice() <= maxPrice;
            if (matchName && matchPrice) {
                result.add(p);
            }
        }
        return result;
    }

    public boolean addProduct(Product product) {
        if (getProductById(product.getId()) != null) {
            return false;
        }
        products.add(product);
        return true;
    }

    public boolean updateProduct(Product updated) {
        Product existing = getProductById(updated.getId());
        if (existing == null) {
            return false;
        }
        existing.setName(updated.getName());
        existing.setBrand(updated.getBrand());
        existing.setSize(updated.getSize());
        existing.setPrice(updated.getPrice());
        existing.setStockQuantity(updated.getStockQuantity());
        return true;
    }

    public boolean deleteProduct(String id) {
        Product existing = getProductById(id);
        if (existing == null) {
            return false;
        }
        return products.remove(existing);
    }
}