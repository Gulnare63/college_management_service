package az.beu.cms.common;

import az.beu.cms.databaseConnection.DbConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CommonUtils {

    public static String getQueryString(String query) throws SQLException {
        try (Connection connection = DbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            if (resultSet.next()) {
                // Retrieves the last ID and increments it by 1
                int lastId = resultSet.getInt(1);
                return String.format("%06d", lastId + 1); // Returns in 6-digit format
            } else {
                return "000001";
            }
        }
    }

}
