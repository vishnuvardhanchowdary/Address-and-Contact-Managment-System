import java.sql.*;
import java.util.*;

// ===========================
// CONTACT CLASS (OOP - CO5)
// ===========================
class Contact {
    int id;
    String name;
    String phone;
    String email;
    String address;

    public Contact(int id, String name, String phone, String email, String address) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public Contact(String name, String phone, String email, String address) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }
}

// =====================================
// INTERFACE (ABSTRACTION - CO5)
// =====================================
interface ContactDAO {
    void addContact(Contact contact);
    List<Contact> getAllContacts();
    void updateContact(int id, String newPhone, String newAddress);
    void deleteContact(int id);
}

// ====================================================================
// DAO IMPLEMENTATION (POLYMORPHISM + EXTENSIBILITY - CO5)
// ====================================================================
class MySQLContactDAO implements ContactDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/addressbook_db";
    private static final String USER = "root";
    private static final String PASS = "MySQL@123";

    public Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            System.out.println("Connection Error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void addContact(Contact contact) {
        String sql = "INSERT INTO contacts (name, phone, email, address) VALUES (?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, contact.name);
            pst.setString(2, contact.phone);
            pst.setString(3, contact.email);
            pst.setString(4, contact.address);
            pst.executeUpdate();
            System.out.println("✅ Contact Added!");
        } catch (Exception e) {
            System.out.println("Add Error: " + e.getMessage());
        }
    }

    @Override
    public List<Contact> getAllContacts() {
        List<Contact> list = new ArrayList<>();
        String sql = "SELECT * FROM contacts";

        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Contact(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                ));
            }

        } catch (Exception e) {
            System.out.println("Fetch Error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public void updateContact(int id, String newPhone, String newAddress) {
        String sql = "UPDATE contacts SET phone=?, address=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, newPhone);
            pst.setString(2, newAddress);
            pst.setInt(3, id);

            if (pst.executeUpdate() > 0)
                System.out.println("✅ Contact Updated!");
            else
                System.out.println("❌ Contact ID Not Found");

        } catch (Exception e) {
            System.out.println("Update Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteContact(int id) {
        String sql = "DELETE FROM contacts WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            if (pst.executeUpdate() > 0)
                System.out.println("✅ Contact Deleted!");
            else
                System.out.println("❌ Contact ID Not Found");

        } catch (Exception e) {
            System.out.println("Delete Error: " + e.getMessage());
        }
    }
}

// ====================================================================
// MAIN CLASS (USES POLYMORPHISM - CO5)
// ====================================================================
public class AddressBook {

    static Scanner scanner = new Scanner(System.in);

    // Polymorphism → we use interface type
    static ContactDAO dao = new MySQLContactDAO();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n=== ADDRESS BOOK SYSTEM (CO5 OOP Version) ===");
            System.out.println("1. Add Contact");
            System.out.println("2. View All Contacts");
            System.out.println("3. Update Contact");
            System.out.println("4. Delete Contact");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> addContactUI();
                case 2 -> viewContactsUI();
                case 3 -> updateContactUI();
                case 4 -> deleteContactUI();
                case 5 -> {
                    System.out.println("👋 Goodbye!");
                    return;
                }
                default -> System.out.println("❌ Invalid Choice");
            }
        }
    }

    // =====================
    // UI METHODS
    // =====================
    public static void addContactUI() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Address: ");
        String address = scanner.nextLine();

        dao.addContact(new Contact(name, phone, email, address));
    }

    public static void viewContactsUI() {
        List<Contact> list = dao.getAllContacts();

        System.out.println("\n--- CONTACT LIST ---");
        System.out.printf("%-5s %-20s %-15s %-25s %-30s%n", "ID", "Name", "Phone", "Email", "Address");
        System.out.println("----------------------------------------------------------------------------");

        for (Contact c : list) {
            System.out.printf("%-5d %-20s %-15s %-25s %-30s%n",
                    c.id, c.name, c.phone, c.email, c.address);
        }
    }

    public static void updateContactUI() {
        System.out.print("Enter ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("New Phone: ");
        String phone = scanner.nextLine();
        System.out.print("New Address: ");
        String address = scanner.nextLine();

        dao.updateContact(id, phone, address);
    }

    public static void deleteContactUI() {
        System.out.print("Enter ID: ");
        int id = scanner.nextInt();

        dao.deleteContact(id);
    }
}