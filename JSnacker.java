import java.sql.*;
import java.util.Scanner;


/**
 * Beschreibung der Klasse JSnacker.
 * Die Klasse JSnacker stellt eine Verbindung zu einer SQLite-Datenbank her und ermöglicht die Verwaltung von Snack-Daten über eine Konsolenschnittstelle.
 * Sie bietet folgende Funktionen:
 * Verbindung zur SQLite-Datenbank herstellen.
 * Fremdschlüsselüberprüfung aktivieren.
 * Alle gespeicherten Snacks anzeigen.
 * Neue Snacks in die Datenbank einfügen.
 * Benutzereingaben überprüfen.
 * SQL-Anweisungen mit PreparedStatement ausführen.
 * Die Klasse verwendet JDBC für die Datenbankkommunikation und ermöglicht eine einfache Interaktion mit den gespeicherten Snack-Daten.
 * 
 * @author (Ingrid kengne)
 * @version (10.12.2026)
 */

public class JSnacker
{
    private Connection conn;
    // wird benutzt um sicher zu stellen, dass die Fremdschlüssel überprüft werden
    private String enable_consistency = "PRAGMA foreign_keys = true;";
    private String sql_get_snacks = "SELECT * FROM Snack";
    private String sql_insert_snack = "INSERT INTO Snack (Name, Gewicht, Kalorien, UVP, hName) VALUES (?, ?, ?, ?, ?)";

    /**
     * Konstruktor für Objekte der Klasse JSnacker
     */
    public JSnacker(String dbFilePath)
    {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:" + dbFilePath);
            System.out.println("Connection to " + dbFilePath + " OK");
            enableForeignKeys();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        
        // Kleine Gemeinheit zum Verstaendnis. So lauefts auf jeden Fall nicht...
        JSnacker js = new JSnacker("snack.db");
        
        boolean stop = false;
        System.out.println("Snacker DB:");
        System.out.println("-----------");
        while (!stop) {
            System.out.println("a  = Print all Snacks");
            System.out.println("is = Insert new Snack");
            System.out.println("x  = Exit");
            
            Scanner sc = new Scanner(System.in);
            String l = sc.nextLine();
            if (l.equals("x")) {
                stop = true;
            } else {
                if (l.equals("a"))
                    js.printAllSnacks();
                if (l.equals("is"))
                    js.insertNewSnack();
                System.out.println();
            }
            
        }
        
        js.close();
    }
    
    public void printAllSnacks() {
        try {

// Hier Ihr Code...
            // wird benutzt um eine sql_ Anweisung vorzubereiten und auszuführen
            PreparedStatement pst = conn.prepareStatement(sql_get_snacks);
            // sql abfrage an die datenbank zu senden
            ResultSet rs = pst.executeQuery();
            // damit die Ergebnisse zeile für zeile gelesen werden

            while (rs.next()) {
                System.out.println(rs.getString("Name"));
                System.out.println(rs.getInt("Gewicht"));
                System.out.println(rs.getInt("Kalorien"));
                System.out.println(rs.getDouble("UVP"));
                System.out.println(rs.getString("hName"));
                System.out.println("----------------------");
            }

        }
        catch(SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public int insertNewSnack() {
        try {

// Hier Ihr Code...
            Scanner sc = new Scanner(System.in);
            System.out.println("Name des Snacks:");
            String name = sc.nextLine();
            if (name.isEmpty()) {
                System.out.println("Der Name darf nicht leer sein!");
                return 0;
            }

            System.out.println("Gewicht des Snacks:");
            int gewicht = Integer.parseInt(sc.nextLine());
            if (gewicht <= 0) {
                System.out.println("Das Gewicht muss positiv sein!");
                return 0;
            }

            System.out.println("Kalorien des Snacks:");
            int kalorien = Integer.parseInt(sc.nextLine());
            if (kalorien < 0) {
                System.out.println("Die Kalorien dürfen nicht negativ sein!");
                return 0;
            }

            System.out.println("UVP des Snacks:");
            double uvp = Double.parseDouble(sc.nextLine());
            if (uvp < 0) {
                System.out.println("Der Preis darf nicht negativ sein!");
                return 0;
            }

            System.out.println("Name des Herstellers:");
            String hName = sc.nextLine();
            if (hName.isEmpty()) {
                System.out.println("Der Herstellername darf nicht leer sein!");
                return 0;
            }


            PreparedStatement pst = conn.prepareStatement(sql_insert_snack);
            // mit diesem Anweisungen setzen wir die werte in die Platzhalter unserer sql_anweisung ein

            pst.setString(1, name);
            pst.setInt(2, gewicht);
            pst.setInt(3, kalorien);
            pst.setDouble(4, uvp);
            pst.setString(5, hName);

            int rows = pst.executeUpdate();
            System.out.println(rows + " Snack erfolgreich eingefügt.");
            return rows;


        }
        catch(SQLException e) {
            System.out.println(e.getMessage());
            return 0;
        }
        catch(Exception e) {
            System.out.println(e.getMessage());
            return 0;
        }

    }
    
    private void enableForeignKeys() {
        try {
            PreparedStatement pst = conn.prepareStatement(enable_consistency);
            pst.execute();
        }
        catch(SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    
    public void close() {
        try {
            conn.close();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }
    
}

