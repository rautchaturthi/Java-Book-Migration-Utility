CREATE DATABASE IF NOT EXISTS new_library;
USE new_library;

CREATE TABLE IF NOT EXISTS books (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author_first_name VARCHAR(120),
    author_last_name VARCHAR(180),
    published_year INT NULL,
    isbn VARCHAR(32)
);
