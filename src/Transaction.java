// Transaction.java
// প্রতিটি কেনাবেচার ডেটা মডেল

public class Transaction {
    private String date;
    private String productName;
    private double buyingPrice;
    private double sellingPrice;
    private int quantity;
    private String memoImagePath; // PNG মেমো ফাইলের ব্যাকআপ পাথ[cite: 1]

    public Transaction(String date, String productName, double buyingPrice, double sellingPrice, int quantity, String memoImagePath) {
        this.date = date;
        this.productName = productName;
        this.buyingPrice = buyingPrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.memoImagePath = memoImagePath;
    }

    // লাভ বা ক্ষতি হিসাবের মেথড[cite: 1]
    public double getProfitOrLoss() {
        return (sellingPrice - buyingPrice) * quantity;
    }

    // ফাইলে সেভ করার ফরম্যাট[cite: 1]
    public String toFileString() {
        return date + "," + productName + "," + buyingPrice + "," + sellingPrice + "," + quantity + "," + memoImagePath;
    }

    // ফাইল থেকে রিড করার মেথড
    public static Transaction fromFileString(String line) {
        String[] parts = line.split(",");
        if (parts.length < 6) return null;
        
        String date = parts[0];
        String name = parts[1];
        double buy = Double.parseDouble(parts[2]);
        double sell = Double.parseDouble(parts[3]);
        int qty = Integer.parseInt(parts[4]);
        String memo = parts[5];

        return new Transaction(date, name, buy, sell, qty, memo);
    }

    // Getters
    public String getDate() { return date; }
    public String getProductName() { return productName; }
    public double getBuyingPrice() { return buyingPrice; }
    public double getSellingPrice() { return sellingPrice; }
    public int getQuantity() { return quantity; }
    public String getMemoImagePath() { return memoImagePath; }
}