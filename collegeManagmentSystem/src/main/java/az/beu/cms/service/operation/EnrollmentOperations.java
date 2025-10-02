package az.beu.cms.service.operation;

import az.beu.cms.dao.CourseDao;
import az.beu.cms.dao.EnrollmentDao;
import az.beu.cms.dao.impl.CourseDaoImpl;
import az.beu.cms.dao.impl.EnrollmentDaoImpl;
import az.beu.cms.entity.Course;
import az.beu.cms.entity.Enrollment;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class EnrollmentOperations {
    private static final EnrollmentDao enrollmentDao = new EnrollmentDaoImpl();

    public static void enrollmentOperations(Scanner scanner) throws SQLException {
        int courseOperation;

        do {
            System.out.println("\n--- Enrollment Operations ---");
            System.out.println("1. Add Enrollment");
            System.out.println("2. Update Enrollment");
            System.out.println("3. Delete Enrollment");
            System.out.println("4. View All Enrollments");
            System.out.println("5. Search enrollments by parametrs");
            System.out.println("6. Get enrollment by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            courseOperation = scanner.nextInt();
            scanner.nextLine();

            switch (courseOperation) {
                case 1 -> enrollmentDao.insertEnrollment(scanner);
                case 2 -> enrollmentDao.updateEnrollment(scanner);
                case 3 -> enrollmentDao.deleteEnrollment(scanner);
                case 4 -> {
                    List<Enrollment> enrollments = enrollmentDao.getAllEnrollments();
                    enrollments.forEach(enrollment -> System.out.println(enrollment));
                }
                case 5 -> {
                    List<Enrollment> enrollments = enrollmentDao.searchEnrollments(scanner);
                    enrollments.forEach(enrollment -> System.out.println(enrollment));
                }
                case 6 -> {
                    Enrollment enrollment = enrollmentDao.getCourseById(scanner);
                    if (enrollment == null) break;
                    System.out.println(enrollment);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (courseOperation != 0);
    }
}
