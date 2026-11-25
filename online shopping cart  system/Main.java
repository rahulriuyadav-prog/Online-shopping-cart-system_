import java.io.*;
import java.util.*;

public class Main {
    // Node of our own linked list (the cart)
    static class Node {
        String id, name;
        int price, qty;
        Node next;
        Node(String id, String name, int price, int qty) {
            this.id = id; this.name = name; this.price = price; this.qty = qty;
        }
        int total() { return price * qty; }
    }

    static HashMap<String, String[]> products = new LinkedHashMap<>(); // id -> {name, price}
    static Node head = null;                                           // linked list head
    static Stack<Node> history = new Stack<>();                        // for "remove last"
    static Scanner sc = new Scanner(System.in);

    static void loadProducts() {
        try (BufferedReader br = new BufferedReader(new FileReader("products.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.trim().split(",");          // ID,Name,Price
                if (p.length == 3) products.put(p[0].toUpperCase(), new String[]{p[1], p[2]});
            }
        } catch (IOException e) {
            System.out.println("Could not read products.txt");
        }
    }

    static void saveData() {
        try (PrintWriter pw = new PrintWriter("products.txt")) {
            for (String id : products.keySet())
                pw.println(id + "," + products.get(id)[0] + "," + products.get(id)[1]);
        } catch (IOException e) { System.out.println("Could not save products.txt"); }
        try (PrintWriter pw = new PrintWriter("cart.txt")) {
            for (Node c = head; c != null; c = c.next)
                pw.println(c.id + "," + c.name + "," + c.qty + "," + c.total());
            pw.println("TOTAL," + total());
        } catch (IOException e) { System.out.println("Could not save cart.txt"); }
    }

    static void viewProducts() {
        for (String id : products.keySet())
            System.out.println(id + " | " + products.get(id)[0] + " | " + products.get(id)[1]);
    }

    static void addToCart() {
        System.out.print("Product ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        String[] p = products.get(id);
        if (p == null) { System.out.println("Product " + id + " not found."); return; }
        System.out.print("Quantity: ");
        int qty;
        try { qty = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { qty = 0; }
        if (qty <= 0) { System.out.println("Quantity must be a positive whole number."); return; }

        Node n = new Node(id, p[0], Integer.parseInt(p[1]), qty);
        if (head == null) head = n;
        else { Node c = head; while (c.next != null) c = c.next; c.next = n; }
        history.push(n);
        System.out.println("Added: " + n.name + " x" + qty + " = " + n.total());
    }

    static int total() {
        int sum = 0;
        for (Node c = head; c != null; c = c.next) sum += c.total();
        return sum;
    }

    static void printCart() {
        int i = 1;
        for (Node c = head; c != null; c = c.next)
            System.out.println(i++ + ". " + c.name + " | " + c.total());
    }

    static void viewCart() {
        if (head == null) System.out.println("Your cart is empty.");
        else printCart();
        System.out.println("Total: " + total());
    }

    static void removeLast() {
        if (history.isEmpty()) { System.out.println("Nothing to remove."); return; }
        Node last = history.pop();
        if (head == last) head = head.next;
        else {
            Node c = head;
            while (c.next != last) c = c.next;
            c.next = last.next;
        }
        System.out.println("Removed: " + last.name + " x" + last.qty);
    }

    // Insertion sort on the linked list, highest total first
    static void sortCart() {
        Node sorted = null, cur = head;
        while (cur != null) {
            Node nxt = cur.next;
            if (sorted == null || cur.total() > sorted.total()) { cur.next = sorted; sorted = cur; }
            else {
                Node p = sorted;
                while (p.next != null && p.next.total() >= cur.total()) p = p.next;
                cur.next = p.next; p.next = cur;
            }
            cur = nxt;
        }
        head = sorted;
        if (head == null) System.out.println("Your cart is empty.");
        else printCart();
    }

    static void checkout() {
        if (head == null) { System.out.println("Your cart is empty."); return; }
        System.out.println("Order placed. Total: " + total());
        head = null;
        history.clear();
    }

    public static void main(String[] args) {
        loadProducts();
        while (true) {
            System.out.println("\n1.View products 2.Add to cart 3.View cart 4.Remove last"
                    + " 5.Sort cart 6.Checkout 7.Exit");
            System.out.print("Choose an option: ");
            if (!sc.hasNextLine()) break;
            String ch = sc.nextLine().trim();
            if (ch.equals("7")) break;
            switch (ch) {
                case "1": viewProducts(); break;
                case "2": addToCart(); break;
                case "3": viewCart(); break;
                case "4": removeLast(); break;
                case "5": sortCart(); break;
                case "6": checkout(); break;
                default: System.out.println("Invalid option.");
            }
        }
        saveData();
        System.out.println("Data saved. Goodbye!");
    }
}
