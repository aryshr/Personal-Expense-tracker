import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class App {
    public static void main(String[] args) {
        ExpenseStorage expenseStorage = new ExpenseStorage();
        Methods methods = new Methods();
        List<Expense> expenses = null;

        try {
            expenses = expenseStorage.loadExpenses();
        } catch (IOException e) {
            System.out.println("Unable to loadexpenses from file" + e.getMessage());
            return;
        }

        // HashMap<String, BigDecimal> totalAmountByCategory = new HashMap<>();

        int n = args.length;
        if (n == 0) {
            System.out.println("Error! Enter a command.");
            System.out.println("Available commands: add, list, delete, summary");
            return;
        }
        String command = args[0];

        switch (command) {
            case "add":
                Expense expense = methods.add(args, expenses);
                if (expense == null) {
                    System.out.println("Couldn't add expense!");
                } else {
                    expenses.add(expense);
                    try {
                        expenseStorage.saveExpenses(expenses);
                        System.out.println("Expense saved successfully! (ID : " + expense.getId() + ")");
                    } catch (IOException e) {
                        System.out.println("Failed to save expense " + e.getMessage());
                    }
                }

                // System.out.println("Expense object created with ID: " + expense.getId() + " |
                // "
                // + expense.getDescription() + " | " + expense.getAmount() + " | "
                // + expense.getCategory());
                break;

            case "update":
                Expense updatedExpense = methods.updateExpense(args, expenses);
                if (updatedExpense != null) {
                    try {
                        expenseStorage.saveExpenses(expenses);
                        System.out.println("Expense updated successfully! (ID: " + updatedExpense.getId() + ")");
                    } catch (IOException e) {
                        System.out.println("Failed to save updated expenses: " + e.getMessage());
                    }
                }
                break;

            case "delete":
                if (methods.deleteExpense(args, expenses)) {
                    try {
                        expenseStorage.saveExpenses(expenses);
                        System.out.println("Expense deleted successfully");
                    } catch (IOException e) {
                        System.out.println("Unable to save expenses from file" + e.getMessage());
                    }
                }
                break;

            case "list":
                methods.listExpenses(expenses);
                break;

            case "summary":
                BigDecimal summary = methods.summaryExpenses(args, expenses);
                if (summary != null) {
                    if (args.length == 3 && args[1].equals("--month")) {
                        String monthName = Month.of(Integer.parseInt(args[2]))
                                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

                        System.out.println("Total expenses for " + monthName + ": "
                                + summary.setScale(2, RoundingMode.HALF_UP));
                    } else if (args.length == 3 && args[1].equals("--category")) {
                        System.out.println("Total expenses for " + args[2].strip() + ": "
                                + summary.setScale(2, RoundingMode.HALF_UP));
                    } else {
                        System.out.println("Total expenses: "
                                + summary.setScale(2, RoundingMode.HALF_UP));
                    }
                }
                break;

            default:
                System.out.println("Error! Invalid command.");
                break;
        }
    }
}
