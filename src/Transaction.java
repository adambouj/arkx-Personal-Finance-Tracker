public class Transaction {
    private String date;
    private String type;
    private String category;
    private double amount;

    public Transaction(String date,String type , String category, double amount) {
        this.date = date;
        this.category = category;
        this.type = type;
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return date + " | " + type + " | " + category + " | " + amount;
    }
}
