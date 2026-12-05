-- Proyecto II UTN. MariaDB 10.4.32. Ejecutar como administrador.
-- Instalacion inicial solamente: no ejecutar sobre una base existente.
SET NAMES utf8mb4;
CREATE DATABASE sistema_bancario CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sistema_bancario;
CREATE TABLE clientes (
 id_cliente INT AUTO_INCREMENT PRIMARY KEY,
 identificacion VARCHAR(20) NOT NULL UNIQUE,
 nombre VARCHAR(120) NOT NULL,
 telefono VARCHAR(20) NOT NULL,
 correo VARCHAR(120) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE cuentas (
 id_cuenta INT AUTO_INCREMENT PRIMARY KEY,
 id_cliente INT NOT NULL,
 numero_cuenta VARCHAR(36) NOT NULL UNIQUE,
 saldo DECIMAL(15,2) NOT NULL DEFAULT 0,
 fecha_apertura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 estado ENUM('ACTIVA','CERRADA') NOT NULL DEFAULT 'ACTIVA',
 CHECK (saldo >= 0),
 CHECK (estado <> 'CERRADA' OR saldo = 0),
 FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE movimientos (
 id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
 cuenta_origen INT NULL,
 cuenta_destino INT NULL,
 tipo ENUM('DEPOSITO','RETIRO','TRANSFERENCIA') NOT NULL,
 monto DECIMAL(15,2) NOT NULL,
 fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 estado ENUM('APLICADO','RECHAZADO') NOT NULL,
 detalle VARCHAR(255) NOT NULL,
 CHECK (monto > 0),
 CHECK ((tipo='DEPOSITO' AND cuenta_origen IS NULL AND cuenta_destino IS NOT NULL)
 OR (tipo='RETIRO' AND cuenta_origen IS NOT NULL AND cuenta_destino IS NULL)
 OR (tipo='TRANSFERENCIA' AND cuenta_origen IS NOT NULL AND cuenta_destino IS NOT NULL AND cuenta_origen <> cuenta_destino)),
 FOREIGN KEY (cuenta_origen) REFERENCES cuentas(id_cuenta) ON DELETE RESTRICT,
 FOREIGN KEY (cuenta_destino) REFERENCES cuentas(id_cuenta) ON DELETE RESTRICT,
 INDEX idx_origen_fecha (cuenta_origen,fecha),
 INDEX idx_destino_fecha (cuenta_destino,fecha)
) ENGINE=InnoDB;
DELIMITER $$
CREATE PROCEDURE sp_crear_cuenta(IN p_id_cliente INT, OUT p_id_cuenta INT)
SQL SECURITY DEFINER
BEGIN
 INSERT INTO cuentas(id_cliente,numero_cuenta) VALUES(p_id_cliente,UUID());
 SET p_id_cuenta=LAST_INSERT_ID();
END$$
CREATE PROCEDURE sp_registrar_movimiento(
 IN p_cuenta_origen INT, IN p_cuenta_destino INT,
 IN p_tipo VARCHAR(20), IN p_monto DECIMAL(15,2),
 IN p_estado VARCHAR(15), IN p_detalle VARCHAR(255))
SQL SECURITY DEFINER
BEGIN
 INSERT INTO movimientos(cuenta_origen,cuenta_destino,tipo,monto,estado,detalle)
 VALUES(p_cuenta_origen,p_cuenta_destino,p_tipo,p_monto,p_estado,p_detalle);
END$$
DELIMITER ;
START TRANSACTION;
INSERT INTO clientes(identificacion,nombre,telefono,correo) VALUES
 ('1001','Ana López','88880001','ana@ejemplo.com'),
 ('1002','Luis Mora','88880002','luis@ejemplo.com'),
 ('1003','María Ruiz','88880003','maria@ejemplo.com');
SET @cliente1=(SELECT id_cliente FROM clientes WHERE identificacion='1001');
SET @cliente2=(SELECT id_cliente FROM clientes WHERE identificacion='1002');
SET @cliente3=(SELECT id_cliente FROM clientes WHERE identificacion='1003');
CALL sp_crear_cuenta(@cliente1,@cuenta1);
CALL sp_crear_cuenta(@cliente2,@cuenta2);
CALL sp_crear_cuenta(@cliente3,@cuenta3);
UPDATE cuentas SET saldo=100000 WHERE id_cuenta=@cuenta1;
UPDATE cuentas SET saldo=50000 WHERE id_cuenta=@cuenta2;
UPDATE cuentas SET saldo=10000 WHERE id_cuenta=@cuenta3;
CALL sp_registrar_movimiento(NULL,@cuenta1,'DEPOSITO',100000,'APLICADO','Saldo inicial');
CALL sp_registrar_movimiento(NULL,@cuenta2,'DEPOSITO',50000,'APLICADO','Saldo inicial');
CALL sp_registrar_movimiento(NULL,@cuenta3,'DEPOSITO',10000,'APLICADO','Saldo inicial');
COMMIT;
-- Usuario exclusivo de laboratorio. Si ya existe, revisar sus permisos antes de continuar.
CREATE USER 'usuario_banco'@'localhost' IDENTIFIED BY 'Banco2026';
GRANT SELECT,INSERT,UPDATE,DELETE ON sistema_bancario.clientes TO 'usuario_banco'@'localhost';
GRANT SELECT,UPDATE ON sistema_bancario.cuentas TO 'usuario_banco'@'localhost';
GRANT SELECT ON sistema_bancario.movimientos TO 'usuario_banco'@'localhost';
GRANT EXECUTE ON PROCEDURE sistema_bancario.sp_crear_cuenta TO 'usuario_banco'@'localhost';
GRANT EXECUTE ON PROCEDURE sistema_bancario.sp_registrar_movimiento TO 'usuario_banco'@'localhost';
-- Verificacion inicial: 3 clientes, 3 cuentas, 3 movimientos, total 160000.00.
SHOW TABLES;
SHOW PROCEDURE STATUS WHERE Db='sistema_bancario';
SHOW GRANTS FOR 'usuario_banco'@'localhost';
SELECT * FROM clientes ORDER BY id_cliente;
SELECT * FROM cuentas ORDER BY id_cuenta;
SELECT * FROM movimientos ORDER BY id_movimiento;
SELECT SUM(saldo) AS saldo_total FROM cuentas;
