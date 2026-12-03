-- Banco de dados do PetCare
CREATE DATABASE IF NOT EXISTS petcare
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petcare;

CREATE TABLE IF NOT EXISTS tutor (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    cpf        CHAR(11)     NOT NULL UNIQUE,
    telefone   VARCHAR(11)  NOT NULL,
    email      VARCHAR(100),
    cep        CHAR(8),
    logradouro VARCHAR(150),
    bairro     VARCHAR(100),
    cidade     VARCHAR(100),
    uf         CHAR(2)
);

-- Um tutor tem vários animais.
-- RESTRICT: não deixa excluir um tutor que ainda tem animais.
CREATE TABLE IF NOT EXISTS animal (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nome            VARCHAR(100) NOT NULL,
    especie         VARCHAR(20)  NOT NULL,
    raca            VARCHAR(100),
    data_nascimento DATE,
    peso            DECIMAL(6,2),
    tutor_id        INT          NOT NULL,
    CONSTRAINT fk_animal_tutor FOREIGN KEY (tutor_id)
        REFERENCES tutor (id) ON DELETE RESTRICT
);

-- Um animal tem várias consultas.
-- CASCADE: ao excluir o animal, as consultas dele também são excluídas.
CREATE TABLE IF NOT EXISTS consulta (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    animal_id   INT          NOT NULL,
    data_hora   DATETIME     NOT NULL,
    motivo      VARCHAR(255) NOT NULL,
    diagnostico VARCHAR(500),
    valor       DECIMAL(10,2),
    CONSTRAINT fk_consulta_animal FOREIGN KEY (animal_id)
        REFERENCES animal (id) ON DELETE CASCADE
);
