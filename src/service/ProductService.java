package service;

import dao.ProductDAO;
import java.sql.SQLException;
import java.util.List;
import model.Product;

public class ProductService {
    private ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    public List<Product> getAllProducts() throws SQLException {
        return productDAO.findAll();
    }

    public Product getProductById(String id) throws SQLException {
        return productDAO.findById(id);
    }

    public List<Product> searchProducts(String keyword) throws SQLException {
        return productDAO.search(keyword);
    }

    public List<Product> filterProducts(String nameKeyword, double minPrice, double maxPrice) throws SQLException {
        return productDAO.filter(nameKeyword, minPrice, maxPrice);
    }

    public boolean addProduct(Product product) throws SQLException {
        if (productDAO.findById(product.getId()) != null) {
            return false;
        }
        return productDAO.insert(product);
    }

    public boolean updateProduct(Product updated) throws SQLException {
        if (productDAO.findById(updated.getId()) == null) {
            return false;
        }
        return productDAO.update(updated);
    }

    public boolean deleteProduct(String id) throws SQLException {
        return productDAO.delete(id);
    }
}