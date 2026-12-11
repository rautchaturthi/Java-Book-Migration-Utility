CREATE DATABASE IF NOT EXISTS legacy_library;
USE legacy_library;

CREATE TABLE IF NOT EXISTS old_books (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255),
    published_year INT NULL,
    isbn VARCHAR(32)
);

INSERT INTO old_books (id, title, author, published_year, isbn) VALUES
(1, 'Pride and Prejudice', 'Jane Austen', 1813, '9780141439518'),
(2, 'Middlemarch', 'Mary Ann Evans', 1871, '9780140449266')
ON DUPLICATE KEY UPDATE title = VALUES(title);
