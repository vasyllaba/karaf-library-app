CREATE KEYSPACE IF NOT EXISTS library_ks
            WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

USE library_ks;

CREATE TABLE IF NOT EXISTS books_by_id
(
    id        UUID PRIMARY KEY,
    title     text,
    author    text,
    isbn      text,
    available boolean
);

CREATE TABLE IF NOT EXISTS books_by_author
(
    author    text,
    book_id   UUID,
    title     text,
    isbn      text,
    available boolean,
    PRIMARY KEY (author, book_id)
) WITH CLUSTERING ORDER BY (book_id ASC);

CREATE TABLE IF NOT EXISTS books_by_title
(
    title     text,
    book_id   UUID,
    author    text,
    isbn      text,
    available boolean,
    PRIMARY KEY (title, book_id)
) WITH CLUSTERING ORDER BY (book_id ASC);

CREATE TABLE IF NOT EXISTS readers
(
    id                UUID PRIMARY KEY,
    name              text,
    email             text,
    registration_date date
);

CREATE TABLE IF NOT EXISTS readers_by_email
(
    email             text PRIMARY KEY,
    reader_id         UUID,
    name              text,
    registration_date date
);

CREATE TABLE IF NOT EXISTS loans_by_reader
(
    reader_id   UUID,
    loan_date   date,
    id          UUID,
    book_id     UUID,
    return_date date,
    status      text,
    PRIMARY KEY (reader_id, loan_date, id)
) WITH CLUSTERING ORDER BY (loan_date DESC);

CREATE TABLE IF NOT EXISTS loans_by_book
(
    book_id     UUID,
    loan_date   date,
    id          UUID,
    reader_id   UUID,
    return_date date,
    status      text,
    PRIMARY KEY (book_id, loan_date, id)
) WITH CLUSTERING ORDER BY (loan_date DESC);

CREATE TABLE IF NOT EXISTS loans_by_return_date
(
    return_date date,
    id UUID,
    status text,
    book_id     UUID,
    reader_id   UUID,
    loan_date   date,
    PRIMARY KEY ((return_date), id)
);
