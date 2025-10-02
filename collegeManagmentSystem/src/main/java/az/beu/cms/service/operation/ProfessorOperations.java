package az.beu.cms.service.operation;

import az.beu.cms.dao.ProfessorDao;
import az.beu.cms.dao.impl.ProfessorDaoImpl;
import az.beu.cms.entity.Professor;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ProfessorOperations {
    private static final ProfessorDao professorDao = new ProfessorDaoImpl();

    public static void professorOperations(Scanner scanner) throws SQLException {
        int professorOperation;

        do {
            System.out.println("\n--- Professor Operations ---");
            System.out.println("1. Add Professor");
            System.out.println("2. Update Professor");
            System.out.println("3. Delete Professor");
            System.out.println("4. View All Professors");
            System.out.println("5. Search professors by parametrs");
            System.out.println("6. Get professor by ID");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            professorOperation = scanner.nextInt();
            scanner.nextLine();

            switch (professorOperation) {
                case 1 -> professorDao.insertProfessor(scanner);
                case 2 -> professorDao.updateProfessor(scanner);
                case 3 -> professorDao.deleteProfessor(scanner);
                case 4 -> {
                    List<Professor> professors = professorDao.getAllProfessors();
                    professors.forEach(student -> System.out.println(student));
                }
                case 5 -> {
                    List<Professor> professors = professorDao.searchProfessors(scanner);
                    professors.forEach(student -> System.out.println(student));
                }
                case 6 -> {
                    Professor professor = professorDao.getProfessorById(scanner);
                    if (professor == null) break;
                    System.out.println(professor);
                }
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid option. Please try again.");
            }
        } while (professorOperation != 0);
    }
}
