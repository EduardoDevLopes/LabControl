-- Script de banco de dados do LabControl.
-- Reaproveitado das etapas anteriores do PI (nenhuma alteração de
-- estrutura foi necessária: a refatoração desta etapa ocorreu somente
-- no código Java, mantendo o mesmo modelo relacional).

CREATE DATABASE IF NOT EXISTS labcontrol;

USE labcontrol;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    perfil VARCHAR(50) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS equipamentos (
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
