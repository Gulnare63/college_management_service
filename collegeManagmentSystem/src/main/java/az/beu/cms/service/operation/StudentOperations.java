package az.beu.cms.service.operation;

import az.beu.cms.dao.StudentDao;
import az.beu.cms.dao.impl.StudentDaoImpl;
import az.beu.cms.entity.Student;

import java.sql.SQLException;
import java.util.Scanner;

import java.util.List;

public class StudentOperations {
    private static final StudentDao studentDao = new StudentDaoImpl();

    public static void studentOperations(Scanner scanner) throws SQLException {
        int studentOperation;

        do {
            System.out.println("\n--- Student Operations ---");
            System.out.println("1. Add Student");
            System.out.println("2. Update Student");
            System.out.println("3. Delete Student");
            System.out.println("4. View All Students");
            System.out.println("5. Search students by parametrs");
            System.out.println("6. Get student by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            studentOperation = scanner.nextInt();
            scanner.nextLine();

            switch (studentOperation) {
                case 1 -> studentDao.insertStudent(scanner);
                case 2 -> studentDao.updateStudent(scanner);
                case 3 -> studentDao.deleteStudent(scanner);
                case 4 -> {
                    List<Student> students = studentDao.getAllStudents();
                    students.forEach(student -> System.out.println(student));
                }
                case 5 -> {
                    List<Student> students = studentDao.searchStudents(scanner);
                    students.forEach(student -> System.out.println(student));
                }
                case 6 -> {
                    Student student = studentDao.getStudentById(scanner);
                    System.out.println(student);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (studentOperation != 0);
    }
}
