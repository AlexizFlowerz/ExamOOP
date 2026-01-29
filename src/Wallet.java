
import java.io.*;
import java.util.*;

public class Wallet implements Serializable{
    private static final long serialVersionUID = 1L;
    private double balance;
    private List<Transaction> transactions;
    private Map<String, Category> categories;

    public Wallet() {
        this.balance = 0;
        this.transactions = new ArrayList<>();
        this.categories = new HashMap<>();
        initializeDefaultCategories();
    }

    private void initializeDefaultCategories() {
        categories.put("Продукты", new Category("Продукты"));
        categories.put("Транспорт", new Category("Транспорт"));
        categories.put("Развлечения", new Category("Развлечения"));
        categories.put("Здоровье", new Category("Здоровье"));
        categories.put("Образование", new Category("Образование"));
        categories.put("Доход", new Category("Доход"));
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);

        if (transaction.getType() == TransactionType.INCOME) {
            balance += transaction.getAmount();
        } else {
            balance -= transaction.getAmount();
        }
    }

    public void addCategory(String name, double budgetLimit) {
        categories.put(name, new Category(name, budgetLimit));
    }

    public void setCategoryBudget(String categoryName, double budgetLimit) {
        Category category = categories.get(categoryName);
        if (category != null) {
            category.setBudgetLimit(budgetLimit);
        }
    }

    public Category getCategory(String name) {
        return categories.get(name);
    }

    public Map<String, Category> getCategories() {
        return new HashMap<>(categories);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public double getBalance() {
        return balance;
    }

    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpenses() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getExpensesByCategory(String categoryName) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE &&
                        t.getCategory().equalsIgnoreCase(categoryName))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getExpensesByCategories(List<String> categoryNames) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE &&
                        categoryNames.stream().anyMatch(cat ->
                                cat.equalsIgnoreCase(t.getCategory())))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public void saveToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
            System.out.println("Данные сохранены в файл: " + filename);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    public static Wallet loadFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Wallet) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при загрузке данных: " + e.getMessage());
            return null;
        }
    }

    public List<String> checkBudgetAlerts() {
        List<String> alerts = new ArrayList<>();
        Map<String, Double> categoryExpenses = new HashMap<>();

        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.EXPENSE) {
                String category = t.getCategory();
                categoryExpenses.put(category,
                        categoryExpenses.getOrDefault(category, 0.0) + t.getAmount());
            }
        }

        for (Map.Entry<String, Category> entry : categories.entrySet()) {
            String categoryName = entry.getKey();
            Category category = entry.getValue();
            double spent = categoryExpenses.getOrDefault(categoryName, 0.0);

            if (category.getBudgetLimit() > 0 && spent > category.getBudgetLimit()) {
                alerts.add(String.format(
                        "Превышен лимит бюджета для категории '%s'! Лимит: %.2f, Потрачено: %.2f",
                        categoryName, category.getBudgetLimit(), spent));
            }
        }

        if (getTotalExpenses() > getTotalIncome()) {
            alerts.add("Внимание! Расходы превышают доходы!");
        }

        return alerts;
    }
}