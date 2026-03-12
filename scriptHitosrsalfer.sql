CREATE DATABASE conexion_eclipse_hitos;
USE conexion_eclipse_hitos;

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contraseña VARCHAR(100) NOT NULL
);

INSERT INTO usuarios (usuario, contraseña)
VALUES ('admin', 'admin');

CREATE TABLE empleados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    departamento VARCHAR(100) NOT NULL
);

INSERT INTO empleados (nombre, departamento) VALUES
('Carlos', 'Ventas'),
('Lucia', 'Marketing'),
('Pedro', 'IT'),
('Ana', 'RRHH'),
('Javier', 'Logistica'),
('Marta', 'Contabilidad'),
('Sergio', 'IT'),
('Laura', 'Marketing'),
('Daniel', 'Ventas'),
('Elena', 'RRHH');

CREATE TABLE productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio DOUBLE NOT NULL CHECK (precio >= 0),
    stock INT NOT NULL CHECK (stock >= 0)
);
delete from productos where nombre ='Patata';
INSERT INTO productos (nombre, precio, stock) VALUES
('Teclado', 25.50, 10),
('Ratón', 15.00, 20),
('Monitor', 199.99, 5);