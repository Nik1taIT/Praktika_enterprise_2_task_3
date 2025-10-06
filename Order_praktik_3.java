import java.util.*;
import java.util.stream.Collectors;
public class Order_praktik_3 {
        public static void main(String[] args) {
        Restaurant r = new Restaurant("Cafe GPT");
        r.addMenuItem(new MenuItem(1, "Espresso", 70.0, Category.DRINK));
        r.addMenuItem(new MenuItem(2, "Cappuccino", 95.0, Category.DRINK));
        r.addMenuItem(new MenuItem(3, "Cheesecake", 120.0, Category.DESSERT));
        r.addMenuItem(new MenuItem(4, "Caesar Salad", 160.0, Category.MAIN));
        r.addMenuItem(new MenuItem(5, "Burger", 180.0, Category.MAIN));

        r.setAvailability(3, false);
        Order o1 = r.createOrder(101);

        try {
            r.addItemToOrder(o1.getId(), 1); // Espresso
            r.addItemToOrder(o1.getId(), 2); // Cappuccino
            try {
                r.addItemToOrder(o1.getId(), 3); // Cheesecake (unavailable)
            } catch (ItemUnavailableException e) {
                System.out.println("[INFO] - Order_praktik_3.java:21" + e.getMessage());
            }

            r.addItemToOrder(o1.getId(), 5); // Burger
            r.removeItemFromOrder(o1.getId(), 2);

            double total = r.calculateTotal(o1.getId());
            System.out.println("Замовлення # - Order_praktik_3.java:28" + o1.getId() + " сума: " + total + " грн");


            r.changeStatus(o1.getId(), OrderStatus.READY);
            r.changeStatus(o1.getId(), OrderStatus.COMPLETED);

        } catch (RuntimeException e) {
            System.err.println("Помилка: - Order_praktik_3.java:35" + e.getMessage());
        }

        Order o2 = r.createOrder(101);
        r.addItemToOrder(o2.getId(), 1);
        r.changeStatus(o2.getId(), OrderStatus.COMPLETED);

        Order o3 = r.createOrder(101);
        r.addItemToOrder(o3.getId(), 4);
        r.changeStatus(o3.getId(), OrderStatus.COMPLETED);

        Order o4 = r.createOrder(101);
        r.addItemToOrder(o4.getId(), 1);
        r.addItemToOrder(o4.getId(), 5);
        double totalWithDiscount = r.calculateTotal(o4.getId());
        System.out.println("Замовлення # - Order_praktik_3.java:50" + o4.getId() + " (постійний клієнт) сума: " + totalWithDiscount + " грн");

        Order o5 = r.createOrder(202);
        r.addItemToOrder(o5.getId(), 2);
        r.cancelOrder(o5.getId());
        System.out.println("Статус замовлення # - Order_praktik_3.java:55" + o5.getId() + ": " + r.getOrder(o5.getId()).getStatus());

        System.out.println("\n=== Усі замовлення === - Order_praktik_3.java:57");
        r.getAllOrders().forEach(System.out::println);
    }


    enum Category { DRINK, MAIN, DESSERT }

    enum OrderStatus { NEW, IN_PROGRESS, READY, COMPLETED, CANCELED }

    static class ItemUnavailableException extends RuntimeException {
        public ItemUnavailableException(String msg) { super(msg); }
    }

    static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(int id) { super("Замовлення з id=" + id + " не знайдено"); }
    }

    static class MenuItem {
        private final int id;
        private String name;
        private double price;
        private Category category;
        private boolean available = true;

        public MenuItem(int id, String name, double price, Category category) {
            if (id <= 0) throw new IllegalArgumentException("id має бути > 0");
            if (name == null || name.isBlank()) throw new IllegalArgumentException("name обов'язкове");
            if (price < 0) throw new IllegalArgumentException("price має бути >= 0");
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public Category getCategory() { return category; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }

        @Override public String toString() {
            return "MenuItem{id=" + id + ", name='" + name + '\'' +
                    ", price=" + price + ", category=" + category +
                    ", available=" + available + '}';
        }
    }

    static class Order {
        private final int id;
        private final int customerId;
        private final List<MenuItem> items = new ArrayList<>();
        private OrderStatus status = OrderStatus.NEW;
        private double totalPrice = 0.0;

        public Order(int id, int customerId) {
            this.id = id;
            this.customerId = customerId;
        }

        public int getId() { return id; }
        public int getCustomerId() { return customerId; }
        public List<MenuItem> getItems() { return Collections.unmodifiableList(items); }
        public OrderStatus getStatus() { return status; }
        public void setStatus(OrderStatus status) { this.status = status; }
        public double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

        public void addItem(MenuItem item) { items.add(item); }
        public boolean removeItemById(int menuItemId) {
            return items.removeIf(mi -> mi.getId() == menuItemId);
        }

        @Override public String toString() {
            String list = items.stream().map(MenuItem::getName).collect(Collectors.joining(", "));
            return "Order{id=" + id + ", customerId=" + customerId +
                    ", items=[" + list + "], status=" + status +
                    ", totalPrice=" + totalPrice + '}';
        }
    }

    static class Restaurant {
        private final String name;
        private final Map<Integer, MenuItem> menu = new HashMap<>();
        private final Map<Integer, Order> orders = new LinkedHashMap<>();
        private int nextOrderId = 1;

        private final Map<Integer, Integer> completedByCustomer = new HashMap<>();

        public Restaurant(String name) { this.name = name; }

        public void addMenuItem(MenuItem item) { menu.put(item.getId(), item); }
        public void setAvailability(int menuItemId, boolean available) {
            MenuItem mi = menu.get(menuItemId);
            if (mi != null) mi.setAvailable(available);
        }


        public Order createOrder(int customerId) {
            Order o = new Order(nextOrderId++, customerId);
            orders.put(o.getId(), o);
            return o;
        }

        public Order getOrder(int orderId) {
            Order o = orders.get(orderId);
            if (o == null) throw new OrderNotFoundException(orderId);
            return o;
        }

        public List<Order> getAllOrders() { return new ArrayList<>(orders.values()); }

        public void addItemToOrder(int orderId, int menuItemId) {
            Order o = getOrder(orderId);
            if (o.getStatus() == OrderStatus.CANCELED || o.getStatus() == OrderStatus.COMPLETED)
                throw new IllegalStateException("Не можна редагувати завершене/скасоване замовлення");

            MenuItem mi = menu.get(menuItemId);
            if (mi == null) throw new IllegalArgumentException("Страви з id=" + menuItemId + " не існує");
            if (!mi.isAvailable()) throw new ItemUnavailableException("Страва \"" + mi.getName() + "\" недоступна");

            o.addItem(mi);
        }

        public void removeItemFromOrder(int orderId, int menuItemId) {
            Order o = getOrder(orderId);
            boolean removed = o.removeItemById(menuItemId);
            if (!removed) throw new IllegalArgumentException("У замовленні немає позиції id=" + menuItemId);
        }

        public void changeStatus(int orderId, OrderStatus newStatus) {
            Order o = getOrder(orderId);

            if (o.getStatus() == OrderStatus.CANCELED || o.getStatus() == OrderStatus.COMPLETED)
                throw new IllegalStateException("Статус уже фінальний: " + o.getStatus());

            o.setStatus(newStatus);

            if (newStatus == OrderStatus.COMPLETED) {
                completedByCustomer.merge(o.getCustomerId(), 1, Integer::sum);
            }
        }

        public void cancelOrder(int orderId) {
            Order o = getOrder(orderId);
            o.setStatus(OrderStatus.CANCELED);
            o.setTotalPrice(0.0);
        }


        public double calculateTotal(int orderId) {
            Order o = getOrder(orderId);
            double sum = o.getItems().stream().mapToDouble(MenuItem::getPrice).sum();


            int done = completedByCustomer.getOrDefault(o.getCustomerId(), 0);
            if (done >= 3) {
                sum = sum * 0.90; // 10% off
            }

            o.setTotalPrice(round(sum));
            return o.getTotalPrice();
        }

        private static double round(double v) {
            return Math.round(v * 100.0) / 100.0;
        }
    }
}
