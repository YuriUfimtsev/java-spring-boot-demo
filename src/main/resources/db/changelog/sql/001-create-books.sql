create table books
(
    id             bigserial primary key,
    title          varchar(200) not null,
    author         varchar(100) not null,
    published_year integer
);
