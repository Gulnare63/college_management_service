package az.beu.cms.dao.impl;

import az.beu.cms.dao.ProfessorDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Professor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static az.beu.cms.common.CommonUtils.getQueryString;

public class ProfessorDaoImpl implements ProfessorDao {

    public List<Professor> getAllProfessors() throws SQLException {
        List<Professor> professors = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection()) {
            String query = "SELECT * FROM professors WHERE state = 'active'";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Professor professor = new Professor();
                commonProfessorsStatement(professors, resultSet, professor);
            }
        }
        return professors;
    }

    public void insertProfessor(Scanner scanner) {
        System.out.print("Enter Professor First Name:");
        String firstName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Professor Last Name:");
        String lastName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Professor Middle Name:");
        String middleName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Department ID:");
        int departmentId = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter Email:");
        String email = scanner.nextLine();

        System.out.print("Enter Phone Number:");
        String phoneNumber = scanner.nextLine();

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());

        String checkDepartmentQuery = "SELECT COUNT(*) FROM departments WHERE ID = ? AND STATE = 'active'";
        String insertQuery = "INSERT INTO professors (ID, STATUS, MODIFICATION_DATE, FIRST_NAME, LAST_NAME, MIDDLE_NAME, DEPARTMENT_ID, EMAIL, PHONE, STATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DbConnection.getConnection()) {
            // Check if the department exists and is active
            try (PreparedStatement checkStatement = connection.prepareStatement(checkDepartmentQuery)) {
                checkStatement.setInt(1, departmentId);
                ResultSet resultSet = checkStatement.executeQuery();

                if (resultSet.next() && resultSet.getInt(1) > 0) {
                    // If department exists and is active, proceed with the insert
                    try (PreparedStatement statement = connection.prepareStatement(insertQuery)) {
                        statement.setString(1, generateProfessorId());
                        statement.setString(2, "I");
                        statement.setString(3, currentDate);
                        statement.setString(4, firstName);
                        statement.setString(5, lastName);
                        statement.setString(6, middleName);
                        statement.setInt(7, departmentId);
                        statement.setString(8, email);
                        statement.setString(9, phoneNumber);
                        statement.setString(10, "active");

                        statement.executeUpdate();
                        System.out.println("Professor inserted successfully.");
                    }
                } else {
                    System.out.println("Department with ID " + departmentId + " does not exist or is not active.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
    }

    public void updateProfessor(Scanner scanner) {
        System.out.print("Enter Professor ID:");
        String professorId = scanner.nextLine();

        List<Object> parameters = new ArrayList<>();
        StringBuilder query = new StringBuilder("UPDATE professors SET ");

        query.append("STATUS = ?, UPDATE_DATE = ?, ");
        parameters.add("U");
        parameters.add(new SimpleDateFormat("yyyyMMdd").format(new java.util.Date()));

        System.out.print("Enter First Name:");
        String firstName = scanner.nextLine();
        if (!firstName.isBlank()) {
            query.append("FIRST_NAME = ?, ");
            parameters.add(firstName.toUpperCase());
        }

        System.out.print("Enter Last Name:");
        String lastName = scanner.nextLine();
        if (!lastName.isBlank()) {
            query.append("LAST_NAME = ?, ");
            parameters.add(lastName.toUpperCase());
        }

        System.out.print("Enter Middle Name:");
        String middleName = scanner.nextLine();
        if (!middleName.isBlank()) {
            query.append("MIDDLE_NAME = ?, ");
            parameters.add(middleName.toUpperCase());
        }

        System.out.print("Enter Department ID:");
        String departmentId = scanner.nextLine();
        if (!departmentId.equals("")) {
            query.append("DEPARTMENT_ID = ?, ");
            parameters.add(departmentId);
        }

        System.out.print("Enter Email:");
        String email = scanner.nextLine();
        if (!email.isBlank()) {
            query.append("EMAIL = ?, ");
            parameters.add(email);
        }

        System.out.print("Enter Phone Number:");
        String phoneNumber = scanner.nextLine();
        if (!phoneNumber.isBlank()) {
            query.append("PHONE = ?, ");
            parameters.add(phoneNumber);
        }

        System.out.print("Enter State:");
        String state = scanner.nextLine();
        if (!state.isBlank()) {
            query.append("STATE = ? ");
            parameters.add(state);
        }

        if (query.toString().endsWith(", ")) {
            query.setLength(query.length() - 2);
        }

        query.append(" WHERE STATE != 'deleted' AND ID = ?");
        parameters.add(professorId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Professor updated successfully.");
            } else {
                System.out.println("No professor found with the provided ID or no changes made.");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
    }

    public void deleteProfessor(Scanner scanner) {
        System.out.print("Enter Professor ID to delete:");
        int professorId = Integer.parseInt(scanner.nextLine());

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String query = "UPDATE professors SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, currentDate);
            statement.setInt(2, professorId);

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Professor deleted successfully.");
            } else {
                System.out.println("No professor found with the provided ID.");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
    }

    public List<Professor> searchProfessors(Scanner scanner) {
        System.out.println("Search Professors:");

        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Middle Name: ");
        String middleName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Department ID: ");
        String departmentInput = scanner.nextLine();
        Integer departmentId = departmentInput.isEmpty() ? null : Integer.parseInt(departmentInput);

        System.out.print("Enter Email: ");
        String email = scanner.nextLine().toLowerCase();

        System.out.print("Enter Phone Number: ");
        String phoneNumber = scanner.nextLine();

        List<Professor> professors = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT distinct * FROM professors WHERE state = 'active'");

        if (!firstName.equals("")) {
            query.append(" AND FIRST_NAME = ?");
        }
        if (!lastName.equals("")) {
            query.append(" AND LAST_NAME = ?");
        }
        if (!middleName.equals("")) {
            query.append(" AND MIDDLE_NAME = ?");
        }
        if (departmentId != null) {
            query.append(" AND DEPARTMENT_ID = ?");
        }
        if (!email.equals("")) {
            query.append(" AND EMAIL = ?");
        }
        if (!phoneNumber.equals("")) {
            query.append(" AND PHONE = ?");
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            int index = 1;

            if (!firstName.equals("")) {
                statement.setString(index++, firstName);
            }
            if (!lastName.equals("")) {
                statement.setString(index++, lastName);
            }
            if (!middleName.equals("")) {
                statement.setString(index++, middleName);
            }
            if (departmentId != null) {
                statement.setInt(index++, departmentId);
            }
            if (!email.equals("")) {
                statement.setString(index++, email);
            }
            if (!phoneNumber.equals("")) {
                statement.setString(index++, phoneNumber);
            }

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Professor professor = new Professor();
                commonProfessorsStatement(professors, resultSet, professor);
            }

            if (professors.isEmpty()) {
                System.out.println("No professors found matching the criteria.");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return professors;
    }

    public Professor getProfessorById(Scanner scanner) {
        System.out.print("Enter Professor ID to get: ");
        String professorId = scanner.nextLine();

        String query = "SELECT * FROM professors WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, professorId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                Professor professor = new Professor();
                commonProfessorStatement(professor, resultSet);
                return professor;
            } else {
                System.out.println("No professor found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return null;
    }

    private String generateProfessorId() throws SQLException {
        // Query to retrieve the last inserted ID
        String query = "SELECT MAX(ID) FROM professors";

        return getQueryString(query);
    }

    private void commonProfessorStatement(Professor professor, ResultSet resultSet) throws SQLException {
        professor.setId(resultSet.getInt("ID"));
        professor.setStatus(resultSet.getString("STATUS"));
        professor.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        professor.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        professor.setFirstName(resultSet.getString("FIRST_NAME"));
        professor.setLastName(resultSet.getString("LAST_NAME"));
        professor.setMiddleName(resultSet.getString("MIDDLE_NAME"));
        professor.setDepartmentId(resultSet.getInt("DEPARTMENT_ID"));
        professor.setEmail(resultSet.getString("EMAIL"));
        professor.setPhoneNumber(resultSet.getString("PHONE"));
        professor.setState(resultSet.getString("STATE"));
    }

    private void commonProfessorsStatement(List<Professor> professors, ResultSet resultSet, Professor professor) throws SQLException {
        commonProfessorStatement(professor, resultSet);
        professors.add(professor);
    }
}
