CREATE TABLE IF NOT EXISTS developers (
    id bigint primary key not null,
    first_name varchar(255),
    last_name varchar(255),
    email varchar(255),
    speciality varchar(255),
    status varchar(255) check ( status in ('ACTIVE', 'DELETE') )
);

INSERT INTO developers (id, first_name, last_name, email, speciality, status)
    VALUES
        (1, 'hedgerock', 'testovich', 'hedgerock@gmail.com', 'Java', 'ACTIVE'),
        (2, 'slayzer', 'testovich', 'slayzer@gmail.com', 'Java', 'ACTIVE'),
        (3, 'thexacki', 'testovich', 'thexacki@gmail.com', 'Java', 'ACTIVE');