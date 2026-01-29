import java.io.Serializable;

public class Category implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private double budgetLimit;

    public Category(String name, double budgetLimit) {
        this.name = name;
        this.budgetLimit = budgetLimit;
    }

    public Category(String name) {
        this(name, 0);
    }

    public String getName() {
        return name;
    }

    public double getBudgetLimit() {
        return budgetLimit;
    }

    public void setBudgetLimit(double budgetLimit) {
        this.budgetLimit = budgetLimit;
    }

    @Override
    public String toString() {
        return String.format("Категория: %s, Лимит: %.2f", name, budgetLimit);
    }
}