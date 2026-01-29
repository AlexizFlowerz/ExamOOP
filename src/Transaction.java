import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private TransactionType type;
    private double amount;
    private String description;
    private String category;
    private LocalDateTime date;

    public Transaction(TransactionType type, double amount, String description, String category) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.date = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Сумма: %.2f | Категория: %s | Описание: %s | Дата: %s",
                id.substring(0, 8),
                type == TransactionType.INCOME ? "ДОХОД" : "РАСХОД",
                amount,
                category,
                description,
                date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
    }
}