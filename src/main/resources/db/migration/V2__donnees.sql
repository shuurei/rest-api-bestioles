INSERT INTO species (id, common_name, latin_name) VALUES
(1, 'Chat',  'Felis silvestris catus'),
(2, 'Chien', 'Canis lupus familiaris'),
(3, 'Lapin', 'Oryctolagus cuniculus');

INSERT INTO animal (id, name, sex, color, species_id) VALUES
(1, 'Rex',     'M', 'Fauve', 2),
(2, 'Mia',     'F', 'Noir',  1),
(3, 'Caramel', 'M', 'Roux',  3),
(4, 'Nala',    'F', 'Tigré', 1),
(5, 'Oscar',   'M', NULL,    2),
(6, 'Pomme',   'F', 'Gris',  3),
(7, 'Tigrou',  'M', 'Tigré', 1);

INSERT INTO person (id, first_name, last_name, age, username, password, is_active) VALUES
(1, 'Henri', 'Lamarque', 41, 'hlamarque', '{noop}a-remplacer', TRUE),
(2, 'Lea',   'Martin',   23, 'lmartin',   '{noop}a-remplacer', TRUE),
(3, 'Karim', 'Benali',   35, 'kbenali',   '{noop}a-remplacer', TRUE),
(4, 'Sofia', 'Rossi',    27, 'srossi',    '{noop}a-remplacer', TRUE);

INSERT INTO person_animals (person_id, animals_id) VALUES
(2, 1), (2, 2),
(3, 2), (3, 4),
(4, 5), (4, 6), (4, 7);

INSERT INTO role (id, label) VALUES
(1, 'ROLE_EMPLOYE'),
(2, 'ROLE_USER'),
(3, 'ROLE_ADMIN');

SELECT setval(pg_get_serial_sequence('species', 'id'), (SELECT MAX(id) FROM species));
SELECT setval(pg_get_serial_sequence('animal', 'id'), (SELECT MAX(id) FROM animal));
SELECT setval(pg_get_serial_sequence('person', 'id'), (SELECT MAX(id) FROM person));
SELECT setval(pg_get_serial_sequence('role', 'id'), (SELECT MAX(id) FROM role));
