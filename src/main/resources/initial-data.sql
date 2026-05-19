-- Training Types
INSERT INTO training_types (id, training_type_name) VALUES (1, 'Yoga');
INSERT INTO training_types (id, training_type_name) VALUES (2, 'Fitness');
INSERT INTO training_types (id, training_type_name) VALUES (3, 'Crossfit');

-- Trainees
-- password123 -> $2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu
INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (1, 'Roman', 'Trainee', 'Roman.Trainee', '$2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu', true);
INSERT INTO trainees (id, date_of_birth, address) VALUES (1, '2000-01-01', 'Kyiv');

INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (2, 'Olena', 'Ivanova', 'Olena.Ivanova', '$2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu', true);
INSERT INTO trainees (id, date_of_birth, address) VALUES (2, '1995-05-15', 'Lviv');

INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (3, 'Andriy', 'Shevchenko', 'Andriy.Shevchenko', '$2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu', false);
INSERT INTO trainees (id, date_of_birth, address) VALUES (3, '1988-10-20', 'Odesa');

-- Trainers
INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (4, 'Ivan', 'Trainer', 'Ivan.Trainer', '$2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu', true);
INSERT INTO trainers (id, specialization_id) VALUES (4, 1);

INSERT INTO users (id, first_name, last_name, username, password, is_active) VALUES (5, 'Svitlana', 'Kravchenko', 'Svitlana.Kravchenko', '$2a$10$HmUhcRjCREWl5pfA4P1VB.MNXsX6DlcDnUNTpQHn1WMn2vQgtalAu', true);
INSERT INTO trainers (id, specialization_id) VALUES (5, 2);

-- Trainings
INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) VALUES (1, 1, 4, 'Morning Yoga', 1, '2026-05-01', 60);
INSERT INTO trainings (id, trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) VALUES (2, 2, 5, 'Evening Fitness', 2, '2026-05-02', 45);

-- Reset sequences (PostgreSQL)
SELECT setval('training_types_id_seq', (SELECT max(id) FROM training_types));
SELECT setval('users_id_seq', (SELECT max(id) FROM users));
SELECT setval('trainings_id_seq', (SELECT max(id) FROM trainings));
