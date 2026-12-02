package kitchen.app;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        DaySales sales = new DaySales();
        Counter[] counters = {
            new DineInCounter(new String[] {"Pizza", "Soup", "Sushi", "Pasta"}, sales),
            new OnlineCounter(new String[] {"Soup", "Pasta", "Burger", "Pizza"}, sales)
        };
        Thread[] threads = new Thread[counters.length];
        for (int i = 0; i < counters.length; i++) {
            threads[i] = new Thread(counters[i], counters[i].getName());
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        int rejected = 0;
        System.out.println("---- Day summary ----");
        for (Counter counter : counters) {
            System.out.printf("%s: %d bill(s), %d rejected, Rs. %d%n",
                    counter.getName(), counter.getBills(), counter.getRejected(), counter.getAmount());
            rejected += counter.getRejected();
        }
        System.out.println("Total bills: " + sales.getBillCount());
        System.out.println("Rejected: " + rejected);
        System.out.println("Day total: Rs. " + sales.getTotal());
    }
}
final class Menu {
    private Menu() {
    }

    public static int price(String item) throws ItemUnavailableException {
        switch (item) {
            case "Pizza": return 300;
            case "Pasta": return 250;
            case "Soup": return 150;
            default: throw new ItemUnavailableException(item);
        }
    }
}
class ItemUnavailableException extends Exception {
    ItemUnavailableException(String item) {
        super(item + " is not on the menu.");
    }
}
class DaySales {
    private int billCount;
    private int total;
    public synchronized int issueBill(int amount) {
        billCount++;
        total += amount;
        return billCount;
    }
    public synchronized int getBillCount() {
        return billCount;
    }
    public synchronized int getTotal() {
        return total;
    }
}
abstract class Counter implements Runnable {
    private final String name;
    private final String[] items;
    private final DaySales sales;
    private int bills;
    private int rejected;
    private int amount;
    Counter(String name, String[] items, DaySales sales) {
        this.name = name;
        this.items = items;
        this.sales = sales;
    }
    protected abstract int extraCharge();
    @Override
    public void run() {
        for (String item : items) {
            try {
                int price = Menu.price(item) + extraCharge();
                Thread.sleep(50);
                int billNumber = sales.issueBill(price);
                bills++;
                amount += price;
                System.out.printf("B%02d %s %s Rs. %d%n", billNumber, name, item, price);
            } catch (ItemUnavailableException e) {
                rejected++;
                System.out.println(name + " rejected: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    public String getName() {
        return name;
    }
    public int getBills() {
        return bills;
    }
    public int getRejected() {
        return rejected;
    }
    public int getAmount() {
        return amount;
    }
}
class DineInCounter extends Counter {
    DineInCounter(String[] items, DaySales sales) {
        super("Dine-in", items, sales);
    }
    @Override
    protected int extraCharge() {
        return 20;
    }
}
class OnlineCounter extends Counter {
    OnlineCounter(String[] items, DaySales sales) {
        super("Online", items, sales);
    }
    @Override
    protected int extraCharge() {
        return 40;
    }
}