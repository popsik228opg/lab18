package com.example.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserRepository {

    private Connection connection;

    public UserRepository(String dbPath) throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        createTable();
    }

    private void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    public List<User> getUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email FROM users ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("name"), rs.getString("email")));
            }
        }
        return users;
    }

    /**
     * Проверяет записи и сохраняет допустимые одной транзакцией.
     * Пустые и повторные (email после trim без учёта регистра) записи отклоняются.
     * id из внешних данных не используется: SQLite выдаёт свой первичный ключ.
     * Если запись в базу не удалась, вся группа вставок откатывается и выбрасывается SQLException.
     * Числа отчёта считаются по результатам подтверждённой транзакции.
     */
    public ImportReport addAll(List<User> candidates) throws SQLException {
        Set<String> knownEmails = new HashSet<>();
        for (User existing : getUsers()) {
            knownEmails.add(UserValidator.emailKey(existing.getEmail()));
        }

        List<String> rejectedReasons = new ArrayList<>();
        List<User> toInsert = new ArrayList<>();
        int position = 0;
        for (User candidate : candidates) {
            position++;
            String problem = UserValidator.validate(candidate);
            if (problem != null) {
                rejectedReasons.add("запись №" + position + ": " + problem);
                continue;
            }
            String key = UserValidator.emailKey(candidate.getEmail());
            if (!knownEmails.add(key)) {
                rejectedReasons.add("запись №" + position + ": повтор email " + candidate.getEmail().trim());
                continue;
            }
            toInsert.add(new User(0, candidate.getName().trim(), candidate.getEmail().trim()));
        }

        int inserted = 0;
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement pstmt = connection.prepareStatement(
                "INSERT INTO users (name, email) VALUES (?, ?)")) {
            for (User user : toInsert) {
                pstmt.setString(1, user.getName());
                pstmt.setString(2, user.getEmail());
                inserted += pstmt.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
        return new ImportReport(inserted, rejectedReasons);
    }

    public void close() throws SQLException {
        connection.close();
    }
}
