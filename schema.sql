-- ============================================================
-- HealthStockPro — Schema complet (fresh install + demo data)
-- Importer via : phpMyAdmin > Importer > Choisir ce fichier
-- ============================================================

DROP DATABASE IF EXISTS healthstock_db;
CREATE DATABASE healthstock_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE healthstock_db;

-- ── 1. etablissements ────────────────────────────────────────
-- statut : En attente (par defaut) → Approuvee ou Rejetee
CREATE TABLE etablissements (
    id     INT PRIMARY KEY AUTO_INCREMENT,
    nom    VARCHAR(200) NOT NULL,
    type   ENUM('Hopital','Pharmacie') NOT NULL,
    statut ENUM('En attente','Approuvee','Rejetee') NOT NULL DEFAULT 'En attente'
);

-- ── 2. utilisateurs ──────────────────────────────────────────
-- ON DELETE CASCADE : supprimer un etablissement supprime son manager automatiquement
CREATE TABLE utilisateurs (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    login            VARCHAR(100) NOT NULL UNIQUE,
    mdp              VARCHAR(255) NOT NULL,
    role             ENUM('Admin','Fournisseur','Manager') NOT NULL,
    id_etablissement INT DEFAULT 0,
    FOREIGN KEY (id_etablissement) REFERENCES etablissements(id) ON DELETE CASCADE
);

-- ── 3. produits ──────────────────────────────────────────────
CREATE TABLE produits (
    id    INT PRIMARY KEY AUTO_INCREMENT,
    nom   VARCHAR(200) NOT NULL UNIQUE,
    unite VARCHAR(50)  NOT NULL DEFAULT 'unite'
);

-- ── 4. stock (liaison produits ↔ etablissements) ─────────────
-- id_etablissement NULL = stock central du fournisseur
CREATE TABLE stock (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    id_produit       INT NOT NULL,
    id_etablissement INT DEFAULT NULL,
    quantite         INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_produit)       REFERENCES produits(id)       ON DELETE CASCADE,
    FOREIGN KEY (id_etablissement) REFERENCES etablissements(id) ON DELETE CASCADE
);

-- ── 5. demandes (managers → fournisseur) ─────────────────────
CREATE TABLE demandes (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    id_manager   INT NOT NULL,
    id_produit   INT NOT NULL,
    quantite     INT NOT NULL,
    statut       ENUM('En attente','Approuvee','Rejetee') NOT NULL DEFAULT 'En attente',
    raison       VARCHAR(500) DEFAULT NULL,
    date_demande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_manager) REFERENCES utilisateurs(id) ON DELETE CASCADE,
    FOREIGN KEY (id_produit) REFERENCES produits(id)     ON DELETE CASCADE
);

-- ============================================================
-- Donnees de demonstration
-- ============================================================

-- Comptes systeme (admin + fournisseur)
INSERT INTO utilisateurs (login, mdp, role, id_etablissement) VALUES
    ('admin',       'admin123',  'Admin',       0),
    ('fournisseur', 'fourn123',  'Fournisseur', 0);

-- Etablissements approuves
INSERT INTO etablissements (nom, type, statut) VALUES
    ('Hopital Mohammed V',  'Hopital',   'Approuvee'),
    ('Hopital Ibn Sina',    'Hopital',   'Approuvee'),
    ('Pharmacie Centrale',  'Pharmacie', 'Approuvee'),
    ('Pharmacie Al Amal',   'Pharmacie', 'Approuvee');

-- Etablissements en attente (pour tester la validation Admin)
INSERT INTO etablissements (nom, type, statut) VALUES
    ('Clinique Al Shifa',     'Hopital',   'En attente'),
    ('Pharmacie Sante Plus',  'Pharmacie', 'En attente');

-- Managers lies aux etablissements approuves
INSERT INTO utilisateurs (login, mdp, role, id_etablissement) VALUES
    ('manager.moh5',     'pass123', 'Manager', 1),
    ('manager.ibnsina',  'pass123', 'Manager', 2),
    ('manager.centrale', 'pass123', 'Manager', 3),
    ('manager.alamal',   'pass123', 'Manager', 4);

-- Catalogue produits
INSERT INTO produits (nom, unite) VALUES
    ('Paracetamol 500mg',   'Boite'),
    ('Amoxicilline 1g',     'Boite'),
    ('Ibuprofene 400mg',    'Boite'),
    ('Serum Physiologique', 'Flacon'),
    ('Gants Steriles',      'Paire'),
    ('Masques Chirurgicaux','Boite'),
    ('Sparadrap',           'Rouleau'),
    ('Alcool 70',           'Litre'),
    ('Doliprane 1000mg',    'Boite'),
    ('Aspirine 500mg',      'Boite');

-- Stock Central (fournisseur)
INSERT INTO stock (id_produit, id_etablissement, quantite) VALUES
    (1, NULL, 500),
    (2, NULL, 300),
    (3, NULL, 400),
    (4, NULL, 200),
    (5, NULL, 1000),
    (6, NULL, 800),
    (7, NULL, 150),
    (8, NULL, 100),
    (9, NULL, 600),
    (10, NULL, 250);

-- Stock des etablissements (apres livraisons precedentes)
INSERT INTO stock (id_produit, id_etablissement, quantite) VALUES
    (1, 1, 50), (3, 1, 30), (6, 1, 100),
    (1, 2, 40), (4, 2, 20), (5, 2, 80),
    (9, 3, 60), (10, 3, 45),
    (2, 4, 35), (8, 4, 15);

-- Demandes (statuts varies pour la demonstration)
INSERT INTO demandes (id_manager, id_produit, quantite, statut, raison) VALUES
    (3, 2,  50,  'En attente', NULL),
    (4, 6,  100, 'En attente', NULL),
    (5, 9,  30,  'Approuvee',  NULL),
    (6, 1,  20,  'Approuvee',  NULL),
    (3, 5,  200, 'Rejetee',    'Stock insuffisant pour le moment.'),
    (4, 8,  50,  'Rejetee',    'Produit en rupture de stock.');
