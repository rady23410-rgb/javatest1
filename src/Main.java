import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Integer, MenuItem> menu = new LinkedHashMap<>();
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05"); // 5% tax

    public static void main(String[] args) {
        loadMenu();

        Map<Integer, Integer> order = new LinkedHashMap<>();
        boolean running = true;

        while (running) {
            System.out.println("\n=== Restaurant Billing System ===");
            System.out.println("1. Display Menu");
            System.out.println("2. Add Item to Order");
            System.out.println("3. View Order");
            System.out.println("4. Remove Item from Order");
            System.out.println("5. Checkout");
            System.out.println("6. Exit");

            int choice = readInt("Choose an option: ", 1, 6);

            switch (choice) {
                case 1:
                    displayMenu();
                    break;
                case 2:
                    addItemToOrder(order);
                    break;
                case 3:
                    displayOrder(order);
                    break;
                case 4:
                    removeItemFromOrder(order);
                    break;
                case 5:
                    if (order.isEmpty()) {
                        System.out.println("Your order is empty.");
                    } else {
                        checkout(order);
                        order.clear();
                    }
                    break;
                case 6:
                    if (order.isEmpty()) {
                        running = false;
                        System.out.println("Thank you. Goodbye!");
                    } else {
                        System.out.println("Please checkout or remove your items before exiting.");
                    }
                    break;
                default:
                    // The input is limited to options 1–6.
                    break;
            }
        }

        scanner.close();
    }

    private static void loadMenu() {
        menu.put(1, new MenuItem(1, "Chicken Burger", new BigDecimal("6.50")));
        menu.put(2, new MenuItem(2, "Veggie Pizza", new BigDecimal("8.75")));
        menu.put(3, new MenuItem(3, "Pasta Alfredo", new BigDecimal("9.25")));
        menu.put(4, new MenuItem(4, "Caesar Salad", new BigDecimal("5.50")));
        menu.put(5, new MenuItem(5, "French Fries", new BigDecimal("3.00")));
        menu.put(6, new MenuItem(6, "Soft Drink", new BigDecimal("1.75")));
        menu.put(7, new MenuItem(7, "Coffee", new BigDecimal("2.25")));
    }

    private static void displayMenu() {
        System.out.println("\n--- Restaurant Menu ---");
        System.out.printf(Locale.US, "%-5s %-22s %10s%n", "ID", "Item", "Price");
        System.out.println("----------------------------------------");

        for (MenuItem item : menu.values()) {
            System.out.printf(
                    Locale.US,
                    "%-5d %-22s %10s%n",
                    item.getId(),
                    item.getName(),
                    money(item.getPrice())
            );
        }
    }

    private static void addItemToOrder(Map<Integer, Integer> order) {
        displayMenu();

        int itemId = readInt("Enter the item ID: ", 1, menu.size());
        int quantity = readInt("Enter the quantity: ", 1, 1000);

        order.put(itemId, order.getOrDefault(itemId, 0) + quantity);
        System.out.println(quantity + " x " + menu.get(itemId).getName() + " added to the order.");
    }

    private static void displayOrder(Map<Integer, Integer> order) {
        if (order.isEmpty()) {
            System.out.println("\nYour order is empty.");
            return;
        }

        System.out.println("\n--- Current Order ---");
        printOrderItems(order);
        System.out.println("Subtotal: " + money(calculateSubtotal(order)));
    }

    private static void removeItemFromOrder(Map<Integer, Integer> order) {
        if (order.isEmpty()) {
            System.out.println("Your order is empty.");
            return;
        }

        displayOrder(order);

        int itemId = readInt("Enter the item ID to remove: ", 1, menu.size());
        Integer currentQuantity = order.get(itemId);

        if (currentQuantity == null) {
            System.out.println("That item is not in your order.");
            return;
        }

        int quantityToRemove = readInt(
                "Quantity to remove (1-" + currentQuantity + "): ",
                1,
                currentQuantity
        );

        if (quantityToRemove == currentQuantity) {
            order.remove(itemId);
        } else {
            order.put(itemId, currentQuantity - quantityToRemove);
        }

        System.out.println("Item removed from the order.");
    }

    private static void checkout(Map<Integer, Integer> order) {
        BigDecimal subtotal = calculateSubtotal(order);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        System.out.println("\n========== BILL ==========");
        printOrderItems(order);
        System.out.println("-------------------------");
        printAmount("Subtotal:", subtotal);

        String taxPercent = TAX_RATE
                .multiply(new BigDecimal("100"))
                .stripTrailingZeros()
                .toPlainString();
        printAmount("Tax (" + taxPercent + "%):", tax);
        printAmount("Total:", total);

        BigDecimal amountPaid = readPayment(total);
        BigDecimal change = amountPaid.subtract(total);

        printAmount("Amount received:", amountPaid);
        printAmount("Change:", change);
        System.out.println("=========================");
        System.out.println("Thank you for your order!");
    }

    private static void printOrderItems(Map<Integer, Integer> order) {
        System.out.printf(
                Locale.US,
                "%-22s %5s %10s %12s%n",
                "Item",
                "Qty",
                "Unit Price",
                "Amount"
        );
        System.out.println("----------------------------------------------------------");

        for (Map.Entry<Integer, Integer> entry : order.entrySet()) {
            MenuItem item = menu.get(entry.getKey());
            int quantity = entry.getValue();
            BigDecimal amount = item.getPrice().multiply(BigDecimal.valueOf(quantity));

            System.out.printf(
                    Locale.US,
                    "%-22s %5d %10s %12s%n",
                    item.getName(),
                    quantity,
                    money(item.getPrice()),
                    money(amount)
            );
        }
    }

    private static BigDecimal calculateSubtotal(Map<Integer, Integer> order) {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entry : order.entrySet()) {
            MenuItem item = menu.get(entry.getKey());
            BigDecimal amount = item.getPrice()
                    .multiply(BigDecimal.valueOf(entry.getValue()));
            subtotal = subtotal.add(amount);
        }

        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal readPayment(BigDecimal total) {
        while (true) {
            System.out.print("Cash received: $");
            String line = scanner.nextLine().trim();

            try {
                BigDecimal amount = new BigDecimal(line)
                        .setScale(2, RoundingMode.UNNECESSARY);

                if (amount.signum() < 0) {
                    System.out.println("Amount cannot be negative.");
                } else if (amount.compareTo(total) < 0) {
                    System.out.println("The amount received is less than the total.");
                } else {
                    return amount;
                }
            } catch (NumberFormatException | ArithmeticException e) {
                System.out.println("Enter a valid amount with no more than two decimal places.");
            }
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(line);

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println("Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static void printAmount(String label, BigDecimal amount) {
        System.out.printf(Locale.US, "%-30s %15s%n", label, money(amount));
    }

    private static String money(BigDecimal amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    private static class MenuItem {
        private final int id;
        private final String name;
        private final BigDecimal price;

        private MenuItem(int id, String name, BigDecimal price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public BigDecimal getPrice() {
            return price;
        }
    }
}