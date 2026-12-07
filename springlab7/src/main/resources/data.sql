-- Заполняем справочник званий
INSERT INTO ranks (title) VALUES ('Лейтенант');
INSERT INTO ranks (title) VALUES ('Майор');
INSERT INTO ranks (title) VALUES ('Рядовой');

INSERT INTO addresses (post_index, country, region, district, city, street, house, apartment)
VALUES ('602267', 'Россия', 'Владимирская область', 'Муромский', 'Муром', 'Орловская', '23', '15');

INSERT INTO addresses (post_index, country, region, district, city, street, house, apartment)
VALUES ('101000', 'Россия', 'Московская область', 'Центральный', 'Москва', 'Тверская', '1', '10');

INSERT INTO servicemen (surname, name, patronymic, nationality, birth_date, position, rank_id, address_id)
VALUES ('Иванов', 'Иван', 'Иванович', 'Русский', '1990-05-15', 'Командир взвода', 1, 1);

INSERT INTO servicemen (surname, name, patronymic, nationality, birth_date, position, rank_id, address_id)
VALUES ('Петров', 'Петр', 'Петрович', 'Белорус', '1985-11-20', 'Начальник штаба', 2, 2);

INSERT INTO users (username, password, role)
VALUES ('admin', '$2a$10$X69d1fAsAS4yJFPfYFfBPu9rGrmK06eKtrwAZE3nzwYQEt1PZzfI6', 'ROLE_ADMIN');

INSERT INTO users (username, password, role)
VALUES ('user', '$2a$10$iHTt7saUu6OWrTgW1SmTq.WzUt0cykEbG7huQWRebqfkNXh0K8j6C', 'ROLE_USER');