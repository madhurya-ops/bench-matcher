-- Creates the tables and fake data. Running it again resets everything.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

DROP TABLE IF EXISTS selection, project_skill, project, associate_skill, associate, skill, users CASCADE;

CREATE TABLE users (
                       id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username      VARCHAR(50)  NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       full_name     VARCHAR(100) NOT NULL,
                       role          VARCHAR(10)  NOT NULL CHECK (role IN ('RMG', 'PM'))
);

CREATE TABLE skill (
                       id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE associate (
                           id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           employee_id      VARCHAR(20)  NOT NULL UNIQUE,
                           full_name        VARCHAR(100) NOT NULL,
                           experience_years INT          NOT NULL CHECK (experience_years >= 0),
                           available_from   DATE         NOT NULL,
                           status           VARCHAR(20)  NOT NULL DEFAULT 'ON_BENCH'
                               CHECK (status IN ('ON_BENCH', 'SELECTED', 'ALLOCATED'))
);

CREATE TABLE associate_skill (
                                 associate_id BIGINT NOT NULL REFERENCES associate(id),
                                 skill_id     BIGINT NOT NULL REFERENCES skill(id),
                                 PRIMARY KEY (associate_id, skill_id)
);

CREATE TABLE project (
                         id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         name           VARCHAR(100) NOT NULL,
                         min_experience INT          NOT NULL CHECK (min_experience >= 0),
                         start_date     DATE         NOT NULL,
                         created_by     BIGINT       NOT NULL REFERENCES users(id)
);

CREATE TABLE project_skill (
                               project_id BIGINT NOT NULL REFERENCES project(id),
                               skill_id   BIGINT NOT NULL REFERENCES skill(id),
                               PRIMARY KEY (project_id, skill_id)
);

-- associate_id is UNIQUE: one associate can never be selected twice.
CREATE TABLE selection (
                           id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           project_id   BIGINT      NOT NULL REFERENCES project(id),
                           associate_id BIGINT      NOT NULL UNIQUE REFERENCES associate(id),
                           selected_by  BIGINT      NOT NULL REFERENCES users(id),
                           selected_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Demo logins. crypt() stores a BCrypt hash, never the password itself.
INSERT INTO users (username, password_hash, full_name, role) VALUES
                                                                 ('rmg1', crypt('rmg123', gen_salt('bf', 10)), 'Demo RMG',   'RMG'),
                                                                 ('pm1',  crypt('pm123',  gen_salt('bf', 10)), 'Demo PM One', 'PM'),
                                                                 ('pm2',  crypt('pm123',  gen_salt('bf', 10)), 'Demo PM Two', 'PM');

INSERT INTO skill (name) VALUES
                             ('Java'), ('Spring Boot'), ('Angular'), ('React'), ('Python'), ('SQL'),
                             ('AWS'), ('Docker'), ('Selenium'), ('Power BI');

-- Made-up people: employee id, name, years, days until free, skills
CREATE TEMP TABLE seed (emp TEXT, name TEXT, yrs INT, days INT, skills TEXT);
INSERT INTO seed VALUES
                     ('E1001', 'Aarav Demo',    3,  0,  'Java,Spring Boot,SQL'),
                     ('E1002', 'Diya Demo',     5,  0,  'Java,Spring Boot,Angular,SQL'),
                     ('E1003', 'Kabir Demo',    2,  7,  'Angular,React'),
                     ('E1004', 'Meera Demo',    7,  15, 'Java,AWS,Docker'),
                     ('E1005', 'Rohan Demo',    1,  0,  'Python,SQL'),
                     ('E1006', 'Isha Demo',     4,  30, 'Python,AWS,Docker'),
                     ('E1007', 'Vivaan Demo',   6,  0,  'Java,Spring Boot,AWS'),
                     ('E1008', 'Anaya Demo',    2,  0,  'Selenium,Java'),
                     ('E1009', 'Arjun Demo',    8,  45, 'Java,Spring Boot,Docker,AWS'),
                     ('E1010', 'Saanvi Demo',   3,  10, 'React,Python'),
                     ('E1011', 'Reyansh Demo',  0,  0,  'Java,SQL'),
                     ('E1012', 'Kiara Demo',    4,  5,  'Power BI,SQL,Python'),
                     ('E1013', 'Dev Demo',      5,  20, 'Angular,Java'),
                     ('E1014', 'Tara Demo',     1,  0,  'React,Angular'),
                     ('E1015', 'Yash Demo',     6,  60, 'AWS,Docker,Python'),
                     ('E1016', 'Nisha Demo',    3,  0,  'Selenium,Python'),
                     ('E1017', 'Karan Demo',    2,  14, 'Java,Angular,SQL'),
                     ('E1018', 'Pooja Demo',    9,  0,  'Java,Spring Boot,SQL,AWS'),
                     ('E1019', 'Aditya Demo',   4,  0,  'React,Docker'),
                     ('E1020', 'Riya Demo',     2,  3,  'Power BI,SQL');

INSERT INTO associate (employee_id, full_name, experience_years, available_from)
SELECT emp, name, yrs, CURRENT_DATE + days FROM seed;

INSERT INTO associate_skill (associate_id, skill_id)
SELECT a.id, s.id
FROM seed x
         JOIN associate a ON a.employee_id = x.emp
         JOIN skill s ON s.name = ANY (string_to_array(x.skills, ','));
DROP TABLE seed;

INSERT INTO project (name, min_experience, start_date, created_by)
SELECT p.name, p.yrs, CURRENT_DATE + p.days, u.id
FROM (VALUES ('Retail Banking Portal', 3, 14, 'pm1'),
             ('Claims Dashboard',      2, 21, 'pm1'),
             ('Cloud Migration',       5, 30, 'pm2')) AS p(name, yrs, days, pm)
         JOIN users u ON u.username = p.pm;

INSERT INTO project_skill (project_id, skill_id)
SELECT p.id, s.id
FROM (VALUES ('Retail Banking Portal', 'Java,Spring Boot,Angular'),
             ('Claims Dashboard',      'Python,SQL,Power BI'),
             ('Cloud Migration',       'AWS,Docker,Java')) AS x(project, skills)
         JOIN project p ON p.name = x.project
         JOIN skill s ON s.name = ANY (string_to_array(x.skills, ','));

SELECT (SELECT count(*) FROM associate) AS associates,
       (SELECT count(*) FROM project)   AS projects,
       (SELECT count(*) FROM users)     AS users;