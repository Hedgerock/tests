CREATE TABLE if not exists developers (
    id serial primary key ,
    first_name varchar(255),
    last_name varchar(255),
    email varchar(255),
    speciality varchar(255),
    status varchar(255) check (status in ('ACTIVE', 'DELETE'))
)