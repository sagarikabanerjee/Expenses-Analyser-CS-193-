public class Main {
    //i want to first try and run what we have so far for the CheckingsAccount.java
    public static void main(String[] args) {
        IO.println("Welcome to expenses analyser!");
        CheckingsAccount account = new CheckingsAccount();
        while (true) {
            if (account.checkingsStatementExists()) {
                int badDates = account.formatDates();
                IO.println("Number of bad dates: " + badDates);
                account.formatMoney();
                account.categoriseTransactions();
                account.generateMonthlyReport();
                break;
            } else {
                IO.println("Please ensure you've uploaded the files and named them appropriately as stated above. Then try running the program again.");
                break;
            }
        }
    }
}
