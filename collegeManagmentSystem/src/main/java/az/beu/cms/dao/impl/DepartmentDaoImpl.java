package az.beu.cms.dao.impl;

import az.beu.cms.dao.DepartmentDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static az.beu.cms.common.CommonUtils.getQueryString;

public class DepartmentDaoImpl implements DepartmentDao {

    public List<Department> getAllDepartments() throws SQLException {
        List<Department> departments = new ArrayList<>();

        try (Connection connection = DbConnection.getConnection()) {
            String query = "SELECT * FROM departments WHERE STATE = 'active'";

            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Department department = new Department();

                commonDepartmentsStatement(department, departments, resultSet);
            }
        }

        return departments;
    }

    public void insertDepartment(Scanner scanner) {
        System.out.print("Enter Department Name: ");
        String departmentName = scanner.nextLine();

        // Prepares the insert query for the new department
        String query = "INSERT INTO departments (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, DEPARTMENT_NAME, STATE) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        // Gets the current date in 'yyyyMMdd' format using SimpleDateFormat
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String currentDate = sdf.format(new java.util.Date());

        // Prepares the validation query (check if a department with the same name exists?)
        String checkQuery = "SELECT COUNT(*) FROM departments WHERE state = 'active' AND DEPARTMENT_NAME = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {

            // Sets the parameters for the validation query
            checkStatement.setString(1, departmentName);

            ResultSet resultSet = checkStatement.executeQuery();
            resultSet.next();  // Fetches the result

            // If the result is greater than 0, the department exists, do not perform insert
            if (resultSet.getInt(1) > 0) {
                System.out.println("Department with the same name already exists.");
                return;
            }

            // Assign a new ID (example method; replace with your actual implementation)
            String newDepartmentId = generateDepartmentId();

            // If department doesn't exist, execute insert query
            try (PreparedStatement statement = connection.prepareStatement(query)) {

                // Sets parameters for the prepared statement
                statement.setString(1, newDepartmentId);
                statement.setString(2, "I");
                statement.setString(3, currentDate);
                statement.setNull(4, java.sql.Types.NULL);
                statement.setString(5, departmentName);
                statement.setString(6, "active");

                statement.executeUpdate();
                System.out.println("Department inserted successfully.");
            }

        } catch (SQLException e) {
            System.out.println("Error inserting department: " + e.getMessage());
        }
    }

    public void updateDepartment(Scanner scanner) throws SQLException {
        System.out.print("Enter Department ID: ");
        int departmentId = scanner.nextInt();

        System.out.print("Enter Department Name: ");
        String departmentName = scanner.nextLine();

        System.out.print("Enter Department State: ");
        String departmentState = scanner.nextLine();

        StringBuilder query = new StringBuilder("UPDATE departments SET ");
        List<Object> parameters = new ArrayList<>();

        query.append("STATUS = ?, UPDATE_DATE = ?, ");
        parameters.add("U");
        parameters.add(new SimpleDateFormat("yyyyMMdd").format(new Date()));

        if (departmentName != null && !departmentName.isEmpty()) {
            query.append("DEPARTMENT_NAME = ?, ");
            parameters.add(departmentName);
        }
        if (departmentState != null && !departmentState.isEmpty()) {
            query.append("STATE = ? ");
            parameters.add(departmentState);
        }

        query.append("WHERE STATE != 'deleted' AND ID = ?");
        parameters.add(departmentId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {
            if (isDepartmentExists(departmentId, "put")) {
                for (int i = 0; i < parameters.size(); i++) {
                    statement.setObject(i + 1, parameters.get(i));
                }

                statement.executeUpdate();
                System.out.println("Department updated successfully.");
            } else {
                System.out.println("No department found with the given ID.");
            }
        }
    }

    public void deleteDepartment(Scanner scanner) throws SQLException {
        System.out.print("Enter Department ID: ");
        int departmentId = scanner.nextInt();

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new java.util.Date());
        String query = "UPDATE departments SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (isDepartmentExists(departmentId, "delete")) {
                statement.setString(1, currentDate);
                statement.setInt(2, departmentId);

                int rowsAffected = statement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Department deleted successfully.");
                } else {
                    System.out.println("No department found with the given ID.");
                }
            } else {
                System.out.println("No department found with the given ID.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting department: " + e.getMessage());
        }
    }

    public boolean isDepartmentExists(int departmentId, String type) throws SQLException {
        String query;
        if (type.equals("put")) {
            query = "select count(*)\n" +
                    "from departments d\n" +
                    "where STATE != 'deleted'\n" +
                    "  AND ID = ?";
        } else {
            query = "select count(*)\n" +
                    "from departments d\n" +
                    "where STATE != 'deleted'\n" +
                    "  AND ID not in (select c.DEPARTMENT_ID from courses c where c.DEPARTMENT_ID = d.ID)\n" +
                    "  AND ID = ?";
        }
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, departmentId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        }
        return false;
    }

    public List<Department> searchDepartments(Scanner scanner) throws SQLException {
        System.out.print("Enter Department State: ");
        String state = scanner.nextLine().trim();

        System.out.print("Enter Department Name: ");
        String departmentName = scanner.nextLine().trim();

        if (!state.equals("")) {
            state = "active";
        }

        List<Department> departments = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT * FROM departments");

        if (!state.equals("")) {
            query.append(" WHERE STATE LIKE ?");
        }

        if (!departmentName.equals("")) {
            query.append(" AND DEPARTMENT_NAME LIKE ?");
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            int index = 1;

            if (!state.equals("")) {
                statement.setString(index++, "%" + state.toLowerCase() + "%");
            }

            if (!departmentName.equals("")) {
                statement.setString(index++, "%" + departmentName.toUpperCase() + "%");
            }

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Department department = new Department();
                commonDepartmentsStatement(department, departments, resultSet);
            }
        }
        return departments;
    }

    public Department getDepartmentById(Scanner scanner) {
        Department department = new Department();

        System.out.print("Enter Department ID to get: ");
        String departmentId = scanner.nextLine();

        String query = "SELECT * FROM departments WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, departmentId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                commonDepartmentStatement(department, resultSet);
            } else {
                System.out.println("No department found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return department;
    }

    private void commonDepartmentsStatement(Department department, List<Department> departments, ResultSet resultSet) throws SQLException {
        commonDepartmentStatement(department, resultSet);
        departments.add(department);
    }

    private void commonDepartmentStatement(Department department, ResultSet resultSet) throws SQLException {
        department.setId(resultSet.getInt("ID"));
        department.setStatus(resultSet.getString("STATUS"));
        department.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        department.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        department.setDepartmentName(resultSet.getString("DEPARTMENT_NAME"));
        department.setState(resultSet.getString("STATE"));
    }

    private String generateDepartmentId() throws SQLException {
        // Query to retrieve the last inserted ID
        String query = "SELECT MAX(ID) FROM departments";

        return getQueryString(query);
    }
}
