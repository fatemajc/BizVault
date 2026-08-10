import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DataManager {

    public static class ProductInfo {
        public String productName;
        public double buyPrice;
        public double minSellPrice;
        public double maxSellPrice;
        public int stockQuantity;

        public ProductInfo(String productName, double buyPrice, double minSellPrice, double maxSellPrice, int stockQuantity) {
            this.productName = productName;
            this.buyPrice = buyPrice;
            this.minSellPrice = minSellPrice;
            this.maxSellPrice = maxSellPrice;
            this.stockQuantity = stockQuantity;
        }
    }

    public static void saveTransaction(String companyName, Transaction transaction) throws IOException {
        File dir = new File("data/db");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "data/db/" + companyName.replaceAll("\\s+", "_") + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(transaction.toFileString());
            writer.newLine();
        }
        logActivity(companyName, "ADDED Product: " + transaction.getProductName() + " | Qty: " + transaction.getQuantity());
    }

    public static List<Transaction> loadTransactions(String companyName) throws IOException {
        List<Transaction> list = new ArrayList<>();
        String fileName = "data/db/" + companyName.replaceAll("\\s+", "_") + ".txt";
        File file = new File(fileName);

        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Transaction t = Transaction.fromFileString(line);
                    if (t != null) list.add(t);
                }
            }
        }
        return list;
    }

    public static void updateAllTransactions(String companyName, List<Transaction> transactions) throws IOException {
        File dir = new File("data/db");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "data/db/" + companyName.replaceAll("\\s+", "_") + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
            for (Transaction t : transactions) {
                writer.write(t.toFileString());
                writer.newLine();
            }
        }
    }

// 🟢 ১. ক্যাটালগ লোড করা (সঠিক পাথ ফিক্সড)
public static Map<String, ProductInfo> loadProductCatalog(String companyName) {
    Map<String, ProductInfo> catalog = new LinkedHashMap<>();
    File dir = new File("data/catalog");
    if (!dir.exists()) dir.mkdirs();

    File file = new File("data/catalog/" + companyName.replaceAll("\\s+", "_") + "_catalog.txt");
    if (!file.exists()) return catalog;

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
        String line;
        while ((line = reader.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length >= 5) {
                String name = parts[0].trim();
                double buy = Double.parseDouble(parts[1].trim());
                double minSell = Double.parseDouble(parts[2].trim());
                double maxSell = Double.parseDouble(parts[3].trim());
                int stock = Integer.parseInt(parts[4].trim());

                catalog.put(name.toLowerCase(), new ProductInfo(name, buy, minSell, maxSell, stock));
            }
        }
    } catch (Exception e) {
        System.err.println("Error loading catalog: " + e.getMessage());
    }
    return catalog;
}

// 🟢 ২. ক্যাটালগ সেভ ও স্টক আপডেট করা (সঠিক পাথ ফিক্সড)
public static void saveProductCatalog(String companyName, String productName, double buyPrice, double minSell, double maxSell, int stockQuantity) {
    File dir = new File("data/catalog");
    if (!dir.exists()) dir.mkdirs();

    Map<String, ProductInfo> catalog = loadProductCatalog(companyName);
    catalog.put(productName.trim().toLowerCase(), new ProductInfo(productName.trim(), buyPrice, minSell, maxSell, stockQuantity));

    String fileName = "data/catalog/" + companyName.replaceAll("\\s+", "_") + "_catalog.txt";
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
        for (ProductInfo info : catalog.values()) {
            writer.write(info.productName + "," + info.buyPrice + "," + info.minSellPrice + "," + info.maxSellPrice + "," + info.stockQuantity);
            writer.newLine();
        }
    } catch (IOException e) {
        System.err.println("Error saving catalog: " + e.getMessage());
    }
}

    public static String copyMemoImage(String companyName, File sourceFile) throws IOException, InvalidTransactionException {
        if (sourceFile == null) return "No Memo";

        String fileName = sourceFile.getName().toLowerCase();
        if (!fileName.endsWith(".png") && !fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg")) {
            throw new InvalidTransactionException("মেমো ফাইলটি অবশ্যই PNG বা JPG ফরম্যাটের হতে হবে!");
        }

        String folderPath = "data/memos/" + companyName.replaceAll("\\s+", "_");
        File dir = new File(folderPath);
        if (!dir.exists()) dir.mkdirs();

        String newFileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path destination = Paths.get(folderPath, newFileName);

        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toString();
    }

    public static void logActivity(String companyName, String actionDetails) {
        try {
            File dir = new File("data/logs");
            if (!dir.exists()) dir.mkdirs();

            String logFile = "data/logs/" + companyName.replaceAll("\\s+", "_") + "_history.log";
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
                writer.write("[" + timestamp + "] " + actionDetails);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("হিস্ট্রি লগ সেভ করতে ব্যর্থ: " + e.getMessage());
        }
    }

    public static String loadActivityHistory(String companyName) throws IOException {
        String logFile = "data/logs/" + companyName.replaceAll("\\s+", "_") + "_history.log";
        File file = new File(logFile);
        if (!file.exists()) return "কোনো হিস্ট্রি পাওয়া যায়নি!";

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append("\n");
        }
        return sb.toString();
    }

    public static String generateMonthlyReport(String companyName) throws IOException, InvalidTransactionException {
        List<Transaction> transactions = loadTransactions(companyName);
        if (transactions.isEmpty()) throw new InvalidTransactionException("এই কোম্পানির জন্য কোনো রেকর্ড পাওয়া যায়নি!");

        File reportsDir = new File("reports");
        if (!reportsDir.exists()) reportsDir.mkdirs();

        String reportFileName = "reports/" + companyName.replaceAll("\\s+", "_") + "_Monthly_Report.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportFileName))) {
            writer.write("=================================================================\n");
            writer.write("          BIZVAULT - MONTHLY FINANCIAL STATEMENT                 \n");
            writer.write("          COMPANY: " + companyName.toUpperCase() + "             \n");
            writer.write("          DATE GENERATED: " + java.time.LocalDate.now() + "      \n");
            writer.write("=================================================================\n\n");

            writer.write(String.format("%-12s | %-15s | %-8s | %-8s | %-5s | %-12s\n", "Date", "Product", "Buy(TK)", "Sell(TK)", "Qty", "Profit/Loss"));
            writer.write("-----------------------------------------------------------------\n");

            double totalProfitLoss = 0;
            int totalItemsSold = 0;

            for (Transaction t : transactions) {
                double profit = t.getProfitOrLoss();
                totalProfitLoss += profit;
                totalItemsSold += t.getQuantity();

                writer.write(String.format("%-12s | %-15s | %-8.2f | %-8.2f | %-5d | %-12.2f\n",
                        t.getDate(), t.getProductName(), t.getBuyingPrice(), t.getSellingPrice(), t.getQuantity(), profit));
            }

            writer.write("-----------------------------------------------------------------\n");
            writer.write(String.format("TOTAL ITEMS SOLD : %d\n", totalItemsSold));
            writer.write(String.format("NET PROFIT / LOSS: %.2f TK\n", totalProfitLoss));
            writer.write("=================================================================\n");
        }
        return reportFileName;
    }
}