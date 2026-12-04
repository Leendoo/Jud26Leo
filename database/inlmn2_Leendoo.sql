-- Task 2: Create database
create database if not exists vetclinic;
use vetclinic;
create table owner(
    id int primary key auto_increment,
    name varchar(255),
    phone varchar(20) unique
);
show tables;
CREATE TABLE pet (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    species VARCHAR(50),
    owner_id INT,
    FOREIGN KEY (owner_id) REFERENCES owner(id)
);
describe pet;

CREATE TABLE visit (
    id INT PRIMARY KEY AUTO_INCREMENT,
    visit_date DATE,
    diagnosis VARCHAR(255),
    fee DECIMAL(10,2) CHECK (fee >= 0),
    pet_id INT,
    FOREIGN KEY (pet_id) REFERENCES pet(id)
);
DESCRIBE visit;
SHOW TABLES;

-- Task 3: Insert owners
insert into owner (name, phone)
values ('Anna Bergs', '070-111 11 11'),
       ('Erik Holm', '070-222 22 22'),
       ('Sara Lind', ' 070-333 33 33');
select * from owner;

-- Insert pets
Insert into pet(name, species, owner_id)
values ('Rex', 'Hund', 1),
       ('Misse', 'Katt', 1),
       ('Bella', 'Hund', 2),
       ('Pelle', 'Kanin', 3);
select * from pet;

-- Insert visits
Insert into visit (visit_date, diagnosis,fee,pet_id)
values ('2026-01-10','Vaccination',450,1),
       ('2026-02-02','klokklippning',150,1),
       ('2026-02-14','Öroninflammation',600,2),
       ('2026-01-20', 'Hälta',800,3),
       ('2026-04-05','Kontroll',300,3),
       ('2026-02-28','Tandkontroll',350,4);
select * from visit;

-- Count rows in each table
select count(*) from owner;
select count(*) from pet;
select count(*) from visit;

-- Add myself as an owner
Insert into owner(name, phone)
values('Leo', '070-222-33-55');

-- Add my own pet
Insert into pet(name, species, owner_id)
values('Goldie','Apa', Last_insert_id());

-- Count rows in each table
select count(*) from owner;
select count(*) from pet;
select count(*) from visit;

-- Task 5: Foreign key constraint
Insert into pet(name, species, owner_id)
values('Testpet', 'Hund', 999);

-- Test CHECK constraint
INSERT INTO visit (visit_date, diagnosis, fee, pet_id)
VALUES ('2026-05-01', 'Test', -100, 1);

-- Task 6 Transaction
start transaction;
insert into owner(name,phone)
values('Hanna Johansson', '070-333 67 67');
update pet
set owner_id = Last_Insert_id()
where id = 1;
commit;
select * from owner;
select * from pet;

-- Task 9: Normalize species
CREATE TABLE species (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO species (name)
SELECT DISTINCT species FROM pet;

ALTER TABLE pet ADD COLUMN species_id INT;

UPDATE pet
    JOIN species ON pet.species = species.name
SET pet.species_id = species.id;

ALTER TABLE pet
    ADD FOREIGN KEY (species_id) REFERENCES species(id);

ALTER TABLE pet DROP COLUMN species;

-- Verify the result
SELECT * FROM species;
SELECT * FROM pet;