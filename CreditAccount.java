import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * CreditAccount.java
 * This file has functions for our command-line program for the Credit Account statements.
 */

public class CreditAccount {

    /**
     * Now we want to see how much we spent on the credit card that month. So, the program would
     * need the credit account statement.
     *
     * This function ensures that a credit statement
     * exists in the directory.
     */
    public boolean creditStatementExists() {
        IO.println("Upload credit account statement and name it: credit_statement.csv");
        try (BufferedReader br = new BufferedReader(new FileReader("credit_statement.csv"))) {
            return true;
        } catch (FileNotFoundException e) {
            IO.println("The file wasn't found. Ensure it's uploaded and given the right name: \"credit_statement.csv\"");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 
     * This function ensures all the dates are in the following format: mm-dd-yyyy
     *
     * @return the number of dates which cannot be fixed
     */
    public int formatDates() {
        IO.println("Formatting dates...");
        try {
            BufferedReader br = new BufferedReader(new FileReader("credit_statement.csv"));
            PrintWriter pw = new PrintWriter("formatted_credit_statement.csv");
            String header = br.readLine();
            pw.println(header);
            String row = br.readLine();
            int unfixable_dates = 0;
            String[] entries;
            String posted_date;
            String transaction_date;

            while (row != null) {

                //descriptions may contain commas, but the dates are always the first two entries and we join back with commas, so split is fine here
                entries = row.split(",");
                String[] posted_date_elements = entries[0].split("-");
                String[] transaction_date_elements = entries[1].split("-");

                if (posted_date_elements.length == 3 && transaction_date_elements.length == 3) {
                    posted_date = entries[0];
                    transaction_date = entries[1];

                } else {
                    //try splitting at / and see if there are 3 elements - if there are, we can format it correctly and salvage it!
                    //and if not, increment int for something wrong with the dates formatting which we cannot fix.

                    if (posted_date_elements.length != 3) {
                        posted_date_elements = entries[0].split("/");
                        if (posted_date_elements.length == 3) {
                            posted_date = String.join("-", posted_date_elements);
                        } else {
                            posted_date = "-1";
                            unfixable_dates += 1;
                        }
                    } else {
                        posted_date = entries[0];
                    }

                    if (transaction_date_elements.length != 3) {
                        transaction_date_elements = entries[1].split("/");
                        if (transaction_date_elements.length == 3) {
                            transaction_date = String.join("-", transaction_date_elements);
                        } else {
                            transaction_date = "-1";
                            unfixable_dates += 1;
                        }
                    } else {
                        transaction_date = entries[1];
                    }

                }
                entries[0] = posted_date;
                entries[1] = transaction_date;
                pw.println(String.join(",", entries));
                row = br.readLine();
            }
            br.close();
            pw.close();
            IO.println("Finished formatting dates...");
            return unfixable_dates;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Now, we have formatted dates. Next, format the amount and balance fields.
     * Remove the $ sign, remove the comma where it occurs (to separate thousands). We want it to be a double without any sign, space, filler character.
     * After formatting it, write it back to the formatted_credit_statement.csv file
     */
    public void formatMoney() {
        IO.println("Formatting account balance and amount...");
        try {
            BufferedReader br = new BufferedReader(new FileReader("formatted_credit_statement.csv"));
            PrintWriter pw = new PrintWriter("temporary_formatted_credit_statement.csv");
            String header = br.readLine();
            pw.println(header);
            String row = br.readLine();
            ArrayList<String> entries;
            while (row != null) {

                //reading each row: difficult to separate at commas because description, amount and balance may contain commas
                //so using the same boolean flip switch as the checkings account - works regardless of whether entries are wrapped in quotes
                String current = ""; //the current entry in a row of entries separated by commas
                boolean inside = false;
                entries = new ArrayList<>();
                for (char c : row.toCharArray()) {
                    if (c == '"') {
                        inside = !inside; //whenever you encounter a " flip the boolean
                    }
                    if (!inside && c == ',') {
                        entries.add(current);
                        current = "";
                    } else {
                        current += String.valueOf(c);
                    }
                }
                entries.add(current);

                //update amount and balance; we keep - sign if it exists and write it to the file
                entries.set(3, entries.get(3).trim().replace("$","").replace(",","").replace("\"",""));
                entries.set(4, entries.get(4).trim().replace("$","").replace(",","").replace("\"",""));
                pw.println(String.join(",", entries));

                //update the row
                row = br.readLine();
            }
            pw.close();
            br.close();
            Files.move(Paths.get("temporary_formatted_credit_statement.csv"), Paths.get("formatted_credit_statement.csv"), StandardCopyOption.REPLACE_EXISTING);
            IO.println("Done formatting amount and balance...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Now that the dates and money are formatted, we need to categorise the purchases. Same as checkings, there is a categorised_credit_statement.csv
     * that can be referenced to analyse the purchases. Only categories from previous credit runs are offered.
     */
    public void categoriseTransactions() {
        IO.println("Categorising purchases...");
        try {
            ArrayList<String> categories = new ArrayList<>();
            try {  //this way we can see if there were already previous runs and existing categories
                BufferedReader old_br = new BufferedReader(new FileReader("categorised_credit_statement.csv"));
                String header = old_br.readLine();
                String old_row = old_br.readLine();
                while (old_row != null) {
                    String old_category = old_row.substring(old_row.lastIndexOf(",") + 1);
                    if (!categories.contains(old_category)) {
                        categories.add(old_category);
                    }
                    old_row = old_br.readLine();
                }
                old_br.close();
            } catch (FileNotFoundException e) {
                //no previous runs -->>>> no categories
            }

            BufferedReader br = new BufferedReader(new FileReader("formatted_credit_statement.csv"));
            PrintWriter pw = new PrintWriter("temporary_categorised_credit_statement.csv");
            String header = br.readLine();
            pw.println(header + ",Categories");
            String row = br.readLine();

            while (row != null) {
                IO.println("");
                IO.println("Purchase: " + row);
                if (categories.size() > 0) {
                    IO.println("Existing categories: " + String.join(", ", categories));
                } else {
                    IO.println("No categories yet.");
                }

                //keep asking until we have a valid category
                String category = "";
                boolean chosen = false;
                while (!chosen) {
                    category = IO.readln("Type a category: ").trim().toLowerCase();
                    if (category.equals("") || category.contains(",")) {
                        //a comma would break the csv, so don't allow it
                        IO.println("The category can't be empty or contain a comma. Try again.");
                    } else if (categories.contains(category)) {
                        chosen = true;
                    } else {
                        String answer = IO.readln("\"" + category + "\" doesn't exist yet. Do you want to add it? (y/n): ").trim().toLowerCase();
                        if (answer.equals("y")) {
                            categories.add(category);
                            chosen = true;
                        }
                    }
                }

                pw.println(row + "," + category);
                row = br.readLine();
            }
            br.close();
            pw.close();
            Files.move(Paths.get("temporary_categorised_credit_statement.csv"), Paths.get("categorised_credit_statement.csv"), StandardCopyOption.REPLACE_EXISTING);
            IO.println("Finished categorising purchases...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Now that transactions have been categorised, we have a file ready to analyse!
     * For credit, positive amounts are money spent. Negative amounts (card payments, refunds) are ignored in the report.
     *
     * This function writes the following to credit_monthly_report.txt:
     * the total money spent that month
     * what percent of the total spent falls in each category
     * every purchase listed under its category
     */
    public void generateMonthlyReport() {
        IO.println("Generating credit monthly report...");
        try (BufferedReader br = new BufferedReader(new FileReader("categorised_credit_statement.csv"))) {
            String header = br.readLine();
            String row = br.readLine();
            double total_spent = 0;
            ArrayList<String> spent_categories = new ArrayList<>(); //spent_categories.get(i) has spent_totals.get(i) spent in it
            ArrayList<Double> spent_totals = new ArrayList<>();
            ArrayList<ArrayList<String>> spent_purchases = new ArrayList<>(); //spent_purchases.get(i) has the purchases in spent_categories.get(i)
            ArrayList<String> entries;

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
                    String purchase = entries.get(1) + "  " + entries.get(2).replace("\"", "") + "  $" + String.format("%.2f", amount);
                    int index = spent_categories.indexOf(category);
                    if (index == -1) {
                        spent_categories.add(category);
                        spent_totals.add(amount);
                        ArrayList<String> purchases = new ArrayList<>();
                        purchases.add(purchase);
                        spent_purchases.add(purchases);
                    } else {
                        spent_totals.set(index, spent_totals.get(index) + amount);
                        spent_purchases.get(index).add(purchase);
                    }
                }
                //negative amounts are card payments/refunds, so they are ignored
                row = br.readLine();
            }

            try (PrintWriter pw = new PrintWriter("credit_monthly_report.txt")) {
                pw.println("...........Credit Monthly Report.........");
                pw.println("Total money spent: $" + String.format("%.2f", total_spent));
                pw.println("");
                if (total_spent == 0) {
                    pw.println("No money was spent this month.");
                } else {
                    pw.println("Percent of total spent per category:");
                    for (int i = 0; i < spent_categories.size(); i++) {
                        double percent = spent_totals.get(i) / total_spent * 100;
                        pw.println("  " + spent_categories.get(i) + ": " + String.format("%.2f", percent) + "% ($" + String.format("%.2f", spent_totals.get(i)) + ")");
                    }
                    pw.println("");
                    pw.println("Purchases per category:");
                    for (int i = 0; i < spent_categories.size(); i++) {
                        pw.println("  " + spent_categories.get(i) + ":");
                        for (String purchase : spent_purchases.get(i)) {
                            pw.println("    " + purchase);
                        }
                    }
                }
                pw.println("...................................");
            }
            IO.println("Credit monthly report saved to credit_monthly_report.txt");
        } catch (FileNotFoundException e) {
            IO.println("categorised_credit_statement.csv wasn't found. Categorise the transactions first.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
