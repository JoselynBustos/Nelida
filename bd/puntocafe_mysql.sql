CREATE DATABASE IF NOT EXISTS puntocafe_utez CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE puntocafe_utez;

CREATE TABLE IF NOT EXISTS USUARIOS_CAFE (
    ID_USUARIO      INT AUTO_INCREMENT PRIMARY KEY,
    NOMBRE_COMPLETO VARCHAR(120) NOT NULL,
    CORREO          VARCHAR(120) NOT NULL UNIQUE,
    MATRICULA       VARCHAR(50)  NOT NULL UNIQUE,
    PASSWORD        VARCHAR(120) NOT NULL,
    TELEFONO        VARCHAR(30),
    GRADO_GRUPO     VARCHAR(80),
    ROL             VARCHAR(30)  DEFAULT 'Estudiante' NOT NULL
);

CREATE TABLE IF NOT EXISTS PRODUCTOS_CAFE (
    ID_PRODUCTO     INT PRIMARY KEY,
    NOMBRE          VARCHAR(80)  NOT NULL,
    CATEGORIA       VARCHAR(50)  NOT NULL,
    PRECIO          DECIMAL(8,2) NOT NULL,
    STOCK           INT          NOT NULL
);

CREATE TABLE IF NOT EXISTS PEDIDOS_CAFE (
    ID_PEDIDO       INT AUTO_INCREMENT PRIMARY KEY,
    NOMBRE_CLIENTE  VARCHAR(120) NOT NULL,
    PRODUCTO        VARCHAR(80)  NOT NULL,
    CATEGORIA       VARCHAR(50)  NOT NULL,
    PRECIO          DECIMAL(8,2) NOT NULL,
    ESTADO          VARCHAR(30)  DEFAULT 'Esperando' NOT NULL,
    HORA            VARCHAR(30)  NOT NULL
);

INSERT INTO USUARIOS_CAFE (NOMBRE_COMPLETO, CORREO, MATRICULA, PASSWORD, TELEFONO, GRADO_GRUPO, ROL) VALUES
('David Alegría Rojas', '20243tn045@utez.edu.mx', '20243tn045', '123456', '777 234 8910', '4° Cuatrimestre • Grupo "A"', 'Estudiante'),
('Joselyn Eunice Bustos Villasana', '20253ds021@utez.edu.mx', '20253ds021', '123456', '777 345 1290', '4° Cuatrimestre • Grupo "A"', 'Estudiante'),
('Jimena Hernández Bautista', 'jimena@utez.edu.mx', '20243tn046', '123456', '777 412 8899', '4° Cuatrimestre • Grupo "A"', 'Estudiante'),
('Tania Martínez Ballesteros', 'tania@utez.edu.mx', '20243tn047', '123456', '777 523 7711', '4° Cuatrimestre • Grupo "A"', 'Estudiante'),
('Cajero PuntoCafé', 'cajero@utez.edu.mx', 'cajero', '123456', '777 100 2000', 'Personal Cafetería', 'Cajero'),
('Administrador PuntoCafé', 'admin@utez.edu.mx', 'admin', '123456', '777 100 3000', 'Administración General', 'Administrador');

INSERT INTO PRODUCTOS_CAFE (ID_PRODUCTO, NOMBRE, CATEGORIA, PRECIO, STOCK) VALUES
(0, 'Café', 'Bebidas', 32.50, 20),
(1, 'Coca', 'Bebidas', 22.00, 25),
(2, 'Torta', 'Comida', 45.00, 15),
(3, 'Dulce', 'Postres', 15.00, 30),
(4, 'Enchiladas', 'Comida', 55.00, 11),
(5, 'Tacos Dorados', 'Comida', 50.00, 11),
(6, 'Acorazado', 'Comida', 48.00, 9);

INSERT INTO PEDIDOS_CAFE (NOMBRE_CLIENTE, PRODUCTO, CATEGORIA, PRECIO, ESTADO, HORA) VALUES
('Joselyn Bustos', 'Tacos Dorados', 'Comida', 50.00, 'Esperando', '09:15 am'),
('Jimena Bautista', 'Acorazado', 'Comida', 48.00, 'Esperando', '09:17 am');
