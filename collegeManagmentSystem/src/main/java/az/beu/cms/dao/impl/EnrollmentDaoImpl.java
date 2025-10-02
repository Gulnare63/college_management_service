package az.beu.cms.dao.impl;

import az.beu.cms.dao.EnrollmentDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Course;
import az.beu.cms.entity.Enrollment;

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

public class EnrollmentDaoImpl implements EnrollmentDao {

    public List<Enrollment> getAllEnrollments() throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments WHERE STATE = 'active'";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Enrollment enrollment = new Enrollment();
                commonEnrollmentsStatement(enrollment, enrollments, resultSet);
            }
        }

        return enrollments;
    }

    public void insertEnrollment(Scanner scanner) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String currentDate = sdf.format(new Date());

        System.out.println("Enter Enrollment Details:");
        System.out.print("Student ID: ");
        int studentId = Integer.parseInt(scanner.nextLine());

        System.out.print("Course ID: ");
        int courseId = Integer.parseInt(scanner.nextLine());

        System.out.print("Enrollment Date (yyyyMMdd): ");
        String enrollmentDate = scanner.nextLine();

        System.out.print("Education Type (free/paid): ");
        String educationType = scanner.nextLine();

        String queryEnrollment = "INSERT INTO enrollments (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, STUDENT_ID, COURSE_ID, ENROLLMENT_DATE, STATE, EDUCATION_TYPE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DbConnection.getConnection()) {
            // İlk olaraq, enrollment-in mövcud olub-olmadığını yoxla
            String checkQuery = "SELECT COUNT(*) FROM enrollments WHERE STATE = 'active' AND STUDENT_ID = ? AND COURSE_ID = ?";
            try (PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {
                checkStatement.setInt(1, studentId);
                checkStatement.setInt(2, courseId);

                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    resultSet.next();
                    if (resultSet.getInt(1) > 0) {
                        System.out.println("This student is already enrolled in the course.");
                    }
                }
            }

            String generatedEnrollmentId = generateEnrollmentId();

            // Əgər enrollment mövcud deyilsə, yeni məlumatı əlavə et
            try (PreparedStatement statement = connection.prepareStatement(queryEnrollment)) {
                statement.setString(1, generatedEnrollmentId);
                statement.setString(2, "I");
                statement.setString(3, currentDate);
                statement.setNull(4, java.sql.Types.NULL);
                statement.setInt(5, studentId);
                statement.setInt(6, courseId);
                statement.setString(7, enrollmentDate);
                statement.setString(8, "active");
                statement.setString(9, educationType);

                statement.executeUpdate();
                System.out.println("Enrollment inserted successfully.");
            }

            if (educationType.equals("paid")) {
                System.out.println("Enter Payment Details:");
                System.out.print("Payment Amount: ");
                double amount = Double.parseDouble(scanner.nextLine());

                System.out.print("Payment Method (e.g., cash, card, bank transfer): ");
                String paymentMethod = scanner.nextLine();

                System.out.print("Payment Status (e.g., completed, pending, failed): ");
                String paymentStatus = scanner.nextLine();

                String queryPayment = "INSERT INTO payments (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, STUDENT_ID, PAYMENT_DATE, AMOUNT, " +
                        "PAYMENT_METHOD, PAYMENT_STATUS, ENROLLMENT_ID) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement statement = connection.prepareStatement(queryPayment)) {
                    statement.setString(1, generatePaymentId());
                    statement.setString(2, "I");
                    statement.setString(3, currentDate);
                    statement.setNull(4, java.sql.Types.NULL);
                    statement.setInt(5, studentId);
                    statement.setString(6, currentDate);
                    statement.setDouble(7, amount);
                    statement.setString(8, paymentMethod);
                    statement.setString(9, paymentStatus);
                    statement.setString(10, generatedEnrollmentId);

                    statement.executeUpdate();
                    System.out.println("Payment inserted successfully.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting enrollment: " + e.getMessage(), e);
        }
    }


    public void updateEnrollment(Scanner scanner) throws SQLException {
        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();

        System.out.print("Education Type (free/paid): ");
        String educationType = scanner.nextLine();

        System.out.print("Enter Enrollment ID: ");
        String enrollmentId = scanner.nextLine();

        StringBuilder query = new StringBuilder("UPDATE enrollments SET ");
        List<Object> parameters = new ArrayList<>();

        query.append("STATUS = ?");
        parameters.add("U");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = sdf.format(new Date());
        query.append(", UPDATE_DATE = ?");
        parameters.add(formattedDate);

        if (!courseId.equals("")) {
            query.append(", COURSE_ID = ?");
            parameters.add(courseId);
        }
        if (educationType.equals("")) {
            query.append(", EDUCATION_TYPE = ?");
            parameters.add(educationType);
        }

        query.append(" WHERE ID = ?");
        parameters.add(enrollmentId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated == 0) {
                System.out.println("No enrollment found with ID: " + enrollmentId);
            } else {
                System.out.println("Enrollment updated successfully.");
            }

            if (educationType.equals("paid")) {
                String studentId = null;
                System.out.println("Enter Payment Details:");
                System.out.print("Payment Amount: ");
                double amount = Double.parseDouble(scanner.nextLine());

                System.out.print("Payment Method (e.g., cash, card, bank transfer): ");
                String paymentMethod = scanner.nextLine();

                System.out.print("Payment Status (e.g., completed, pending, failed): ");
                String paymentStatus = scanner.nextLine();

                String queryPayment = "INSERT INTO payments (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, STUDENT_ID, PAYMENT_DATE, AMOUNT, " +
                        "PAYMENT_METHOD, PAYMENT_STATUS, ENROLLMENT_ID) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                String queryStudentId = "select STUDENT_ID\n" +
                        "from enrollments where ID = ?";

                try (PreparedStatement statement1 = connection.prepareStatement(queryStudentId)) {
                    statement1.setString(1, enrollmentId);
                    ResultSet resultSet = statement1.executeQuery();
                    if (resultSet.next()) {
                        studentId = resultSet.getString("STUDENT_ID");
                    }
                }

                try (PreparedStatement statementPaymnet = connection.prepareStatement(queryPayment)) {
                    statementPaymnet.setString(1, generatePaymentId());
                    statementPaymnet.setString(2, "I");
                    statementPaymnet.setString(3, formattedDate);
                    statementPaymnet.setNull(4, java.sql.Types.NULL);
                    statementPaymnet.setString(5, studentId);
                    statementPaymnet.setString(6, formattedDate);
                    statementPaymnet.setDouble(7, amount);
                    statementPaymnet.setString(8, paymentMethod);
                    statementPaymnet.setString(9, paymentStatus);
                    statementPaymnet.setString(10, enrollmentId);

                    statementPaymnet.executeUpdate();
                    System.out.println("Payment inserted successfully.");
                }
            }
        }
    }

    public void deleteEnrollment(Scanner scanner) throws SQLException {
        System.out.print("Enter Enrollment ID: ");
        int enrollmentId = scanner.nextInt();

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String query = "UPDATE enrollments SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (isEnrollmentExists(enrollmentId)) {
                statement.setString(1, currentDate);
                statement.setInt(2, enrollmentId);

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated == 0) {
                    System.out.println("No enrollment found with ID: " + enrollmentId);
                } else {
                    System.out.println("Enrollment deleted successfully.");
                }
            }
        }
    }

    public List<Enrollment> searchEnrollments(Scanner scanner) throws SQLException {
        System.out.println("Enter Enrollment Details:");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine();

        System.out.print("Course ID: ");
        String courseId = scanner.nextLine();

        List<Enrollment> enrollments = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM enrollments");

        boolean firstCondition = true;
        if (!studentId.equals("")) {
            query.append(" WHERE STUDENT_ID = ?");
            firstCondition = false;
        }

        if (!courseId.equals("")) {
            if (!firstCondition) query.append(" AND");
            query.append(" COURSE_ID = ?");
            firstCondition = false;
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            int index = 1;
            if (!studentId.isEmpty()) {
                statement.setInt(index++, Integer.parseInt(studentId));
            }
            if (!courseId.isEmpty()) {
                statement.setInt(index++, Integer.parseInt(courseId));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Enrollment enrollment = new Enrollment();
                    commonEnrollmentsStatement(enrollment, enrollments, resultSet);
                }
            }
        }

        return enrollments;
    }

    public Enrollment getCourseById(Scanner scanner) {
        System.out.print("Enter Enrollment ID: ");
        String enrollmentId = scanner.nextLine();

        String query = "SELECT * FROM enrollments WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, enrollmentId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                Enrollment enrollment = new Enrollment();
                commonEnrollmentStatement(enrollment, resultSet);
                return enrollment;
            } else {
                System.out.println("No Enrollment found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return null;
    }

    public boolean isEnrollmentExists(int enrollmentId) throws SQLException {
        String query = "SELECT COUNT(*) FROM enrollments WHERE STATE != 'deleted' AND ID = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, enrollmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    private String generateEnrollmentId() throws SQLException {
        // Query to retrieve the last inserted ID or generate new one
        String query = "SELECT MAX(ID) FROM enrollments";
        return getQueryString(query);
    }

    private String generatePaymentId() throws SQLException {
        // Query to retrieve the last inserted ID or generate new one
        String query = "SELECT MAX(ID) FROM payments";
        return getQueryString(query);
    }

    private void commonEnrollmentsStatement(Enrollment enrollment, List<Enrollment> enrollments, ResultSet resultSet) throws SQLException {
        commonEnrollmentStatement(enrollment, resultSet);
        enrollments.add(enrollment);
    }

    private void commonEnrollmentStatement(Enrollment resultEnrollment, ResultSet resultSet) throws SQLException {
        resultEnrollment.setId(resultSet.getInt("ID"));
        resultEnrollment.setStatus(resultSet.getString("STATUS"));
        resultEnrollment.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        resultEnrollment.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        resultEnrollment.setStudentId(resultSet.getInt("STUDENT_ID"));
        resultEnrollment.setCourseId(resultSet.getInt("COURSE_ID"));
        resultEnrollment.setEnrollmentDate(resultSet.getDate("ENROLLMENT_DATE"));
        resultEnrollment.setState(resultSet.getString("STATE"));
        resultEnrollment.setEducationType(resultSet.getString("EDUCATION_TYPE"));
    }
}
