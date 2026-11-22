delete from books
where (title = 'Effective Java' and author = 'Joshua Bloch' and published_year = 2018)
   or (title = 'Java Concurrency in Practice' and author = 'Brian Goetz' and published_year = 2006)
   or (title = 'Clean Code' and author = 'Robert Martin' and published_year = 2008);
