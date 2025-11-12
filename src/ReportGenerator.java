import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ReportGenerator {

    private List<Transaction> allTransactions = new ArrayList<>();

    // Load transactions from file
    public void loadTransactions(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {

                String delimiter = line.contains(";") ? ";" : "\\|";
                String[] parts = line.split(delimiter);

                if (parts.length == 4) {
                    String date = parts[0].trim();
                    String col2 = parts[1].trim();
                    String col3 = parts[2].trim();
                    double amount = Double.parseDouble(parts[3].trim());

                    // Detect type (incomes/expenses) and category
                    String type, category;
                    if (col2.equalsIgnoreCase("incomes") || col2.equalsIgnoreCase("expenses")) {
                        type = col2;
                        category = col3;
                    } else if (col3.equalsIgnoreCase("incomes") || col3.equalsIgnoreCase("expenses")) {
                        type = col3;
                        category = col2;
                    } else {
                        // Default fallback
                        type = "expenses";
                        category = col2;
                    }

                    allTransactions.add(new Transaction(date, type, category, amount));
                }
            }
        } catch (IOException e) {
            System.err.println("❌ Error reading file: " + e.getMessage());
        }
    }

    // Generate report for a specific month
    public void generateMonthlyReport(String monthYear, String reportPath) {
        List<Transaction> monthTransactions = allTransactions.stream()
                .filter(t -> getMonthYear(t.getDate()).equals(monthYear))
                .collect(Collectors.toList());

        if (monthTransactions.isEmpty()) {
            System.out.println("No transactions found for " + monthYear);
            return;
        }

        List<Transaction> incomes = monthTransactions.stream()
                .filter(t -> t.getType().equalsIgnoreCase("incomes"))
                .collect(Collectors.toList());

        List<Transaction> expenses = monthTransactions.stream()
                .filter(t -> t.getType().equalsIgnoreCase("expenses"))
                .collect(Collectors.toList());

        List<Transaction> food = expenses.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase("food"))
                .collect(Collectors.toList());

        List<Transaction> car = expenses.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase("car"))
                .collect(Collectors.toList());

        List<Transaction> utilities = expenses.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase("utilities"))
                .collect(Collectors.toList());

        double totalIncome = incomes.stream().mapToDouble(Transaction::getAmount).sum();
        double totalExpenses = expenses.stream().mapToDouble(Transaction::getAmount).sum();
        double totalFood = food.stream().mapToDouble(Transaction::getAmount).sum();
        double totalCar = car.stream().mapToDouble(Transaction::getAmount).sum();
        double totalUtilities = utilities.stream().mapToDouble(Transaction::getAmount).sum();
        double netSaving = totalIncome - totalExpenses;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportPath))) {
            writer.write("==== Expense Report for " + monthYear + " ====\n\n");
            writer.write(String.format("%-12s | %-8s | %-10s | %10s\n", "Date", "Type", "Category", "Amount"));
            writer.write("-----------------------------------------------------\n");

            for (Transaction t : monthTransactions) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }

            writer.write("\n--- Incomes ---\n");
            for (Transaction t : incomes) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }
            writer.write(String.format("Total INCOME: %.2f\n", totalIncome));

            writer.write("\n--- Expenses ---\n");
            for (Transaction t : expenses) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }
            writer.write(String.format("Total EXPENSES: %.2f\n", totalExpenses));

            writer.write("\n--- Food Expenses ---\n");
            for (Transaction t : food) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }
            writer.write(String.format("Total FOOD: %.2f\n", totalFood));

            writer.write("\n--- Car Expenses ---\n");
            for (Transaction t : car) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }
            writer.write(String.format("Total CAR: %.2f\n", totalCar));

            writer.write("\n--- Utilities Expenses ---\n");
            for (Transaction t : utilities) {
                writer.write(String.format("%-12s | %-8s | %-10s | %10.2f\n",
                        t.getDate(), t.getType(), t.getCategory(), t.getAmount()));
            }
            writer.write(String.format("Total UTILITIES: %.2f\n", totalUtilities));

            writer.write("\nNet Saving: " + String.format("%.2f", netSaving) + "\n");
            System.out.println("✅ Monthly report for " + monthYear + " successfully written to: " + reportPath);

        } catch (IOException e) {
            System.err.println("❌ Error writing report: " + e.getMessage());
        }
    }

    // Helper method
    private String getMonthYear(String date) {
        String[] parts = date.split("/");
        if (parts.length == 3) return parts[1] + "/" + parts[2]; // MM/yyyy
        return "Unknown";
    }
}
