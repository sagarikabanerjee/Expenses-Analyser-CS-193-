# Expenses Analyser

A Java command-line tool that reads my checkings and credit card statements (CSV exports), asks the user to categorise each transaction, and writes monthly reports on where my money came from and where it went.

## The Problem

I want to understand where my money goes, but bank statements show cryptic merchant names and don't tell me whether a purchase was groceries, a commute, or a "fun" non-essentials purchase. My money also comes from several places (my job, my parents, friends), and the statements don't show how much of it I actually kept.

## Tech Stack

- **Java 25** (tested with OpenJDK 25.0.4.1, Temurin). Java 25 or newer is required because the code uses the built-in `IO` class for terminal input and output.
- **CSV files** for storage: the bank statements go in, and the formatted and categorised statements come out.
- **No external libraries**: only the Java standard library (`java.io`, `java.nio.file`, `java.util`).

## Setup

1. Clone the repository:
   ```
   git clone https://github.com/sagarikabanerjee/Expenses-Analyser-CS-193-.git
   ```
2. Go into the folder:
   ```
   cd Expenses-Analyser-CS-193-
   ```
3. Compile:
   ```
   javac *.java
   ```
4. Run:
   ```
   java Main
   ```

The program shows each transaction one at a time and asks you to type a category for it. When it finishes, it writes three reports to the project folder: `debit_monthly_report.txt`, `credit_monthly_report.txt` and `total_monthly_report.txt`.

**Sample data is included.** `checkings_statement.csv` and `credit_statement.csv` contain made-up transactions, so you can try the program straight away. You may try to use your own statements. However, note that the program expects these columns, in this order:

```
Posted Date,Transaction Date,Description,Amount,Balance
```
As such, it is possible if your bank uses a different formatting, the file would need to be formatted correctly for the program to work. 

### Example run

The following are the sample credit and debit statements. 

1) `credit_statement.csv`
```
Posted Date,Transaction Date,Description,Amount,Balance
11/28/2026,11/26/2026,"SAMPLE COFFEE SHOP SPRINGFIELD, IL (0000)",$10.70,$595.08
11/09/2026,11/09/2026,"SAMPLE DINING HALL TOWNVILLE, ST (0000)",$15.05,$584.38
11-09-2026,11-09-2026,"SAMPLE RIDE SERVICE HELP.EXAMPLE.COM, CA (0000)",$11.93,"$1,042.50"
11-07-2026,11-07-2026,"SAMPLE CITY BUS 000-000-0000, ST (0000)",$4.00,$557.40
11-06-2026,11-06-2026,"SAMPLE STORE T-0001 TOWNVILLE, ST (0000)",$10.69,$553.40
11-02-2026,11-01-2026,"PAYMENT THANK YOU, SAMPLE BANK",-$300.00,$495.00
```

2) `checkings_statement.csv`
```
Posted Date,Transaction Date,Description,Amount,Balance
11/25/2026,11/25/2026,ACH Deposit SAMPLE UNIVERSITY DIRECT DEPOSIT - PAYROLL,$120.00,"$2,500.00"
11/23/2026,11/23/2026,Deposit FAMILY TRANSFER,"$2,000.00","$2,380.00"
11/20/2026,11-19-2026,Deposit ZELLE SAMPLE000 JANE EXAMPLE,$5.00,$380.00
11-10-2026,11-10-2026,ACH Deposit SAMPLE UNIVERSITY DIRECT DEPOSIT - PAYROLL,$150.00,$375.00
11-03-2026,11-03-2026,Deposit ZELLE SAMPLE111 JOHN EXAMPLE,$7.50,$225.00
11-01-2026,11-01-2026,Deposit INTERNET XFR FRM SAVINGS,$4.25,$217.50
11-01-2026,11-01-2026,Withdrawal Pmt to SAMPLE CARD,-$300.00,$213.25
```

These are the three reports from a run on the sample data. 

`credit_monthly_report.txt`
```
...........Credit Monthly Report.........
Total money spent: $52.37

Percent of total spent per category:
  food: 69.58% ($36.44)
  uber: 22.78% ($11.93)
  bus: 7.64% ($4.00)

Purchases per category:
  food:
    11-26-2026  SAMPLE COFFEE SHOP SPRINGFIELD, IL (0000)  $10.70
    11-09-2026  SAMPLE DINING HALL TOWNVILLE, ST (0000)  $15.05
    11-06-2026  SAMPLE STORE T-0001 TOWNVILLE, ST (0000)  $10.69
  uber:
    11-09-2026  SAMPLE RIDE SERVICE HELP.EXAMPLE.COM, CA (0000)  $11.93
  bus:
    11-07-2026  SAMPLE CITY BUS 000-000-0000, ST (0000)  $4.00
...................................
```

`debit_monthly_report.txt`
```
...........Debit Monthly Report.........
Total money received: $2286.75
Total money spent: $300.00

Percent of total earned per source:
  dining job pay: 11.81% ($270.00)
  parents money: 87.65% ($2004.25)
  friends money: 0.55% ($12.50)

Percent of total spent per category:
  pay off credit: 100.00% ($300.00)
...................................
```

`total_monthly_report.txt`
```
===== Total Monthly Report =====
Total money received: $2286.75
Total money spent: $52.37

You saved $2234.38 this month.

Percent of total earned per source:
  dining job pay: 11.81% ($270.00)
  parents money: 87.65% ($2004.25)
  friends money: 0.55% ($12.50)

Percent of total spent per category:
  food: 69.58% ($36.44)
  uber: 22.78% ($11.93)
  bus: 7.64% ($4.00)
================================
```

## How It Works

**Both statements are required.** The program first checks that `checkings_statement.csv` and `credit_statement.csv` exist. If either one is missing, it says which one and stops.

It then runs the same steps on the checkings statement, followed by the credit statement:

1. **Format dates.** Bank exports mix `11/09/2026` and `11-09-2026`, so every date is changed to `mm-dd-yyyy`. The result is saved to `formatted_<account>_statement.csv`, and the original file is left as it is.
2. **Format money.** `$` signs, thousands commas and quotes are removed from the Amount and Balance columns, so `"$1,042.50"` becomes `1042.50`.
3. **Categorise.** Each transaction is shown one at a time, and you type a category for it. Categories from earlier runs are offered, and a new one is added after you confirm it. The result is saved to `categorised_<account>_statement.csv`.
4. **Report.** The checkings report counts positive amounts as money received (grouped by source) and negative amounts as money spent. The credit report counts positive amounts as money spent and lists every purchase under its category. Negative credit amounts (card payments, refunds) are ignored.

Finally, the **total report** combines both accounts. It shows total received, total spent and spending per category, and says whether you saved money or spent more than you received that month.

### The "pay off credit" rule

When you categorise the checkings withdrawal that pays your credit card bill, type the category exactly as **`pay off credit`**.

That payment only moves money from checkings to the credit card. The purchases it pays for are already counted from the credit statement. The total report leaves out any checkings expense categorised `pay off credit`, so that spending isn't counted twice. If you type a different name (for example "credit card payment"), the payment is counted as spending as well, and the total report will show more spending than really happened. The debit report still shows the payment, since it really did leave your checkings account.

### Original design

This flowchart is the plan I drew for the minimum viable product (MVP) before building it. The built program follows the same overall path (upload the statements, check they're there, categorise each transaction, generate the analysis). Weekly analysis and editing categories are still on the roadmap below.

![Flowchart for MVP](Flowchart%20for%20MVP.png)

## Roadmap

- [x] Check that the checkings and credit statements exist
- [x] Change all dates to one format (`mm-dd-yyyy`)
- [x] Clean up the Amount and Balance columns
- [x] Categorise each transaction, reusing categories from earlier runs
- [x] Debit monthly report: total received, total spent, percent per source and per category
- [x] Credit monthly report: total spent, percent per category, purchases listed per category
- [x] Total monthly report: combined totals, saved or overspent, without counting credit card payments twice
- [x] Credit card statement support (Schedule feature, built on the `credit-statement` branch and merged into `main`)
- [ ] Weekly analysis in addition to the monthly one
- [ ] Review, rename or remove categories at the start of a run
- [ ] Skip rows that were already categorised when a statement is imported again
- [ ] Monthly budgets per category, and whether each one was kept

## Demo Video

[Watch the demo video](https://drive.google.com/drive/u/0/folders/1k95hZphYg1rM3tdR9i8yVW4tmsT7aHIf)
