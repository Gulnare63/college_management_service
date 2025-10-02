package az.beu.cms.dao.impl;

import az.beu.cms.dao.ClassDao;
import az.beu.cms.databaseConnection.DbConnection;
import az.beu.cms.entity.Classes;
import az.beu.cms.entity.Course;
import az.beu.cms.entity.Enrollment;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static az.beu.cms.common.CommonUtils.getQueryString;

public class ClassDaoImpl implements ClassDao {
    @Override
    public List<Classes> getAllClasses() throws SQLException {
        List<Classes> classes = new ArrayList<>();
        try (Connection connection = DbConnection.getConnection()) {
            String query = "SELECT * FROM classes WHERE STATE = 'active'";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Classes classes1 = new Classes();
                commonClassesStatement(classes1, classes, resultSet);
            }
        }

        return classes;
    }

    @Override
    public void insertClass(Scanner scanner) throws SQLException {
        System.out.print("Enter course ID: ");
        String courseId = scanner.nextLine();

        System.out.print("Enter professor ID: ");
        String professorId = scanner.nextLine();

        System.out.print("Schedule time (yyyyMMdd): ");
        String scheduleTime = scanner.nextLine();

        System.out.print("Enter room name: ");
        String roomName = scanner.nextLine();

        String checkQuery = "SELECT COUNT(*) FROM classes WHERE COURSE_ID = ? AND PROFESSOR_ID = ? AND SCHEDULE_TIME = ? AND ROOM_ID = ?";
        String insertQuery = "INSERT INTO classes (ID, STATUS, MODIFICATION_DATE, UPDATE_DATE, COURSE_ID, PROFESSOR_ID, SCHEDULE_TIME, STATE, ROOM_ID) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        if (!isCourseActive(courseId)) {
            throw new SQLException("Course with ID " + courseId + " is not active");
        }

        if (!isProfessorActive(professorId)) {
            throw new SQLException("Professor with ID " + professorId + " is not active");
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {

            checkStatement.setString(1, courseId);
            checkStatement.setString(2, professorId);
            checkStatement.setString(3, scheduleTime);
            checkStatement.setString(4, roomName);

            ResultSet resultSet = checkStatement.executeQuery();
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                throw new SQLException("Class with the same Course ID, Professor ID and Schedule Time already exists");
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertQuery)) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                String currentDate = sdf.format(new Date());

                insertStatement.setString(1, generateClassId());
                insertStatement.setString(2, "I");
                insertStatement.setString(3, currentDate);
                insertStatement.setNull(4, Types.NULL);
                insertStatement.setString(5, courseId);
                insertStatement.setString(6, professorId);
                insertStatement.setString(7, scheduleTime);
                insertStatement.setString(8, "active");
                insertStatement.setString(9, roomName);

                insertStatement.executeUpdate();
                System.out.println("Class inserted successfully.");
            }
        }
    }

    @Override
    public List<Classes> searchClasses(Scanner scanner) throws SQLException {
        System.out.print("Enter course ID: ");
        String courseId = scanner.nextLine();

        System.out.print("Enter professor ID: ");
        String professorId = scanner.nextLine();

        System.out.print("Schedule time (yyyyMMdd): ");
        String scheduleTime = scanner.nextLine();

        List<Classes> classesList = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM classes WHERE STATE = 'active'");
        List<Object> parameters = new ArrayList<>();

        if (!courseId.equals("")) {
            query.append(" AND COURSE_ID = ?");
            parameters.add(courseId);
        }
        if (!professorId.equals("")) {
            query.append(" AND PROFESSOR_ID = ?");
            parameters.add(professorId);
        }
        if (!scheduleTime.equals("")) {
            query.append(" AND SCHEDULE_TIME = ?");
            parameters.add(scheduleTime);
        }

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Classes classes = new Classes();
                    commonClassesStatement(classes, classesList, resultSet);
                }
            }
        }
        return classesList;
    }

    @Override
    public void updateClass(Scanner scanner) throws SQLException {
        System.out.print("Enter course ID: ");
        String courseId = scanner.nextLine();

        System.out.print("Enter professor ID: ");
        String professorId = scanner.nextLine();

        System.out.print("Schedule time (yyyyMMdd): ");
        String scheduleTime = scanner.nextLine();

        System.out.print("Enter Class ID: ");
        String classId = scanner.nextLine();

        System.out.print("Enter room name: ");
        String roomName = scanner.nextLine();

        StringBuilder query = new StringBuilder("UPDATE classes SET STATUS = ?, UPDATE_DATE = ?");
        List<Object> parameters = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String currentDate = sdf.format(new Date());

        parameters.add("U");
        parameters.add(currentDate);

        if (!courseId.equals("")) {
            query.append(", COURSE_ID = ?");
            parameters.add(courseId);
        }
        if (!professorId.equals("")) {
            query.append(", PROFESSOR_ID = ?");
            parameters.add(professorId);
        }
        if (!scheduleTime.equals("")) {
            query.append(", SCHEDULE_TIME = ?");
            parameters.add(scheduleTime);
        }
        if (!roomName.equals("")) {
            query.append(", ROOM_ID = ?");
            parameters.add(roomName);
        }
        query.append(" WHERE ID = ? AND STATE = 'active'");
        parameters.add(classId);

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated == 0) {
                System.out.println("No class found with ID: " + classId);
            } else {
                System.out.println("Class updated successfully.");
            }
        }
    }

    @Override
    public void deleteClass(Scanner scanner) throws SQLException {
        System.out.print("Enter Class ID: ");
        String classId = scanner.nextLine();

        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String query = "UPDATE classes SET STATE = 'deleted', STATUS = 'U', UPDATE_DATE = ? WHERE ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (isClassExists(classId)) {
                statement.setString(1, currentDate);
                statement.setString(2, classId);
                statement.executeUpdate();

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated == 0) {
                    System.out.println("No enrollment found with ID: " + classId);
                } else {
                    System.out.println("Enrollment deleted successfully.");
                }
            }

        }
    }

    @Override
    public Classes getClassById(Scanner scanner) {
        System.out.print("Enter Class ID: ");
        String classId = scanner.nextLine();

        String query = "SELECT * FROM classes WHERE STATE != 'deleted' AND ID = ?";

        try (Connection connection = DbConnection.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(query)) {

            checkStatement.setString(1, classId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                Classes classes = new Classes();
                commonClassStatement(classes, resultSet);
                return classes;
            } else {
                System.out.println("No Class found with the provided ID");
            }
        } catch (SQLException e) {
            System.out.println("Error occurred: " + e.getMessage());
        }
        return null;
    }

    public boolean isClassExists(String classId) throws SQLException {
        String query = "SELECT COUNT(*) FROM classes WHERE STATE != 'deleted' AND ID = ?";
        try (Connection connection = DbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, classId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private void commonClassesStatement(Classes classes, List<Classes> classesList, ResultSet resultSet) throws SQLException {
        commonClassStatement(classes, resultSet);
        classesList.add(classes);
    }

    private void commonClassStatement(Classes classes, ResultSet resultSet) throws SQLException {
        classes.setId(resultSet.getInt("ID"));
        classes.setStatus(resultSet.getString("STATUS"));
        classes.setModificationDate(resultSet.getString("MODIFICATION_DATE"));
        classes.setUpdateDate(resultSet.getString("UPDATE_DATE"));
        classes.setCourseId(resultSet.getInt("COURSE_ID"));
        classes.setProfessorId(resultSet.getInt("PROFESSOR_ID"));
        classes.setScheduleTime(resultSet.getString("SCHEDULE_TIME"));
        classes.setState(resultSet.getString("STATE"));
        classes.setRoomId(resultSet.getString("ROOM_ID"));
    }

    private String generateClassId() throws SQLException {
        String query = "SELECT MAX(ID) FROM classes";
        return getQueryString(query);
    }

    private boolean isCourseActive(String courseId) throws SQLException {
        Connection connection = DbConnection.getConnection();

        String sql = "SELECT COUNT(*) FROM courses WHERE ID = ? AND STATE = 'active'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, courseId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        }
        return false;
    }

    private boolean isProfessorActive(String professorId) throws SQLException {
        Connection connection = DbConnection.getConnection();

        String sql = "SELECT COUNT(*) FROM professors WHERE ID = ? AND STATE = 'active'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, professorId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        }
        return false;
    }
}
