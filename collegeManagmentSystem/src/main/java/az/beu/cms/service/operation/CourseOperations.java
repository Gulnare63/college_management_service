package az.beu.cms.service.operation;

import az.beu.cms.dao.CourseDao;
import az.beu.cms.dao.impl.CourseDaoImpl;
import az.beu.cms.entity.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class CourseOperations {
    private static final CourseDao courseDao = new CourseDaoImpl();

    public static void courseOperations(Scanner scanner) throws SQLException {
        int courseOperation;

        do {
            System.out.println("\n--- Course Operations ---");
            System.out.println("1. Add Course");
            System.out.println("2. Update Course");
            System.out.println("3. Delete Course");
            System.out.println("4. View All Courses");
            System.out.println("5. Search courses by parametrs");
            System.out.println("6. Get course by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            courseOperation = scanner.nextInt();
            scanner.nextLine();

            switch (courseOperation) {
                case 1 -> courseDao.insertCourse(scanner);
                case 2 -> courseDao.updateCourse(scanner);
                case 3 -> courseDao.deleteCourse(scanner);
                case 4 -> {
                    List<Course> courses = courseDao.getAllCourses();
                    courses.forEach(course -> System.out.println(course));
                }
                case 5 -> {
                    List<Course> courses = courseDao.searchCourses(scanner);
                    courses.forEach(course -> System.out.println(course));
                }
                case 6 -> {
                    Course course = courseDao.getCourseById(scanner);
                    System.out.println(course);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (courseOperation != 0);
    }
}
