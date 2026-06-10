INSERT IGNORE INTO users (username, password, enabled) VALUES
('admin', '$2a$12$HnF3pSI.kpCNujmMgcQDA.fbGt2TFPbmMDH.rT4wUKLvOKEzsvlTC', TRUE),
('user', '$2a$12$HnF3pSI.kpCNujmMgcQDA.fbGt2TFPbmMDH.rT4wUKLvOKEzsvlTC', TRUE),
('fr4nc15c0737@gmail.com', '$2a$12$HnF3pSI.kpCNujmMgcQDA.fbGt2TFPbmMDH.rT4wUKLvOKEzsvlTC', TRUE);

INSERT IGNORE INTO authorities (username, authority) VALUES
('admin', 'ROLE_ADMIN'),
('user', 'ROLE_USER'),
('fr4nc15c0737@gmail.com', 'ROLE_ADMIN'),
('fr4nc15c0737@gmail.com', 'ROLE_USER');

INSERT IGNORE INTO owners (id, document_number, full_name, email, phone_number, address) VALUES
(1, '12345678A', 'Laura García', 'laura.garcia@mail.com', '600111222', 'Calle Mayor 1, Sevilla'),
(2, '23456789B', 'Pedro Sánchez', 'pedro.sanchez@mail.com', '600222333', 'Avenida del Parque 23, Málaga'),
(3, '34567890C', 'Marta Ruiz', 'marta.ruiz@mail.com', '600333444', 'Plaza del Sol 14, Granada'),
(4, '45678901D', 'Antonio López', 'antonio.lopez@mail.com', '600444555', 'Calle Gran Vía 8, Córdoba'),
(5, '56789012E', 'Carmen Torres', 'carmen.torres@mail.com', '600555666', 'Avenida de la Libertad 42, Cádiz');

INSERT IGNORE INTO pets (id, microchip_code, name, species, breed, birth_date, owner_id) VALUES
(1, 'MC-001-2026', 'Luna', 'Perro', 'Labrador', '2020-05-14', 1),
(2, 'MC-002-2026', 'Milo', 'Gato', 'Europeo', '2021-09-03', 1),
(3, 'MC-003-2026', 'Nala', 'Perro', 'Pastor alemán', '2019-02-11', 2),
(4, 'MC-004-2026', 'Toby', 'Conejo', 'Enano', '2022-01-25', 3),
(5, 'MC-005-2026', 'Kiwi', 'Pájaro', 'Canario', '2023-06-30', 4),
(6, 'MC-006-2026', 'Pepa', 'Perro', 'Bichón maltés', '2018-11-19', 5),
(7, 'MC-007-2026', 'Rocky', 'Gato', 'Siamés', '2020-08-07', 2),
(8, 'MC-008-2026', 'Duna', 'Perro', 'Border collie', '2021-04-22', 3);
