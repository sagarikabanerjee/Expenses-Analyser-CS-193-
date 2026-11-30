import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Main {
    //runs the checkings account and credit account steps, then generates the total report
    public static void main(String[] args) {
        IO.println("Welcome to expenses analyser!");
        CheckingsAccount checkings = new CheckingsAccount();
        CreditAccount credit = new CreditAccount();
        while (true) {
            //call both so the user sees which statements are missing; we need both to continue
            boolean checkings_exists = checkings.checkingsStatementExists();
            boolean credit_exists = credit.creditStatementExists();
            if (checkings_exists && credit_exists) {
                IO.println("");
                IO.println("----- Checkings Account -----");
                int badDates = checkings.formatDates();
                IO.println("Number of bad dates: " + badDates);
                checkings.formatMoney();
                checkings.categoriseTransactions();
                checkings.generateMonthlyReport();

                IO.println("");
                IO.println("----- Credit Account -----");
                badDates = credit.formatDates();
                IO.println("Number of bad dates: " + badDates);
                credit.formatMoney();
                credit.categoriseTransactions();
                credit.generateMonthlyReport();

                IO.println("");
                generateTotalReport();
                break;
            } else {
                IO.println("Please ensure you've uploaded the files and named them appropriately as stated above. Then try running the program again.");
                break;
            }
        }
    }

    /**
     * Now that both statements are categorised, we can see the whole picture for the month.
     * Money received comes from the checkings account (positive amounts).
     * Money spent is every credit purchase (positive amounts) plus checkings spending (negative amounts), except anything
     * categorised "pay off credit" since that is just moving money between accounts and the purchases are already counted in credit.
     *
     * This function writes the following to total_monthly_report.txt:
     * the total money received that month
     * the total money spent that month
     * whether money was saved, or if more was spent than received
     * what percent of the total received comes from each source (category)
     * what percent of the total spent falls in each category (debit and credit merged by category name)
     */
    public static void generateTotalReport() {
        IO.println("Generating total monthly report...");
        double total_received = 0;
        double total_spent = 0;
        ArrayList<String> earned_sources = new ArrayList<>(); //earned_sources.get(i) has earned_totals.get(i) received from it
        ArrayList<Double> earned_totals = new ArrayList<>();
        ArrayList<String> spent_categories = new ArrayList<>(); //spent_categories.get(i) has spent_totals.get(i) spent in it
        ArrayList<Double> spent_totals = new ArrayList<>();
        ArrayList<String> entries;

        //checkings: positive is received, negative is spent
        try (BufferedReader br = new BufferedReader(new FileReader("categorised_checkings_statement.csv"))) {
            String header = br.readLine();
            String row = br.readLine();
            while (row != null) {

                //same flip switch as formatMoney so commas inside a quoted description don't split it
                String current = "";
                boolean inside = false;
                entries = new ArrayList<>();
                for (char c : row.toCharArray()) {
                    if (c == '"') {
                        inside = !inside;
                    }
                    if (!inside && c == ',') {
                        entries.add(current);
                        current = "";
                    } else {
                        current += String.valueOf(c);
                    }
                }
                entries.add(current);

                double amount = Double.parseDouble(entries.get(3));
                String category = entries.get(entries.size() - 1);

                if (amount >= 0) {
                    total_received += amount;
                    int index = earned_sources.indexOf(category); //the category of money received is its source
                    if (index == -1) {
                        earned_sources.add(category);
                        earned_totals.add(amount);
                    } else {
                        earned_totals.set(index, earned_totals.get(index) + amount);
                    }
                } else if (!category.equals("pay off credit")) {
                    //paying off the credit card is not counted; those purchases are counted from the credit statement
                    double spent = -amount; //store spending as a positive number
                    total_spent += spent;
                    int index = spent_categories.indexOf(category);
                    if (index == -1) {
                        spent_categories.add(category);
                        spent_totals.add(spent);
                    } else {
                        spent_totals.set(index, spent_totals.get(index) + spent);
                    }
                }
                row = br.readLine();
            }
        } catch (FileNotFoundException e) {
            IO.println("categorised_checkings_statement.csv wasn't found. Categorise the transactions first.");
            return;
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        //credit: positive is spent, negative (card payments/refunds) is ignored
        try (BufferedReader br = new BufferedReader(new FileReader("categorised_credit_statement.csv"))) {
            String header = br.readLine();
            String row = br.readLine();
            while (row != null) {

                //same flip switch as formatMoney so commas inside a quoted description don't split it
                String current = "";
                boolean inside = false;
                entries = new ArrayList<>();
                for (char c : row.toCharArray()) {
                    if (c == '"') {
                        inside = !inside;
                    }
                    if (!inside && c == ',') {
                        entries.add(current);
                        current = "";
                    } else {
                        current += String.valueOf(c);
                    }
                }
                entries.add(current);

                double amount = Double.parseDouble(entries.get(3));
                String category = entries.get(entries.size() - 1);

                if (amount > 0) {
                    total_spent += amount;
                    int index = spent_categories.indexOf(category);
                    if (index == -1) {
                        spent_categories.add(category);
                        spent_totals.add(amount);
                    } else {
                        spent_totals.set(index, spent_totals.get(index) + amount);
                    }
                }
                row = br.readLine();
            }
        } catch (FileNotFoundException e) {
            IO.println("categorised_credit_statement.csv wasn't found. Categorise the transactions first.");
            return;
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        try (PrintWriter pw = new PrintWriter("total_monthly_report.txt")) {
            pw.println("===== Total Monthly Report =====");
            pw.println("Total money received: $" + String.format("%.2f", total_received));
            pw.println("Total money spent: $" + String.format("%.2f", total_spent));
            pw.println("");

            //compare in cents so tiny double rounding errors don't hide a break even month
            long difference = Math.round(total_received * 100) - Math.round(total_spent * 100);
            if (difference > 0) {
                pw.println("You saved $" + String.format("%.2f", difference / 100.0) + " this month.");
            } else if (difference < 0) {
                pw.println("You spent $" + String.format("%.2f", -difference / 100.0) + " more than you received this month.");
            } else {
                pw.println("You spent exactly what you received this month. Nothing was saved.");
            }
            pw.println("");

            if (total_received == 0) {
                pw.println("No money was received this month.");
            } else {
                pw.println("Percent of total earned per source:");
                for (int i = 0; i < earned_sources.size(); i++) {
                    double percent = earned_totals.get(i) / total_received * 100;
                    pw.println("  " + earned_sources.get(i) + ": " + String.format("%.2f", percent) + "% ($" + String.format("%.2f", earned_totals.get(i)) + ")");
                }
            }
            pw.println("");
            if (total_spent == 0) {
                pw.println("No money was spent this month.");
            } else {
                pw.println("Percent of total spent per category:");
                for (int i = 0; i < spent_categories.size(); i++) {
                    double percent = spent_totals.get(i) / total_spent * 100;
                    pw.println("  " + spent_categories.get(i) + ": " + String.format("%.2f", percent) + "% ($" + String.format("%.2f", spent_totals.get(i)) + ")");
                }
            }
            pw.println("================================");
            IO.println("Total monthly report saved to total_monthly_report.txt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
