import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ReportGenerator generator = new ReportGenerator();

        System.out.print("Enter the path of your expenses file: ");
        String filePath = scanner.nextLine();
        generator.loadTransactions(filePath);

        System.out.print("Enter the month and year for the report (MM/yyyy): ");
        String month = scanner.nextLine();

        System.out.print("Enter the path for your monthly report file: ");
        String reportPath = scanner.nextLine();

        generator.generateMonthlyReport(month, reportPath);
    }
}
