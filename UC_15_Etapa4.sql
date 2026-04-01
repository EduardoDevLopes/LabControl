CREATE DATABASE labcontrol;

USE labcontrol;

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    perfil VARCHAR(50) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(50) NOT NULL
);

CREATE TABLE equipamentos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    quantidade INT NOT NULL,
    status VARCHAR(50) NOT NULL
);

INSERT INTO usuarios (nome, email, perfil, login, senha) VALUES
('Administrador Geral', 'admin@lab.com', 'Administrador', 'admin', '123'),
('Carlos Técnico', 'tecnico@lab.com', 'Técnico de Laboratório', 'tecnico', '123'),
('Ana Operadora', 'operador@lab.com', 'Operador', 'operador', '123');

INSERT INTO equipamentos (nome, descricao, quantidade, status) VALUES
('Microscópio', 'Equipamento óptico', 5, 'Em uso'),
('Balança', 'Balança digital', 3, 'Disponível'),
('Centrífuga', 'Equipamento de separação', 2, 'Disponível');

SELECT * FROM usuarios;
SELECT * FROM equipamentos;