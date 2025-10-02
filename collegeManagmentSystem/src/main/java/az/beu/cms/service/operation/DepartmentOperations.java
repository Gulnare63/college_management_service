package az.beu.cms.service.operation;

import az.beu.cms.dao.DepartmentDao;
import az.beu.cms.dao.impl.DepartmentDaoImpl;
import az.beu.cms.entity.Department;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class DepartmentOperations {
    private static final DepartmentDao departmentDao = new DepartmentDaoImpl();

    public static void departmentOperations(Scanner scanner) throws SQLException {
        int departmentOperation;

        do {
            System.out.println("\n--- Department Operations ---");
            System.out.println("1. Add Department");
            System.out.println("2. Update Department");
            System.out.println("3. Delete Department");
            System.out.println("4. View All Departments");
            System.out.println("5. Search departments by parametrs");
            System.out.println("6. Get department by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            departmentOperation = scanner.nextInt();
            scanner.nextLine();

            switch (departmentOperation) {
                case 1 -> departmentDao.insertDepartment(scanner);
                case 2 -> departmentDao.updateDepartment(scanner);
                case 3 -> departmentDao.deleteDepartment(scanner);
                case 4 -> {
                    List<Department> departments = departmentDao.getAllDepartments();
                    departments.forEach(department -> System.out.println(department));
                }
                case 5 -> {
                    List<Department> departments = departmentDao.searchDepartments(scanner);
                    departments.forEach(department -> System.out.println(department));
                }
                case 6 -> {
                    Department department = departmentDao.getDepartmentById(scanner);
                    System.out.println(department);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (departmentOperation != 0);
    }
}
