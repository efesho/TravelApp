-- Initial sample users
INSERT INTO users (full_name, role) VALUES
('Иван Иванов', 'EMPLOYEE'),
('Мария Петрова', 'EMPLOYEE'),
('Павел Менеджеров', 'MANAGER')
ON CONFLICT DO NOTHING;
