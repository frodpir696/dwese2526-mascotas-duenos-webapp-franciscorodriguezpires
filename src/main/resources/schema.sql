CREATE TABLE IF NOT EXISTS owners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_number VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NULL,
    address VARCHAR(255) NULL
);

CREATE TABLE IF NOT EXISTS pets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    microchip_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    species VARCHAR(50) NOT NULL,
    breed VARCHAR(80) NULL,
    birth_date DATE NULL,
    owner_id BIGINT NOT NULL,
    CONSTRAINT fk_pets_owner
        FOREIGN KEY (owner_id)
        REFERENCES owners(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);
