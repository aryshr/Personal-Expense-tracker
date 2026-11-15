import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

public class Methods {

    public Expense add(String[] args, List<Expense> expenses) {
        int n = args.length;
        int id = expenses.isEmpty() ? 1 : expenses.get(expenses.size() - 1).getId() + 1;
        BigDecimal amount = null;
        String description = "";
        String category = "";
        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--description")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    description = args[i + 1];
                    i++;
                } else {
                    System.out.println("Error! No description provided");
                    return null;
                }
            } else if (args[i].equals("--amount")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    try {
                        amount = new BigDecimal(args[i + 1]);
                        i++;
                    } catch (NumberFormatException e) {
                        System.out.println("Error! Invalid amount provided");
                        return null;
                    }
                } else {
                    System.out.println("Error! No amount provided");
                    return null;
                }
            } else if (args[i].equals("--category")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    category = args[i + 1];
                    i++;
                } else {
                    System.out.println("Error! No category provided");
                    return null;
                }
            } else {
                System.out.println("Error! Invalid option " + args[i]);
                return null;
            }
        }
        if (amount == null || description.isBlank() || category.isBlank()) {
            System.out.println(
                    "Error! Invalid format sequence need amount, category, description values as well.");
            return null;
        } else if (amount.signum() <= 0) {
            System.out.println("Error! Amount cannot be zero or negative.");
            return null;
        }

        return new Expense(id, amount, description, category);

    }

    public void listExpenses(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("No expense present in the record!");
            return;
        }

        System.out.println(Expense.getHeader());
        for (Expense expense : expenses) {
            System.out.println(expense);
        }
    }

    public boolean deleteExpense(String[] args, List<Expense> expenses) {
        int n = args.length;

        if (n < 2) {
            System.out.println("2 Arguments expected, given only one");
            return false;
        }
        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--id")) {
                if (i + 1 < n && args[i + 1].matches("\\d+")) {

                    int expenseId = 0;

                    try {
                        expenseId = Integer.parseInt(args[i + 1]);
                    } catch (NumberFormatException e) {
                        System.out.println("ID is too large " + e.getMessage());
                        return false;
                    }
                    i++;

                    if (expenseId <= 0) {
                        System.out.println("Error! ID cannot be zero or negative.");
                        return false;
                    }
                    boolean found = false;
                    for (Expense expense : expenses) {
                        if (expense.getId() == expenseId) {
                            expenses.remove(expense);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println("Expense not found with ID: " + expenseId);
                        return false;

                    }
                } else {
                    System.out.println("Wrong input provided! Need an ID of the expense to be deleted");
                    return false;
                }
            } else {
                System.out.println("Invalid Option! Use --id followed by an ID");
                return false;
            }

        }
        return true;
    }

    public Expense updateExpense(String[] args, List<Expense> expenses) {
        int n = args.length;
        if (n < 3) {
            System.out.println(
                    "Error! Insufficient arguments. Usage: update --id <id> [--description <desc>] [--amount <amt>] [--category <cat>]");
            return null;
        }

        Integer id = null;
        BigDecimal amount = null;
        String description = null;
        String category = null;

        // 1. Loop through arguments and extract flags
        for (int i = 1; i < n; i++) {
            if (args[i].equals("--id")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    try {
                        id = Integer.parseInt(args[i + 1]);
                        if (id <= 0) {
                            System.out.println("Error! ID cannot be zero or negative.");
                            return null;
                        }
                        i++;
                    } catch (NumberFormatException e) {
                        System.out.println("Error! ID must be a valid integer.");
                        return null;
                    }
                } else {
                    System.out.println("Error! No ID provided after --id.");
                    return null;
                }
            } else if (args[i].equals("--description")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    description = args[i + 1];
                    i++;
                } else {
                    System.out.println("Error! No description provided after --description.");
                    return null;
                }
            } else if (args[i].equals("--amount")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    try {
                        amount = new BigDecimal(args[i + 1]);
                        if (amount.signum() <= 0) {
                            System.out.println("Error! Amount cannot be zero or negative.");
                            return null;
                        }
                        i++;
                    } catch (NumberFormatException e) {
                        System.out.println("Error! Invalid amount provided.");
                        return null;
                    }
                } else {
                    System.out.println("Error! No amount provided after --amount.");
                    return null;
                }
            } else if (args[i].equals("--category")) {
                if (i + 1 < n && !args[i + 1].startsWith("--")) {
                    category = args[i + 1];
                    i++;
                } else {
                    System.out.println("Error! No category provided after --category.");
                    return null;
                }
            } else {
                System.out.println("Error! Invalid option: " + args[i]);
                return null;
            }
        }

        // 2. Validate mandatory --id
        if (id == null) {
            System.out.println("Error! --id is required to update an expense.");
            return null;
        }

        // 3. Ensure at least one field to update was provided
        if (description == null && amount == null && category == null) {
            System.out.println("Error! Provide at least one field to update (--description, --amount, or --category).");
            return null;
        }

        // 4. Find the existing expense by ID
        Expense existingExpense = null;
        int targetIndex = -1;
        for (int j = 0; j < expenses.size(); j++) {
            if (expenses.get(j).getId() == id) {
                existingExpense = expenses.get(j);
                targetIndex = j;
                break;
            }
        }

        if (existingExpense == null) {
            System.out.println("Expense not found with ID: " + id);
            return null;
        }

        if (description != null && description.isBlank()) {
            System.out.println("Error! Description cannot be blank.");
            return null;
        }

        if (category != null && category.isBlank()) {
            System.out.println("Error! Category cannot be blank.");
            return null;
        }

        // 5. Keep existing values for any optional fields not supplied
        String newDescription = (description != null) ? description : existingExpense.getDescription();
        BigDecimal newAmount = (amount != null) ? amount : existingExpense.getAmount();
        String newCategory = (category != null) ? category : existingExpense.getCategory();

        // 6. Replace with updated Expense preserving original ID and Date
        Expense updatedExpense = new Expense(existingExpense.getId(), newAmount, newDescription, newCategory,
                existingExpense.getDate());
        expenses.set(targetIndex, updatedExpense);

        return updatedExpense;
    }

    public BigDecimal summaryExpenses(String[] args, List<Expense> expenses) {
        BigDecimal amount = BigDecimal.ZERO;

        if (args.length == 1) {
            for (Expense expense : expenses) {
                amount = amount.add(expense.getAmount());
            }
        }

        else if (args.length == 3 && args[1].equals("--month")) {
            if (args[2].matches("^(0?[1-9]|1[0-2])$")) {
                int month = Integer.parseInt(args[2]);
                for (Expense expense : expenses) {
                    if (expense.getDate().getYear() == LocalDate.now().getYear()
                            && expense.getDate().getMonthValue() == month) {
                        amount = amount.add(expense.getAmount());
                    }
                }
            } else {
                System.out.println("Error! Month value should be between 01-12");
                return null;
            }
        } else if (args.length == 3 && args[1].equals("--category")) {
            HashMap<String, BigDecimal> categoryWise = new HashMap<>();
            for (Expense expense : expenses) {
                categoryWise.put(expense.getCategory(), categoryWise.getOrDefault(expense.getCategory(),
                        BigDecimal.ZERO).add(expense.getAmount()));
            }

            if (!args[2].isEmpty() && !args[2].isBlank()) {
                if (categoryWise.containsKey(args[2].strip())) {
                    amount = categoryWise.get(args[2].strip());
                } else {
                    System.out.println("No expenses found under the category: " + args[2].strip());
                    return null;
                }
            } else {
                System.out.println("Error! Category name cannot be empty or blank");
                return null;
            }
        }

        else {
            System.out.println(
                    "Error! Invalid arguements given, --month or --category argument should be used followed by a month or category name");
            return null;
        }

        return amount;
    }
}
