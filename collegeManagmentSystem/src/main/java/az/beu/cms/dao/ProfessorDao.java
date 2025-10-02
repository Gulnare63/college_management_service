package az.beu.cms.dao;

import az.beu.cms.entity.Professor;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface ProfessorDao {
    List<Professor> getAllProfessors() throws SQLException;
    void insertProfessor(Scanner scanner) throws SQLException;
    void updateProfessor(Scanner scanner) throws SQLException;
    void deleteProfessor(Scanner scanner) throws SQLException;
    List<Professor> searchProfessors(Scanner scanner) throws SQLException;
    Professor getProfessorById(Scanner scanner) throws SQLException;
}
