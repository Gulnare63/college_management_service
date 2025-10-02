package az.beu.cms.service;

import az.beu.cms.service.operation.*;

import java.sql.SQLException;
import java.util.Scanner;

public class Crud {
    public static void crudOperation() throws SQLException {
        Scanner scanner = new Scanner(System.in);
        int mainOperation;

        do {
            System.out.println("===== College Management System =====");
            System.out.println("1. Student Operations");
            System.out.println("2. Professor Operations");
            System.out.println("3. Department Operations");
            System.out.println("4. Course Operations");
            System.out.println("5. Enrollment Operations");
            System.out.println("6. Class Operations");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            mainOperation = scanner.nextInt();
            scanner.nextLine();

            switch (mainOperation) {
                case 1 -> StudentOperations.studentOperations(scanner);
                case 2 -> ProfessorOperations.professorOperations(scanner);
                case 3 -> DepartmentOperations.departmentOperations(scanner);
                case 4 -> CourseOperations.courseOperations(scanner);
                case 5 -> EnrollmentOperations.enrollmentOperations(scanner);
                case 6 -> ClassOperations.classOperations(scanner);
                case 0 -> System.out.println("Exiting the system. Goodbye!");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (mainOperation != 0);

        scanner.close();
    }
}
