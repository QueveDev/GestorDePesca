CREATE DATABASE IF NOT EXISTS gestor_pesca CHARACTER SET utf8mb4;
USE gestor_pesca;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sitio (
    id_sitio INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    ubicacion VARCHAR(255) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

-- Cada captura enlaza al pescador que la registra y al sitio elegido, que puede haberlo creado otro usuario.
CREATE TABLE IF NOT EXISTS captura (
    id_captura INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_sitio INT NOT NULL,
    especie VARCHAR(150) NOT NULL,
    fecha DATE NOT NULL,
    talla_cm DECIMAL(10,2) NOT NULL,
    peso_kg DECIMAL(10,3) NOT NULL,
    cebo VARCHAR(150) NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_sitio) REFERENCES sitio(id_sitio)
) ENGINE=InnoDB;

-- Varios usuarios pueden marcar el mismo sitio. La clave compuesta impide que un usuario lo marque dos veces.
CREATE TABLE IF NOT EXISTS favorito (
    id_usuario INT NOT NULL,
    id_sitio INT NOT NULL,
    PRIMARY KEY (id_usuario, id_sitio),
    -- Al borrar un usuario o un sitio se eliminan también sus filas de esta tabla de favoritos.
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_sitio) REFERENCES sitio(id_sitio) ON DELETE CASCADE
) ENGINE=InnoDB;
