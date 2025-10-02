package az.beu.cms.service.operation;

import az.beu.cms.dao.ClassDao;
import az.beu.cms.dao.impl.ClassDaoImpl;
import az.beu.cms.entity.Classes;
import az.beu.cms.entity.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ClassOperations {

    private static final ClassDao classDao = new ClassDaoImpl();
    public static void classOperations(Scanner scanner) throws SQLException {
        int classOperation;

        do {
            System.out.println("\n--- Class Operations ---");
            System.out.println("1. Add Class");
            System.out.println("2. Update Class");
            System.out.println("3. Delete Class");
            System.out.println("4. View All Class");
            System.out.println("5. Search classes by parametrs");
            System.out.println("6. Get course by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            classOperation = scanner.nextInt();
            scanner.nextLine();

            switch (classOperation) {
                case 1 -> classDao.insertClass(scanner);
                case 2 -> classDao.updateClass(scanner);
                case 3 -> classDao.deleteClass(scanner);
                case 4 -> {
                    List<Classes> classes = classDao.getAllClasses();
                    classes.forEach(classes1 -> System.out.println(classes1));
                }
                case 5 -> {
                    List<Classes> classes = classDao.searchClasses(scanner);
                    classes.forEach(classes1 -> System.out.println(classes1));
                }
                case 6 -> {
                    Classes classes = classDao.getClassById(scanner);
                    System.out.println(classes);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (classOperation != 0);
    }
}
