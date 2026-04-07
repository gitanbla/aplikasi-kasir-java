package gui; // Pastikan package sesuai dengan KasirDashboard

public class ReceiptItem {
    private String name;
    private int quantity;
    private double unitPrice;
    private double subtotal;

    public ReceiptItem(String name, int quantity, double unitPrice, double subtotal) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    // Getters
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getSubtotal() { return subtotal; }
}