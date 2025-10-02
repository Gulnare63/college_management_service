package az.beu.cms.dao;

import az.beu.cms.entity.Enrollment;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface EnrollmentDao {
    List<Enrollment> getAllEnrollments() throws SQLException;
    void insertEnrollment(Scanner scanner) throws SQLException;
    void updateEnrollment(Scanner scanner) throws SQLException;
    void deleteEnrollment(Scanner scanner) throws SQLException;
    List<Enrollment> searchEnrollments(Scanner scanner) throws SQLException;
    Enrollment getCourseById(Scanner scanner) throws SQLException;
}
