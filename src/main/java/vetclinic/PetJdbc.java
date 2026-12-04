package vetclinic;

import java.sql.*;

public class PetJdbc {

    private static final String URL = "jdbc:mysql://localhost:3306/vetclinic";
    private static final String USER = "root";
    private static final String PASSWORD = System.getenv("MYSQL_PASSWORD");

    public static void main(String[] args) throws SQLException {

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to database!");

            String sql = "SELECT * FROM vetclinic.pet";

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    System.out.println(
                            result.getInt("id") + " | " +
                                    result.getString("name") + " | " +
                                    result.getInt("species_id") + " | " +
                                    result.getInt("owner_id")
                    );
                }
            }
        }

        // Call the search method
        System.out.println("Search result:");
        findPetsByName("Rex");
    }

    // Task 8: Find pets by name
    public static void findPetsByName(String name) throws SQLException {

        String sql = "SELECT * FROM vetclinic.pet WHERE name = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    System.out.println(
                            result.getInt("id") + " | " +
                                    result.getString("name") + " | " +
                                    result.getInt("species_id") + " | " +
                                    result.getInt("owner_id")
                    );
                }
            }
        }
    }
}