package az.beu.cms.dao;

import az.beu.cms.entity.Department;
import az.beu.cms.entity.Professor;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface DepartmentDao {
    List<Department> getAllDepartments() throws SQLException;

    void insertDepartment(Scanner scanner) throws SQLException;

    void updateDepartment(Scanner scanner) throws SQLException;

    void deleteDepartment(Scanner scanner) throws SQLException;

    List<Department> searchDepartments(Scanner scanner) throws SQLException;

    Department getDepartmentById(Scanner scanner) throws SQLException;
}
