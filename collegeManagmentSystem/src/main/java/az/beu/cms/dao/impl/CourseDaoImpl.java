package az.beu.cms.dao.impl;

import az.beu.cms.dao.CourseDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Course;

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

public class CourseDaoImpl implements CourseDao {

    @Override
    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DbConnection.getConnection()) {
            String query = "SELECT * FROM courses WHERE STATE = 'active'";

            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Course course = new Course();

                commonCoursesStatement(course, courses, resultSet);
            }
        }

        return courses;
    }

    @Override
    public void insertCourse(Scanner scanner) throws SQLException {
        System.out.print("Enter course name: ");
        String courseName = scanner.nextLine();

        System.out.print("Enter course credits: ");
        int credits = scanner.nextInt();

        System.out.print("Enter department ID: ");
        int departmentId = scanner.nextInt();

        String query = "INSERT INTO courses (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, COURSE_NAME, CREDITS, DEPARTMENT_ID, STATE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // Gets the current date in 'yyyyMMdd' format using SimpleDateFormat
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String currentDate = sdf.format(new Date());

        // Prepares the validation query (check if a course with the same name exists in the same department)
        String checkQuery = "SELECT COUNT(*) FROM courses WHERE state = 'active' AND COURSE_NAME = ? AND DEPARTMENT_ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {

            DepartmentDaoImpl dao = new DepartmentDaoImpl();
            if (dao.isDepartmentExists(departmentId, "put")) {

                // Sets the parameters for the validation query
                checkStatement.setString(1, courseName);
                checkStatement.setInt(2, departmentId);

                ResultSet resultSet = checkStatement.executeQuery();
                resultSet.next();

                // If the result is greater than 0, the course exists, do not perform insert
                if (resultSet.getInt(1) > 0) {
                    System.out.println("Course with the same name already exists in the department");
                    return;
                }

                // If course doesn't exist, execute insert query
                try (PreparedStatement statement = connection.prepareStatement(query)) {

                    // Sets parameters for the prepared statement
                    statement.setString(1, generateCourseId());
                    statement.setString(2, "I");
                    statement.setString(3, currentDate);
                    statement.setNull(4, java.sql.Types.NULL);
                    statement.setString(5, courseName);
                    statement.setInt(6, credits);
                    statement.setInt(7, departmentId);
                    statement.setString(8, "active");

                    statement.executeUpdate();
                    System.out.println("Course inserted successfully.");
                }
            } else {
                throw new SQLException("No department found with ID: " + departmentId);
            }
        } catch (SQLException e) {
            System.out.println("Error inserting course: " + e.getMessage());
        }
    }

    @Override
    public void updateCourse(Scanner scanner) throws SQLException {
        System.out.print("Enter course name: ");
        String courseName = scanner.nextLine();

        System.out.print("Enter course credits: ");
        String credits = scanner.nextLine();

        System.out.print("Enter department ID: ");
        String departmentId = scanner.nextLine();

        System.out.print("Enter course state: ");
        String state = scanner.nextLine();

        System.out.print("Enter Course ID: ");
        int courseId = scanner.nextInt();

        StringBuilder query = new StringBuilder("UPDATE courses SET ");
        List<Object> parameters = new ArrayList<>();
        boolean first = true;

        query.append("STATUS = ?");
        parameters.add("U");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = sdf.format(new Date());

        query.append(", UPDATE_DATE = ?");
        parameters.add(formattedDate);

        if (!courseName.equals("")) {
            query.append(", COURSE_NAME = ?");
            parameters.add(courseName);
        }

        if (!credits.equals("")) {
            query.append(", CREDITS = ?");
            parameters.add(credits);
        }

        if (!departmentId.equals("")) {
            query.append(", DEPARTMENT_ID = ?");
            parameters.add(departmentId);
        }

        if (!state.equals("")) {
            query.append(", STATE = ?");
            parameters.add(state);
        }

        query.append(" WHERE STATE != 'deleted' AND ID = ?");
        parameters.add(courseId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                System.out.println("No course found with ID: " + courseId);
            } else {
                System.out.println("Course updated successfully.");
            }
        }
    }

    @Override
    public void deleteCourse(Scanner scanner) throws SQLException {
        System.out.print("Enter Course ID: ");
        int courseId = scanner.nextInt();

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new Date());

        String query = "UPDATE courses SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (isCourseExists(courseId)) {
                statement.setString(1, currentDate);
                statement.setInt(2, courseId);

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated == 0) {
                    System.out.println("No course found with ID: " + courseId);
                } else {
                    System.out.println("Course deleted successfully.");
                }
            }
        }
    }

    @Override
    public List<Course> searchCourses(Scanner scanner) throws SQLException {
        System.out.print("Enter course name: ");
        String courseName = scanner.nextLine();

        System.out.print("Enter course credits: ");
        String credits = scanner.nextLine();

        System.out.print("Enter department ID: ");
        String departmentId = scanner.nextLine();

        List<Course> courses = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT * FROM courses");

        if (!credits.equals("")) {
            query.append(" WHERE CREDITS LIKE ?");
        } else {
            query.append(" WHERE 1=1");
        }

        if (!courseName.equals("")) {
            query.append(" AND COURSE_NAME = ?");
        }

        if (!departmentId.equals("")) {
            query.append(" AND DEPARTMENT_ID = ?");
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            int index = 1;

            // Adds parameters
            if (!credits.equals("")) {
                statement.setString(index++, credits.toUpperCase());
            }
            if (!courseName.equals("")) {
                statement.setString(index++, courseName.toUpperCase());
            }
            if (!departmentId.equals("")) {
                statement.setString(index++, departmentId.toUpperCase());
            }

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Course course = new Course();
                commonCoursesStatement(course, courses, resultSet);
            }
        }
        return courses;
    }

    @Override
    public Course getCourseById(Scanner scanner) {
        Course course = new Course();

        System.out.print("Enter Course ID: ");
        String courseId = scanner.nextLine();

        String query = "SELECT * FROM courses WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, courseId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                commonCourseStatement(course, resultSet);
            } else {
                System.out.println("No Course found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return course;
    }

    public boolean isCourseExists(int courseId) throws SQLException {
        String query = "SELECT COUNT(*)\n" +
                "FROM courses\n" +
                "WHERE STATE != 'deleted'\n" +
                "  AND ID NOT IN (SELECT e.COURSE_ID FROM enrollments e WHERE e.STATE != 'deleted') AND ID = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
                return false;
            }
        }
    }

    private void commonCoursesStatement(Course course, List<Course> courses, ResultSet resultSet) throws SQLException {
        commonCourseStatement(course, resultSet);
        courses.add(course);
    }

    private void commonCourseStatement(Course course, ResultSet resultSet) throws SQLException {
        course.setId(resultSet.getInt("ID"));
        course.setStatus(resultSet.getString("STATUS"));
        course.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        course.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        course.setCourseName(resultSet.getString("COURSE_NAME"));
        course.setCredits(resultSet.getInt("CREDITS"));
        course.setDepartmentId(resultSet.getInt("DEPARTMENT_ID"));
        course.setState(resultSet.getString("STATE"));
    }

    private String generateCourseId() throws SQLException {
        // Query to retrieve the last inserted ID
        String query = "SELECT MAX(ID) FROM courses";

        return getQueryString(query);
    }
}
