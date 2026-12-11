package com.skillpilot.migration;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Expected source columns: id, title, author, published_year, isbn.
 * Expected target columns: id, title, author_first_name, author_last_name,
 *                          published_year, isbn.
 */
public class BookMigrationService {
    private static final int BATCH_SIZE = 500;

    public int migrate(Connection source, Connection target) throws SQLException {
        String selectSql = "SELECT id, title, author, published_year, isbn " +
                           "FROM old_books ORDER BY id";
        String insertSql = "INSERT INTO books " +
                "(id, title, author_first_name, author_last_name, published_year, isbn) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        boolean originalAutoCommit = target.getAutoCommit();
        target.setAutoCommit(false);
        int migrated = 0;

        try (Statement select = source.createStatement();
             ResultSet rows = select.executeQuery(selectSql);
             PreparedStatement insert = target.prepareStatement(insertSql)) {

            List<Book> batch = new ArrayList<>(BATCH_SIZE);
            while (rows.next()) {
                AuthorName author = AuthorName.from(rows.getString("author"));
                int yearValue = rows.getInt("published_year");
                Integer year = rows.wasNull() ? null : yearValue;

                batch.add(new Book(rows.getLong("id"), rows.getString("title"),
                        author.firstName(), author.lastName(), year, rows.getString("isbn")));

                if (batch.size() == BATCH_SIZE) {
                    migrated += writeBatch(insert, batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) migrated += writeBatch(insert, batch);

            target.commit();
            System.out.println("Migration completed. Rows transferred: " + migrated);
            return migrated;
        } catch (SQLException | RuntimeException exception) {
            target.rollback();
            throw exception;
        } finally {
            target.setAutoCommit(originalAutoCommit);
        }
    }

    private int writeBatch(PreparedStatement insert, List<Book> books) throws SQLException {
        for (Book book : books) {
            insert.setLong(1, book.id());
            insert.setString(2, book.title());
            insert.setString(3, book.authorFirstName());
            insert.setString(4, book.authorLastName());
            if (book.publishedYear() == null) insert.setNull(5, Types.INTEGER);
            else insert.setInt(5, book.publishedYear());
            insert.setString(6, book.isbn());
            insert.addBatch();
        }

        int[] results = insert.executeBatch();
        int successful = 0;
        for (int result : results) {
            if (result == Statement.EXECUTE_FAILED)
                throw new SQLException("A row in the JDBC batch failed.");
            if (result == Statement.SUCCESS_NO_INFO) successful++;
            else if (result >= 0) successful += result;
        }
        System.out.println("Batch processed. Successful row count: " + successful);
        return successful;
    }
}
