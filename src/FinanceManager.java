import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class FinanceManager {
    private Map<String, User> users;
    private User currentUser;
    private Scanner scanner;
    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.dat";

    public FinanceManager() {
        this.users = new HashMap<>();
        this.scanner = new Scanner(System.in);

        // Создаем директорию для данных, если она не существует
        new File(DATA_DIR).mkdirs();

        // Загружаем пользователей из файла
        loadUsers();
    }

    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
                users = (Map<String, User>) ois.readObject();
                System.out.println("Загружено пользователей: " + users.size());
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Ошибка при загрузке пользователей: " + e.getMessage());
                // Создаем тестовых пользователей только если файл не существует или поврежден
                initializeTestUsers();
            }
        } else {
            initializeTestUsers();
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении пользователей: " + e.getMessage());
        }
    }

    private void initializeTestUsers() {
        // Опционально: создаем тестовых пользователей при первом запуске
        users.put("user1", new User("user1", "password1"));
        users.put("user2", new User("user2", "password2"));
        saveUsers();
    }

    public void start() {
        System.out.println("=== ФИНАНСОВЫЙ МЕНЕДЖЕР ===");

        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showAuthMenu() {
        System.out.println("\n=== АВТОРИЗАЦИЯ ===");
        System.out.println("1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("3. Список пользователей");
        System.out.println("4. Выйти из приложения");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                login();
                break;
            case "2":
                register();
                break;
            case "3":
                showUserList();
                break;
            case "4":
                System.out.println("Выход из приложения...");
                saveUsers();
                System.exit(0);
                break;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private void register() {
        System.out.println("\n=== РЕГИСТРАЦИЯ НОВОГО ПОЛЬЗОВАТЕЛЯ ===");

        String username;
        while (true) {
            System.out.print("Придумайте логин (минимум 3 символа): ");
            username = scanner.nextLine().trim();

            if (username.length() < 3) {
                System.out.println("Логин должен содержать минимум 3 символа!");
                continue;
            }

            if (users.containsKey(username)) {
                System.out.println("Пользователь с таким логином уже существует!");
                continue;
            }

            // Проверка на допустимые символы
            if (!username.matches("^[a-zA-Z0-9_]+$")) {
                System.out.println("Логин может содержать только буквы, цифры и знак подчеркивания!");
                continue;
            }

            break;
        }

        String password;
        while (true) {
            System.out.print("Придумайте пароль (минимум 4 символа): ");
            password = scanner.nextLine();

            if (password.length() < 4) {
                System.out.println("Пароль должен содержать минимум 4 символа!");
                continue;
            }

            System.out.print("Подтвердите пароль: ");
            String confirmPassword = scanner.nextLine();

            if (!password.equals(confirmPassword)) {
                System.out.println("Пароли не совпадают!");
                continue;
            }

            break;
        }

        // Дополнительная информация (опционально)
        System.out.print("Ваше имя (не обязательно): ");
        String fullName = scanner.nextLine();

        System.out.print("Email (не обязательно): ");
        String email = scanner.nextLine();

        // Создаем нового пользователя
        User newUser = new User(username, password, fullName.isEmpty() ? null : fullName,
                email.isEmpty() ? null : email);
        users.put(username, newUser);

        // Сохраняем пользователей
        saveUsers();

        System.out.println("\n✅ Регистрация успешно завершена!");
        System.out.println("Логин: " + username);
        System.out.println("Теперь вы можете войти в систему.");

        // Предложить войти сразу
        System.out.print("\nХотите войти сейчас? (y/n): ");
        String response = scanner.nextLine();
        if (response.equalsIgnoreCase("y")) {
            currentUser = newUser;
            System.out.println("Добро пожаловать, " + username + "!");
        }
    }

    private void showUserList() {
        if (users.isEmpty()) {
            System.out.println("Нет зарегистрированных пользователей.");
            return;
        }

        System.out.println("\n=== ЗАРЕГИСТРИРОВАННЫЕ ПОЛЬЗОВАТЕЛИ ===");
        System.out.printf("%-15s %-20s %-25s\n", "Логин", "Имя", "Email");
        System.out.println("-".repeat(65));

        for (User user : users.values()) {
            System.out.printf("%-15s %-20s %-25s\n",
                    user.getUsername(),
                    user.getFullName() != null ? user.getFullName() : "-",
                    user.getEmail() != null ? user.getEmail() : "-");
        }

        System.out.println("\nВсего пользователей: " + users.size());
    }

    private void login() {
        System.out.println("\n=== ВХОД В СИСТЕМУ ===");

        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Логин: ");
            String username = scanner.nextLine().trim();

            System.out.print("Пароль: ");
            String password = scanner.nextLine();

            User user = users.get(username);
            if (user != null && user.checkPassword(password)) {
                currentUser = user;
                loadUserData(username);
                System.out.println("\n✅ Успешный вход! Добро пожаловать, " + username + "!");

                // Показать последний вход
                if (user.getLastLogin() != null) {
                    System.out.println("Последний вход: " + user.getLastLogin());
                }
                user.setLastLogin(new Date());
                saveUsers();
                return;
            } else {
                attempts--;
                System.out.println("Неверный логин или пароль! Осталось попыток: " + attempts);

                if (attempts == 0) {
                    System.out.println("Превышено количество попыток. Возврат в меню.");
                    return;
                }

                System.out.print("Забыли пароль? (y/n): ");
                String response = scanner.nextLine();
                if (response.equalsIgnoreCase("y")) {
                    resetPassword(username);
                    return;
                }
            }
        }
    }

    private void resetPassword(String username) {
        User user = users.get(username);
        if (user == null) {
            System.out.println("Пользователь не найден.");
            return;
        }

        // Проверка секретного вопроса (если есть)
        if (user.getSecretQuestion() != null && user.getSecretAnswer() != null) {
            System.out.println("\n=== ВОССТАНОВЛЕНИЕ ПАРОЛЯ ===");
            System.out.println("Секретный вопрос: " + user.getSecretQuestion());
            System.out.print("Ответ: ");
            String answer = scanner.nextLine();

            if (answer.equalsIgnoreCase(user.getSecretAnswer())) {
                System.out.print("Новый пароль: ");
                String newPassword = scanner.nextLine();
                user.setPassword(newPassword);
                saveUsers();
                System.out.println("Пароль успешно изменен!");
            } else {
                System.out.println("Неверный ответ. Восстановление пароля невозможно.");
            }
        } else {
            System.out.println("Для восстановления пароля обратитесь к администратору.");
        }
    }

    private void loadUserData(String username) {
        String filename = DATA_DIR + username + "_wallet.dat";
        File file = new File(filename);

        if (file.exists()) {
            Wallet loadedWallet = Wallet.loadFromFile(filename);
            if (loadedWallet != null) {
                currentUser.setWallet(loadedWallet);
                System.out.println("Данные кошелька загружены.");
            }
        } else {
            System.out.println("Создан новый кошелек для пользователя.");
        }
    }

    private void saveUserData() {
        if (currentUser != null) {
            String filename = DATA_DIR + currentUser.getUsername() + "_wallet.dat";
            currentUser.getWallet().saveToFile(filename);

            // Обновляем время последней активности
            currentUser.setLastActivity(new Date());
            saveUsers();
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("Пользователь: " + currentUser.getUsername());
        if (currentUser.getFullName() != null) {
            System.out.println("Имя: " + currentUser.getFullName());
        }
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Добавить категорию");
        System.out.println("4. Установить бюджет категории");
        System.out.println("5. Показать статистику");
        System.out.println("6. Показать все транзакции");
        System.out.println("7. Показать баланс");
        System.out.println("8. Проверить оповещения");
        System.out.println("9. Экспорт данных в файл");
        System.out.println("10. Настройки профиля");
        System.out.println("11. Выход из аккаунта");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                addIncome();
                break;
            case "2":
                addExpense();
                break;
            case "3":
                addCategory();
                break;
            case "4":
                setCategoryBudget();
                break;
            case "5":
                showStatistics();
                break;
            case "6":
                showAllTransactions();
                break;
            case "7":
                showBalance();
                break;
            case "8":
                checkAlerts();
                break;
            case "9":
                exportData();
                break;
            case "10":
                showProfileSettings();
                break;
            case "11":
                saveUserData();
                System.out.println("Вы вышли из аккаунта.");
                currentUser = null;
                break;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private void showProfileSettings() {
        System.out.println("\n=== НАСТРОЙКИ ПРОФИЛЯ ===");
        System.out.println("1. Изменить имя");
        System.out.println("2. Изменить email");
        System.out.println("3. Изменить пароль");
        System.out.println("4. Настроить секретный вопрос");
        System.out.println("5. Просмотреть информацию профиля");
        System.out.println("6. Удалить аккаунт");
        System.out.println("7. Назад");
        System.out.print("Выберите действие: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                changeFullName();
                break;
            case "2":
                changeEmail();
                break;
            case "3":
                changePassword();
                break;
            case "4":
                setSecretQuestion();
                break;
            case "5":
                showProfileInfo();
                break;
            case "6":
                deleteAccount();
                break;
            case "7":
                return;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private void changeFullName() {
        System.out.print("Текущее имя: " +
                (currentUser.getFullName() != null ? currentUser.getFullName() : "не указано"));
        System.out.print("\nНовое имя (оставьте пустым чтобы удалить): ");
        String newName = scanner.nextLine().trim();

        if (newName.isEmpty()) {
            currentUser.setFullName(null);
            System.out.println("Имя удалено.");
        } else {
            currentUser.setFullName(newName);
            System.out.println("Имя изменено.");
        }
        saveUsers();
    }

    private void changeEmail() {
        System.out.print("Текущий email: " +
                (currentUser.getEmail() != null ? currentUser.getEmail() : "не указан"));
        System.out.print("\nНовый email (оставьте пустым чтобы удалить): ");
        String newEmail = scanner.nextLine().trim();

        if (newEmail.isEmpty()) {
            currentUser.setEmail(null);
            System.out.println("Email удален.");
        } else if (newEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            currentUser.setEmail(newEmail);
            System.out.println("Email изменен.");
        } else {
            System.out.println("Некорректный формат email!");
            return;
        }
        saveUsers();
    }

    private void changePassword() {
        System.out.print("Текущий пароль: ");
        String currentPassword = scanner.nextLine();

        if (!currentUser.checkPassword(currentPassword)) {
            System.out.println("Неверный текущий пароль!");
            return;
        }

        String newPassword;
        while (true) {
            System.out.print("Новый пароль: ");
            newPassword = scanner.nextLine();

            if (newPassword.length() < 4) {
                System.out.println("Пароль должен содержать минимум 4 символа!");
                continue;
            }

            System.out.print("Подтвердите новый пароль: ");
            String confirmPassword = scanner.nextLine();

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Пароли не совпадают!");
                continue;
            }

            break;
        }

        currentUser.setPassword(newPassword);
        saveUsers();
        System.out.println("Пароль успешно изменен!");
    }

    private void setSecretQuestion() {
        System.out.println("\n=== НАСТРОЙКА СЕКРЕТНОГО ВОПРОСА ===");
        System.out.println("Секретный вопрос нужен для восстановления пароля.");

        System.out.print("Введите секретный вопрос: ");
        String question = scanner.nextLine().trim();

        if (question.isEmpty()) {
            System.out.println("Секретный вопрос удален.");
            currentUser.setSecretQuestion(null);
            currentUser.setSecretAnswer(null);
        } else {
            System.out.print("Введите ответ на вопрос: ");
            String answer = scanner.nextLine().trim();

            currentUser.setSecretQuestion(question);
            currentUser.setSecretAnswer(answer);
            System.out.println("Секретный вопрос сохранен.");
        }
        saveUsers();
    }

    private void showProfileInfo() {
        System.out.println("\n=== ИНФОРМАЦИЯ О ПРОФИЛЕ ===");
        System.out.println("Логин: " + currentUser.getUsername());
        System.out.println("Имя: " + (currentUser.getFullName() != null ? currentUser.getFullName() : "не указано"));
        System.out.println("Email: " + (currentUser.getEmail() != null ? currentUser.getEmail() : "не указан"));
        System.out.println("Дата регистрации: " + currentUser.getRegistrationDate());

        if (currentUser.getLastLogin() != null) {
            System.out.println("Последний вход: " + currentUser.getLastLogin());
        }

        if (currentUser.getLastActivity() != null) {
            System.out.println("Последняя активность: " + currentUser.getLastActivity());
        }

        Wallet wallet = currentUser.getWallet();
        System.out.println("\nФинансовая статистика:");
        System.out.printf("Баланс: %.2f\n", wallet.getBalance());
        System.out.printf("Всего транзакций: %d\n", wallet.getTransactions().size());
        System.out.printf("Категорий: %d\n", wallet.getCategories().size());
    }

    private void deleteAccount() {
        System.out.println("\n⚠️ ⚠️ ⚠️ ВНИМАНИЕ! ⚠️ ⚠️ ⚠️");
        System.out.println("Вы собираетесь удалить свой аккаунт.");
        System.out.println("Это действие:");
        System.out.println("1. Удалит все ваши данные");
        System.out.println("2. Удалит все транзакции и настройки");
        System.out.println("3. Не может быть отменено!");

        System.out.print("\nДля подтверждения введите свой пароль: ");
        String password = scanner.nextLine();

        if (!currentUser.checkPassword(password)) {
            System.out.println("Неверный пароль! Удаление отменено.");
            return;
        }

        System.out.print("Введите 'DELETE' для подтверждения: ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equals("DELETE")) {
            System.out.println("Удаление отменено.");
            return;
        }

        // Удаляем файл с данными кошелька
        String walletFile = DATA_DIR + currentUser.getUsername() + "_wallet.dat";
        File file = new File(walletFile);
        if (file.exists()) {
            file.delete();
        }

        // Удаляем пользователя из системы
        users.remove(currentUser.getUsername());
        saveUsers();

        System.out.println("Аккаунт успешно удален.");
        currentUser = null;
    }

    private void addIncome() {
        try {
            System.out.print("Введите сумму дохода: ");
            double amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Сумма должна быть положительной!");
                return;
            }

            System.out.print("Введите описание: ");
            String description = scanner.nextLine();

            System.out.print("Введите категорию (по умолчанию 'Доход'): ");
            String category = scanner.nextLine();
            if (category.isEmpty()) {
                category = "Доход";
            }

            Transaction transaction = new Transaction(
                    TransactionType.INCOME, amount, description, category);
            currentUser.getWallet().addTransaction(transaction);

            System.out.println("Доход успешно добавлен!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число!");
        }
    }

    private void addExpense() {
        try {
            System.out.print("Введите сумму расхода: ");
            double amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Сумма должна быть положительной!");
                return;
            }

            System.out.print("Введите описание: ");
            String description = scanner.nextLine();

            System.out.print("Введите категорию: ");
            String category = scanner.nextLine();

            if (category.isEmpty()) {
                System.out.println("Категория не может быть пустой!");
                return;
            }

            // Проверяем существование категории
            if (currentUser.getWallet().getCategory(category) == null) {
                System.out.print("Категория не найдена. Создать новую? (y/n): ");
                String response = scanner.nextLine();
                if (response.equalsIgnoreCase("y")) {
                    currentUser.getWallet().addCategory(category, 0);
                    System.out.println("Категория создана.");
                } else {
                    return;
                }
            }

            Transaction transaction = new Transaction(
                    TransactionType.EXPENSE, amount, description, category);
            currentUser.getWallet().addTransaction(transaction);

            System.out.println("Расход успешно добавлен!");

            // Проверяем не превышен ли бюджет
            checkCategoryBudget(category, amount);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число!");
        }
    }

    private void checkCategoryBudget(String category, double newExpense) {
        Category cat = currentUser.getWallet().getCategory(category);
        if (cat != null && cat.getBudgetLimit() > 0) {
            double totalSpent = currentUser.getWallet().getExpensesByCategory(category);
            if (totalSpent > cat.getBudgetLimit()) {
                System.out.println("Внимание! Превышен бюджет категории '" + category + "'!");
                System.out.printf("Лимит: %.2f, Потрачено: %.2f\n",
                        cat.getBudgetLimit(), totalSpent);
            }
        }
    }

    private void addCategory() {
        System.out.print("Введите название категории: ");
        String name = scanner.nextLine();

        if (name.isEmpty()) {
            System.out.println("Название не может быть пустым!");
            return;
        }

        try {
            System.out.print("Введите лимит бюджета (0 - без лимита): ");
            double limit = Double.parseDouble(scanner.nextLine());

            if (limit < 0) {
                System.out.println("Лимит не может быть отрицательным!");
                return;
            }

            currentUser.getWallet().addCategory(name, limit);
            System.out.println("Категория успешно добавлена!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число!");
        }
    }

    private void setCategoryBudget() {
        System.out.println("Доступные категории:");
        Map<String, Category> categories = currentUser.getWallet().getCategories();

        for (String categoryName : categories.keySet()) {
            System.out.println("- " + categoryName);
        }

        System.out.print("Введите название категории: ");
        String name = scanner.nextLine();

        Category category = categories.get(name);
        if (category == null) {
            System.out.println("Категория не найдена!");
            return;
        }

        try {
            System.out.print("Введите новый лимит бюджета: ");
            double limit = Double.parseDouble(scanner.nextLine());

            if (limit < 0) {
                System.out.println("Лимит не может быть отрицательным!");
                return;
            }

            currentUser.getWallet().setCategoryBudget(name, limit);
            System.out.println("Лимит бюджета обновлен!");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число!");
        }
    }

    private void showStatistics() {
        Wallet wallet = currentUser.getWallet();

        System.out.println("\n=== СТАТИСТИКА ===");
        System.out.printf("Общий доход: %.2f\n", wallet.getTotalIncome());
        System.out.printf("Общий расход: %.2f\n", wallet.getTotalExpenses());
        System.out.printf("Баланс: %.2f\n", wallet.getBalance());

        System.out.println("\nРасходы по категориям:");
        Map<String, Category> categories = wallet.getCategories();

        for (Map.Entry<String, Category> entry : categories.entrySet()) {
            String categoryName = entry.getKey();
            Category category = entry.getValue();
            double spent = wallet.getExpensesByCategory(categoryName);

            System.out.printf("%s: %.2f / %.2f",
                    categoryName, spent, category.getBudgetLimit());

            if (category.getBudgetLimit() > 0) {
                double remaining = category.getBudgetLimit() - spent;
                System.out.printf(" (Осталось: %.2f)", remaining);

                if (spent > category.getBudgetLimit()) {
                    System.out.print("ПРЕВЫШЕНИЕ!");
                }
            }
            System.out.println();
        }
    }

    private void showAllTransactions() {
        List<Transaction> transactions = currentUser.getWallet().getTransactions();

        if (transactions.isEmpty()) {
            System.out.println("Транзакций нет.");
            return;
        }

        System.out.println("\n=== ВСЕ ТРАНЗАКЦИИ ===");
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    private void showBalance() {
        System.out.printf("\nТекущий баланс: %.2f\n",
                currentUser.getWallet().getBalance());
    }

    private void checkAlerts() {
        List<String> alerts = currentUser.getWallet().checkBudgetAlerts();

        if (alerts.isEmpty()) {
            System.out.println("Нет оповещений.");
        } else {
            System.out.println("\n=== ОПОВЕЩЕНИЯ ===");
            for (String alert : alerts) {
                System.out.println(alert);
            }
        }
    }

    private void exportData() {
        System.out.print("Введите имя файла для экспорта (например, data.txt): ");
        String filename = scanner.nextLine();

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            Wallet wallet = currentUser.getWallet();

            writer.println("=== ФИНАНСОВЫЙ ОТЧЕТ ===");
            writer.printf("Дата экспорта: %s\n", new Date());
            writer.printf("Пользователь: %s\n", currentUser.getUsername());
            writer.println();
            writer.printf("Общий доход: %.2f\n", wallet.getTotalIncome());
            writer.printf("Общий расход: %.2f\n", wallet.getTotalExpenses());
            writer.printf("Баланс: %.2f\n", wallet.getBalance());
            writer.println();
            writer.println("=== ТРАНЗАКЦИИ ===");

            for (Transaction t : wallet.getTransactions()) {
                writer.println(t);
            }

            writer.println();
            writer.println("=== КАТЕГОРИИ И БЮДЖЕТЫ ===");
            for (Category cat : wallet.getCategories().values()) {
                writer.printf("%s: Лимит %.2f, Потрачено %.2f\n",
                        cat.getName(), cat.getBudgetLimit(),
                        wallet.getExpensesByCategory(cat.getName()));
            }

            System.out.println("Данные экспортированы в файл: " + filename);
        } catch (IOException e) {
            System.err.println("Ошибка при экспорте данных: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        FinanceManager manager = new FinanceManager();
        manager.start();
    }
}