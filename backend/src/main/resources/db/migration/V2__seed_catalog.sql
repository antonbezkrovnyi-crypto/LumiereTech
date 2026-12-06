INSERT INTO categories (name) VALUES ('Смартфони');
INSERT INTO categories (name) VALUES ('Ноутбуки');
INSERT INTO categories (name) VALUES ('Аудіо');

INSERT INTO products (category_id, name, description, price, image_url, stock, specs_json) VALUES
((SELECT id FROM categories WHERE name = 'Смартфони'), 'Lumière Phone X1',
 'Флагманський смартфон із яскравим AMOLED-дисплеєм та швидкою зарядкою.', 24999.00,
 'https://picsum.photos/seed/lumiere-1/600/600', 25,
 '{"Екран":"6.7 AMOLED 120 Гц","Пам''ять":"256 ГБ","ОЗП":"12 ГБ"}'),

((SELECT id FROM categories WHERE name = 'Ноутбуки'), 'Lumière Book 14',
 'Легкий 14-дюймовий ноутбук для навчання та роботи.', 42999.00,
 'https://picsum.photos/seed/lumiere-2/600/600', 15,
 '{"Екран":"14 IPS Full HD","ОЗП":"16 ГБ","SSD":"512 ГБ"}'),

((SELECT id FROM categories WHERE name = 'Аудіо'), 'Lumière Buds',
 'Бездротові навушники з активним шумозаглушенням.', 3299.00,
 'https://picsum.photos/seed/lumiere-3/600/600', 50,
 '{"Тип":"TWS, вкладиші","Шумозаглушення":"Активне"}');