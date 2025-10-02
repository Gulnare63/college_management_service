package az.beu.cms.dao;

import az.beu.cms.entity.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface CourseDao {
    List<Course> getAllCourses() throws SQLException;

    void insertCourse(Scanner scanner) throws SQLException;

    void updateCourse(Scanner scanner) throws SQLException;

    void deleteCourse(Scanner scanner) throws SQLException;

    List<Course> searchCourses(Scanner scanner) throws SQLException;

    Course getCourseById(Scanner scanner) throws SQLException;
}
