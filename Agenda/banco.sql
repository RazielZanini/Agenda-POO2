CREATE DATABASE IF NOT EXISTS agenda CHARACTER SET utf8mb4;
USE agenda;

CREATE TABLE IF NOT EXISTS compromisso (
    codigo    INT AUTO_INCREMENT PRIMARY KEY,
    descricao VARCHAR(200) NOT NULL,
    data      DATE         NOT NULL,
    horario   TIME         NOT NULL,
    contato   VARCHAR(100) NOT NULL,
    telefone  VARCHAR(20)  NOT NULL,
    situacao  VARCHAR(10)  NOT NULL DEFAULT 'Pendente'
);
