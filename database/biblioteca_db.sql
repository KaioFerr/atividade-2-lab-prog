-- =====================================================================
-- Banco de dados do Sistema de Gerenciamento da Biblioteca
-- "Conhecimento para Todos"
-- =====================================================================

-- Garante que os acentos sejam gravados corretamente, qualquer que seja
-- o charset padrão do cliente usado para rodar o script
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS biblioteca_db;
CREATE DATABASE biblioteca_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE biblioteca_db;

-- ---------------------------------------------------------------------
-- Funcionários e voluntários com acesso ao sistema
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id    INT          NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    senha VARCHAR(255) NOT NULL, -- hash PBKDF2, nunca a senha em texto puro
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
);

-- ---------------------------------------------------------------------
-- Acervo
-- ---------------------------------------------------------------------
CREATE TABLE livro (
    id             INT          NOT NULL AUTO_INCREMENT,
    titulo         VARCHAR(150) NOT NULL,
    autor          VARCHAR(100) NOT NULL,
    editora        VARCHAR(100) NOT NULL,
    ano_publicacao INT          NOT NULL,
    isbn           VARCHAR(20)  NOT NULL,
    quantidade     INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_livro_isbn (isbn),
    CONSTRAINT ck_livro_quantidade CHECK (quantidade >= 0)
);

-- ---------------------------------------------------------------------
-- Usuários de teste
--   admin@biblioteca.com       / admin123
--   voluntario@biblioteca.com  / voluntario123
-- Para gerar o hash de uma nova senha:
--   java -cp target/classes util.SenhaUtil <senha>
-- ---------------------------------------------------------------------
INSERT INTO usuario (nome, email, senha) VALUES
('Administrador', 'admin@biblioteca.com',
 'pbkdf2$210000$cqm6j15J5SMis9VXCGxdVg==$GALTnKToee4BKpHLyr8jcjJ6RGjno4nPnabGuS/9HaE='),
('Maria Voluntária', 'voluntario@biblioteca.com',
 'pbkdf2$210000$3o4PLJCE7xXuXzM84/bjjQ==$p5/RexcFdeNYHVr3fDAMvT++oVyIaoPk5mVzPZ7NtlE=');

-- ---------------------------------------------------------------------
-- Livros de teste
-- ---------------------------------------------------------------------
INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES
('Dom Casmurro',               'Machado de Assis',      'Penguin-Companhia',  2016, '9788582850350', 4),
('Memórias Póstumas de Brás Cubas', 'Machado de Assis', 'Penguin-Companhia',  2014, '9788582850220', 2),
('Vidas Secas',                'Graciliano Ramos',      'Record',             2019, '9788501114624', 3),
('O Cortiço',                  'Aluísio Azevedo',       'Ática',              2011, '9788508132683', 5),
('Grande Sertão: Veredas',     'João Guimarães Rosa',   'Companhia das Letras', 2019, '9788535932072', 1),
('A Hora da Estrela',          'Clarice Lispector',     'Rocco',              2017, '9788532530868', 3),
('Código Limpo',               'Robert C. Martin',      'Alta Books',         2009, '9788576082675', 2),
('Padrões de Projeto',         'Erich Gamma et al.',    'Bookman',            2000, '9788573076103', 2);
