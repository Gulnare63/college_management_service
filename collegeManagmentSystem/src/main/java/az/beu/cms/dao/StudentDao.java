package az.beu.cms.dao;

import az.beu.cms.entity.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface StudentDao {
    List<Student> getAllStudents() throws SQLException;
    void insertStudent(Scanner scanner) throws SQLException;
    void updateStudent(Scanner scanner) throws SQLException;
    void deleteStudent(Scanner scanner) throws SQLException;
    List<Student> searchStudents(Scanner scanner) throws SQLException;
    Student getStudentById(Scanner scanner) throws SQLException;
}
