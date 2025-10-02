package az.beu.cms.dao;

import az.beu.cms.entity.Classes;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public interface ClassDao {
    List<Classes> getAllClasses() throws SQLException;

    void insertClass(Scanner scanner) throws SQLException;

    List<Classes> searchClasses(Scanner scanner) throws SQLException;

    void updateClass(Scanner scanner) throws SQLException;

    void deleteClass(Scanner scanner) throws SQLException;

    Classes getClassById(Scanner scanner);
}
