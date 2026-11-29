import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * mvp.java
 * This file has functions for our command-line program for the MVP.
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
        try {
            BufferedReader br = new BufferedReader(new FileReader("checkings_statement.csv"));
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
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}