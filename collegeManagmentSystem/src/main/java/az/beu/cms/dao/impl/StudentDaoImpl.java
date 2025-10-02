package az.beu.cms.dao.impl;

import az.beu.cms.dao.StudentDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Student;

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

public class StudentDaoImpl implements StudentDao {

    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection()) {
            String query = "SELECT * FROM students WHERE state = 'active'";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Student student = new Student();
                commonStudentsStatement(students, resultSet, student);
            }
            return students;
        }
    }

    public void insertStudent(Scanner scanner) {
        System.out.println("\n--- Add New Student ---");

        try {
            String studentId = generateStudentId();

            System.out.print("Enter First Name: ");
            String firstName = scanner.nextLine();

            System.out.print("Enter Last Name: ");
            String lastName = scanner.nextLine();

            System.out.print("Enter Middle Name: ");
            String middleName = scanner.nextLine();

            System.out.print("Enter Date of Birth (yyyy-mm-dd): ");
            String dateOfBirth = scanner.nextLine();

            System.out.print("Enter Gender (male/female): ");
            String gender = scanner.nextLine();

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            System.out.print("Enter Phone Number: ");
            String phoneNumber = scanner.nextLine();

            System.out.print("Enter Enrollment Year: ");
            int enrollmentYear = scanner.nextInt();
            scanner.nextLine();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String currentDate = sdf.format(new Date());

            String sql = "INSERT INTO students (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, FIRST_NAME, LAST_NAME, MIDDLE_NAME, DATE_OF_BIRTH, GENDER, EMAIL, PHONE, ENROLLMENT_YEAR, STATE) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            String checkQuery = "SELECT COUNT(*) FROM students WHERE state = 'active' AND EMAIL = ? AND PHONE = ?";

            try (Connection connection = DbConnection.getConnection();
                 PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {

                checkStatement.setString(1, email);
                checkStatement.setString(2, phoneNumber);

                ResultSet resultSet = checkStatement.executeQuery();
                resultSet.next();

                if (resultSet.getInt(1) > 0) {
                    throw new SQLException("Student with the same email and phone number already exists");
                }

                try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                    preparedStatement.setString(1, studentId);
                    preparedStatement.setString(2, "I");
                    preparedStatement.setString(3, currentDate);
                    preparedStatement.setNull(4, java.sql.Types.NULL);
                    preparedStatement.setString(5, firstName);
                    preparedStatement.setString(6, lastName);
                    preparedStatement.setString(7, middleName);
                    preparedStatement.setString(8, dateOfBirth);
                    preparedStatement.setString(9, gender);
                    preparedStatement.setString(10, email);
                    preparedStatement.setString(11, phoneNumber);
                    preparedStatement.setInt(12, enrollmentYear);
                    preparedStatement.setString(13, "active");

                    int rowsInserted = preparedStatement.executeUpdate();

                    if (rowsInserted > 0) {
                        System.out.println("Student added successfully.");
                    }
                } catch (SQLException e) {
                    System.out.println("Error while adding student: " + e.getMessage());
                }
            } catch (SQLException e) {
                System.out.println("Error while checking student: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Error generating Student ID: " + e.getMessage());
        }
    }

    public void updateStudent(Scanner scanner) throws SQLException {
        StringBuilder query = new StringBuilder("UPDATE students SET ");
        List<Object> parameters = new ArrayList<>();
        boolean first = true;

        query.append("STATUS = ?");
        parameters.add("U");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = sdf.format(new Date());

        query.append(", UPDATE_DATE = ?, ");
        parameters.add(formattedDate.toUpperCase());

        System.out.print("Enter First Name: ");
        String firstName = scanner.nextLine();

        if (!firstName.equals("")) {
            query.append("FIRST_NAME = ?");
            parameters.add(firstName.toUpperCase());
            first = false;
        }

        System.out.print("Enter Last Name: ");
        String lastName = scanner.nextLine();
        if (!lastName.equals("")) {
            if (!first) query.append(", ");
            query.append("LAST_NAME = ?");
            parameters.add(lastName.toUpperCase());
            first = false;
        }
        System.out.print("Enter Middle Name: ");
        String middleName = scanner.nextLine();
        if (!middleName.equals("")) {
            if (!first) query.append(", ");
            query.append("MIDDLE_NAME = ?");
            parameters.add(middleName.toUpperCase());
            first = false;
        }
        System.out.print("Enter Date of Birth (yyyy-mm-dd): ");
        String dobInput = scanner.nextLine();
        if (!dobInput.equals("")) {
            if (!first) query.append(", ");
            query.append("DATE_OF_BIRTH = ?");
            parameters.add(dobInput.toUpperCase());
            first = false;
        }
        System.out.print("Enter Gender (male/female): ");
        String gender = scanner.nextLine();
        if (!gender.equals("")) {
            if (!first) query.append(", ");
            query.append("GENDER = ?");
            parameters.add(gender.toLowerCase());
            first = false;
        }
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        if (!email.equals("")) {
            if (!first) query.append(", ");
            query.append("EMAIL = ?");
            parameters.add(email.toLowerCase());
            first = false;
        }
        System.out.print("Enter Phone Number: ");
        String phoneNumber = scanner.nextLine();
        if (!phoneNumber.equals("")) {
            if (!first) query.append(", ");
            query.append("PHONE = ?");
            parameters.add(phoneNumber);
            first = false;
        }
        System.out.print("Enter Enrollment Year: ");
        String enrollmentYearInput = scanner.nextLine();
        if (!enrollmentYearInput.equals("")) {
            if (!first) query.append(", ");
            query.append("ENROLLMENT_YEAR = ?");
            parameters.add(enrollmentYearInput);
            first = false;
        }
        System.out.print("Enter State (active/deleted): ");
        String state = scanner.nextLine();
        if (!state.equals("")) {
            if (!first) query.append(", ");
            query.append("STATE = ?");
            parameters.add(state.toLowerCase());
        }
        query.append(" WHERE STATE != 'deleted' AND ID = ?");

        System.out.print("Enter Student ID to update: ");
        String studentId = scanner.nextLine();
        parameters.add(studentId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Student updated successfully.");
            } else {
                System.out.println("Can`t updated.");
            }
        }
    }

    public void deleteStudent(Scanner scanner) throws SQLException {
        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new Date());

        String query = "UPDATE students SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE ID = ?";

        System.out.print("Enter Student ID to delete: ");
        int studentId = scanner.nextInt();
        scanner.nextLine();
        if (isStudentExists(studentId)) {
            try (Connection connection = DbConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {

                statement.setString(1, currentDate);
                statement.setInt(2, studentId);

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated > 0) {
                    System.out.println("Student deleted successfully.");
                } else {
                    System.out.println("No student found with the provided ID.");
                }
            } catch (SQLException e) {
                System.out.println("Error while deleting student: " + e.getMessage());
            }

        } else {
            System.out.println("No student found with the provided ID");
        }
    }

    public List<Student> searchStudents(Scanner scanner) throws SQLException {

        System.out.print("Enter First Name:");
        String firstName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Last Name:");
        String lastName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Middle Name:");
        String middleName = scanner.nextLine().toUpperCase();

        System.out.print("Enter Date of Birth (yyyy-mm-dd):");
        String dateOfBirth = scanner.nextLine();

        System.out.print("Enter Gender:");
        String gender = scanner.nextLine();

        System.out.print("Enter Email:");
        String email = scanner.nextLine();

        System.out.print("Enter Phone Number:");
        String phoneNumber = scanner.nextLine();

        System.out.print("Enter Enrollment Year:");
        String enrollmentYear = scanner.nextLine();

        List<Student> students = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT * FROM students WHERE 1=1");

        // Add conditions dynamically based on non-null fields
        if (!firstName.equals("")) {
            query.append(" AND FIRST_NAME = ?");
        }

        if (!lastName.equals("")) {
            query.append(" AND LAST_NAME = ?");
        }

        if (!middleName.equals("")) {
            query.append(" AND MIDDLE_NAME = ?");
        }

        if (!dateOfBirth.equals("")) {
            query.append(" AND DATE_OF_BIRTH = ?");
        }

        if (!gender.equals("")) {
            query.append(" AND GENDER = ?");
        }

        if (!email.equals("")) {
            query.append(" AND EMAIL = ?");
        }

        if (!phoneNumber.equals("")) {
            query.append(" AND PHONE = ?");
        }

        if (!enrollmentYear.equals("")) {
            query.append(" AND ENROLLMENT_YEAR = ?");
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            int index = 1;

            // Set parameters based on input values
            if (!firstName.equals("")) {
                statement.setString(index++, firstName.toUpperCase());
            }
            if (!lastName.equals("")) {
                statement.setString(index++, lastName.toUpperCase());
            }
            if (!middleName.equals("")) {
                statement.setString(index++, middleName.toUpperCase());
            }
            if (!dateOfBirth.equals("")) {
                statement.setString(index++, dateOfBirth);
            }
            if (!gender.equals("")) {
                statement.setString(index++, gender);
            }
            if (!email.equals("")) {
                statement.setString(index++, email);
            }
            if (!phoneNumber.equals("")) {
                statement.setString(index++, phoneNumber);
            }
            if (!enrollmentYear.equals("")) {
                statement.setString(index++, enrollmentYear);
            }

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Student student = new Student();
                commonStudentsStatement(students, resultSet, student);
            }
        }

        return students;
    }

    public Student getStudentById(Scanner scanner) {
        Student student = new Student();

        System.out.print("Enter Student ID to get: ");
        String studentId = scanner.nextLine();
        String query = "SELECT * FROM students WHERE STATE = 'active' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, studentId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                commonStudentStatement(student, resultSet);
            } else {
                System.out.println("No student found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return student;
    }

    public boolean isStudentExists(int studentId) throws SQLException {
        String query = "SELECT COUNT(*) FROM students WHERE STATE != 'deleted' AND ID = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    private static String generateStudentId() throws SQLException {
        String query = "SELECT MAX(ID) FROM students";

        return getQueryString(query);
    }

    private void commonStudentStatement(Student student, ResultSet resultSet) throws SQLException {
        student.setId(resultSet.getInt("ID"));
        student.setStatus(resultSet.getString("STATUS"));
        student.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        student.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        student.setFirstName(resultSet.getString("FIRST_NAME"));
        student.setLastName(resultSet.getString("LAST_NAME"));
        student.setMiddleName(resultSet.getString("MIDDLE_NAME"));
        student.setDateOfBirth(resultSet.getDate("DATE_OF_BIRTH"));
        student.setGender(resultSet.getString("GENDER"));
        student.setEmail(resultSet.getString("EMAIL"));
        student.setPhoneNumber(resultSet.getString("PHONE"));
        student.setEnrollmentYear(resultSet.getInt("ENROLLMENT_YEAR"));
        student.setState(resultSet.getString("STATE"));
    }

    private void commonStudentsStatement(List<Student> students, ResultSet resultSet, Student student) throws SQLException {
        commonStudentStatement(student, resultSet);
        students.add(student);
    }
}
