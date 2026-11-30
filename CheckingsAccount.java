import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * CheckingsAccount.java
 * This file has functions for our command-line program for the Checkings Account statements.
 */

public class CheckingsAccount {

    /**
     * First, we want to see how much we received that month (from parents, from job, etc.). So, the program would 
     * need the checkings account statement. 
     * 
     * This function ensures that a checkings statement
     * exists in the directory. 
     */
    public boolean checkingsStatementExists() {
        IO.println("Upload checkings account statement and name it: checkings_statement.csv");
        try (BufferedReader br = new BufferedReader(new FileReader("checkings_statement.csv"))) {
            return true;
        } catch (FileNotFoundException e) {
            IO.println("The file wasn't found. Ensure it's uploaded and given the right name: \"checkings_statement.csv\"");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Now, that the file exists and is named correctly, we need to go through all the purchases and categorise them. One thing I noticed when I saw
     * the statement is that the format for the dates are not uniform. In some cases, the dates are separated via hyphens and in others via slashes. 
     * So, I want to make that uniform and create a new file. I want to keep the original statement unchanged (except for the filename) should I need
     * to reference it.
     * 
     * This function ensures all the dates are in the following format: mm-dd-yyyy 
     * 
     * @return the number of dates which cannot be fixed
     */
    public int formatDates() {
        IO.println("Formatting dates...");
        try {
            BufferedReader br = new BufferedReader(new FileReader("checkings_statement.csv"));
            PrintWriter pw = new PrintWriter("formatted_checkings_statement.csv");
            String header = br.readLine();
            pw.println(header);
            String row = br.readLine();
            int unfixable_dates = 0;
            String[] entries;
            String posted_date;
            String transaction_date;

            while (row != null) {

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
     * Now, we have formatted dates. Great! But I also need to format the amount and balance fields. 
     * Remove the $ sign, remove the comma where it occurs (to separate thousands). We want it to be a double without any sign, space, filler character.
     * After formatting it, write it back to the formatted_checkings_statement.csv file
     */
    public void formatMoney() {
        IO.println("Formatting account balance and amount...");
        try {
            BufferedReader br = new BufferedReader(new FileReader("formatted_checkings_statement.csv"));
            PrintWriter pw = new PrintWriter("temporary_formatted_checkings_statement.csv");
            String header = br.readLine();
            pw.println(header);
            String row = br.readLine();
            ArrayList<String> entries;
            while (row != null) {
                
                //reading each row: difficult to separate at commas because amount and balance may contain commas
                //so using this implementation with a boolean flip switch - works regardless of whether balance/amount are wrapped in quotes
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
            Files.move(Paths.get("temporary_formatted_checkings_statement.csv"), Paths.get("formatted_checkings_statement.csv"), StandardCopyOption.REPLACE_EXISTING);
            IO.println("Done formatting amount and balance...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Now that the dates and money are formatted, we need to categorise the purchases. I decided to have a categorised_checkings_statement.csv so that 
     * can be referenced to analyse the purchases. 
     */
    public void categoriseTransactions() {
        IO.println("Categorising purchases...");
        try {
            ArrayList<String> categories = new ArrayList<>();
            try {  //this way we can see if there were already previous runs and existing categories
                BufferedReader old_br = new BufferedReader(new FileReader("categorised_checkings_statement.csv"));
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

            BufferedReader br = new BufferedReader(new FileReader("formatted_checkings_statement.csv"));
            PrintWriter pw = new PrintWriter("temporary_categorised_checkings_statement.csv");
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
            Files.move(Paths.get("temporary_categorised_checkings_statement.csv"), Paths.get("categorised_checkings_statement.csv"), StandardCopyOption.REPLACE_EXISTING);
            IO.println("Finished categorising purchases...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Now that transactions have been categorised, we have a file ready to analyse!
     * Positive amounts are money received and negative amounts are money spent. (since this is the checkings account; for credit, positive would be what i spent i.e. vice versa)
     *
     * This function writes the following to debit_monthly_report.txt:
     * the total money received that month
     * the total money spent that month
     * what percent of the total received comes from each source (category)
     * what percent of the total spent falls in each category
     */
    public void generateMonthlyReport() {
        IO.println("Generating monthly report...");
        try (BufferedReader br = new BufferedReader(new FileReader("categorised_checkings_statement.csv"))) {
            String header = br.readLine();
            String row = br.readLine();
            double total_received = 0;
            double total_spent = 0;
            ArrayList<String> spent_categories = new ArrayList<>(); //spent_categories.get(i) has spent_totals.get(i) spent in it
            ArrayList<Double> spent_totals = new ArrayList<>();
            ArrayList<String> earned_sources = new ArrayList<>(); //earned_sources.get(i) has earned_totals.get(i) received from it
            ArrayList<Double> earned_totals = new ArrayList<>();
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

                if (amount >= 0) {
                    total_received += amount;
                    int index = earned_sources.indexOf(category); //the category of money received is its source
                    if (index == -1) {
                        earned_sources.add(category);
                        earned_totals.add(amount);
                    } else {
                        earned_totals.set(index, earned_totals.get(index) + amount);
                    }
                } else {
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

            try (PrintWriter pw = new PrintWriter("debit_monthly_report.txt")) {
                pw.println("...........Debit Monthly Report.........");
                pw.println("Total money received: $" + String.format("%.2f", total_received));
                pw.println("Total money spent: $" + String.format("%.2f", total_spent));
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
                pw.println("...................................");
            }
            IO.println("Debit monthly report saved to debit_monthly_report.txt");
        } catch (FileNotFoundException e) {
            IO.println("categorised_checkings_statement.csv wasn't found. Categorise the transactions first.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}