package model;

public class Product {
    private String id;
    private String name;
    private String brand;
    private int size;
    private double price;
    private int stockQuantity;

    public Product(String id, String name, String brand, int size, double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.size = size;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @Override
    public String toString() {
        return String.format("| %-6s | %-24s | %-12s | Size: %-2d | %,12.0f VND | Ton: %-4d |",
                id, name, brand, size, price, stockQuantity);
    }
}