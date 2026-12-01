package model;

public class OrderItem {
    private String productId;
    private String productName;
    private int size;
    private int buyQuantity;
    private double unitPrice;

    public OrderItem(String productId, String productName, int size, int buyQuantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.size = size;
        this.buyQuantity = buyQuantity;
        this.unitPrice = unitPrice;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getSize() { return size; }
    public int getBuyQuantity() { return buyQuantity; }
    public double getUnitPrice() { return unitPrice; }

    public double getSubTotal() {
        return buyQuantity * unitPrice;
    }

    @Override
    public String toString() {
        return String.format("  - [%s] %-22s (Size %d) | SL: %-3d | Gia: %,10.0f | Thanh tien: %,12.0f VND",
                productId, productName, size, buyQuantity, unitPrice, getSubTotal());
    }
}