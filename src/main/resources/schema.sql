CREATE DATABASE IF NOT EXISTS place_de_marche
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE place_de_marche;

CREATE TABLE IF NOT EXISTS utilisateur (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  mot_de_passe_hache VARCHAR(255) NOT NULL,
  sel VARCHAR(64) NOT NULL,
  telephone VARCHAR(30),
  role ENUM('CLIENT','VENDEUR','ADMIN') NOT NULL DEFAULT 'CLIENT',
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_utilisateur_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS adresse (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  libelle VARCHAR(100),
  rue VARCHAR(200) NOT NULL,
  ville VARCHAR(100) NOT NULL,
  pays VARCHAR(100) NOT NULL,
  par_defaut BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_adresse_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  INDEX idx_adresse_utilisateur (utilisateur_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS boutique (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  nom VARCHAR(150) NOT NULL,
  description TEXT,
  coordonnees_reversement VARCHAR(255),
  statut ENUM('EN_ATTENTE','VALIDEE','SUSPENDUE') NOT NULL DEFAULT 'EN_ATTENTE',
  taux_commission DECIMAL(5,4) NULL,
  CONSTRAINT uq_boutique_utilisateur UNIQUE (utilisateur_id),
  CONSTRAINT uq_boutique_nom UNIQUE (nom),
  CONSTRAINT fk_boutique_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categorie (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  parent_id BIGINT NULL,
  taux_commission DECIMAL(5,4) NULL,
  CONSTRAINT fk_categorie_parent FOREIGN KEY (parent_id) REFERENCES categorie(id),
  INDEX idx_categorie_parent (parent_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  categorie_id BIGINT NOT NULL,
  nom VARCHAR(200) NOT NULL,
  description TEXT,
  marque VARCHAR(100),
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_produit_categorie FOREIGN KEY (categorie_id) REFERENCES categorie(id),
  INDEX idx_produit_categorie (categorie_id),
  INDEX idx_produit_marque (marque),
  FULLTEXT INDEX ft_produit_texte (nom, description)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attribut_produit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  produit_id BIGINT NOT NULL,
  nom VARCHAR(50) NOT NULL,
  valeur VARCHAR(100) NOT NULL,
  CONSTRAINT fk_attribut_produit FOREIGN KEY (produit_id) REFERENCES produit(id),
  INDEX idx_attribut_produit (produit_id),
  INDEX idx_attribut_facette (nom, valeur)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS offre (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  produit_id BIGINT NOT NULL,
  boutique_id BIGINT NOT NULL,
  prix DECIMAL(12,2) NOT NULL,
  stock_physique INT NOT NULL DEFAULT 0,
  stock_reserve INT NOT NULL DEFAULT 0,
  seuil_alerte INT NOT NULL DEFAULT 0,
  etat ENUM('NEUF','OCCASION') NOT NULL DEFAULT 'NEUF',
  active BOOLEAN NOT NULL DEFAULT TRUE,
  version INT NOT NULL DEFAULT 0,
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_offre_produit FOREIGN KEY (produit_id) REFERENCES produit(id),
  CONSTRAINT fk_offre_boutique FOREIGN KEY (boutique_id) REFERENCES boutique(id),
  CONSTRAINT uq_offre_boutique_produit_etat UNIQUE (boutique_id, produit_id, etat),
  CONSTRAINT ck_offre_prix CHECK (prix >= 0),
  CONSTRAINT ck_offre_stock CHECK (stock_physique >= 0 AND stock_reserve >= 0 AND stock_reserve <= stock_physique),
  INDEX idx_offre_produit_active (produit_id, active),
  INDEX idx_offre_prix (prix)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mouvement_stock (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  offre_id BIGINT NOT NULL,
  type_mouvement ENUM('ENTREE','SORTIE','RESERVATION','LIBERATION','AJUSTEMENT') NOT NULL,
  quantite INT NOT NULL,
  date_mouvement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  motif VARCHAR(255),
  CONSTRAINT fk_mouvement_offre FOREIGN KEY (offre_id) REFERENCES offre(id),
  INDEX idx_mouvement_offre_date (offre_id, date_mouvement)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS panier (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  CONSTRAINT uq_panier_utilisateur UNIQUE (utilisateur_id),
  CONSTRAINT fk_panier_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ligne_panier (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  panier_id BIGINT NOT NULL,
  offre_id BIGINT NOT NULL,
  quantite INT NOT NULL,
  CONSTRAINT fk_ligne_panier_panier FOREIGN KEY (panier_id) REFERENCES panier(id),
  CONSTRAINT fk_ligne_panier_offre FOREIGN KEY (offre_id) REFERENCES offre(id),
  CONSTRAINT uq_ligne_panier UNIQUE (panier_id, offre_id),
  CONSTRAINT ck_ligne_panier_quantite CHECK (quantite > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(30) NOT NULL,
  utilisateur_id BIGINT NOT NULL,
  adresse_id BIGINT NOT NULL,
  statut ENUM('EN_ATTENTE','PAYEE','EXPIREE','ANNULEE','LIVREE') NOT NULL DEFAULT 'EN_ATTENTE',
  total DECIMAL(12,2) NOT NULL,
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_commande_numero UNIQUE (numero),
  CONSTRAINT fk_commande_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  CONSTRAINT fk_commande_adresse FOREIGN KEY (adresse_id) REFERENCES adresse(id),
  INDEX idx_commande_utilisateur_date (utilisateur_id, date_creation),
  INDEX idx_commande_statut_date (statut, date_creation)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sous_commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id BIGINT NOT NULL,
  boutique_id BIGINT NOT NULL,
  sous_total DECIMAL(12,2) NOT NULL,
  statut ENUM('EN_ATTENTE','PAYEE','EN_PREPARATION','EXPEDIEE','LIVREE') NOT NULL DEFAULT 'EN_ATTENTE',
  CONSTRAINT fk_sous_commande_commande FOREIGN KEY (commande_id) REFERENCES commande(id),
  CONSTRAINT fk_sous_commande_boutique FOREIGN KEY (boutique_id) REFERENCES boutique(id),
  CONSTRAINT uq_sous_commande UNIQUE (commande_id, boutique_id),
  INDEX idx_sous_commande_boutique_statut (boutique_id, statut)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ligne_commande (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL,
  offre_id BIGINT NOT NULL,
  quantite INT NOT NULL,
  prix_unitaire DECIMAL(12,2) NOT NULL,
  taux_commission DECIMAL(5,4) NOT NULL,
  CONSTRAINT fk_ligne_commande_sous_commande FOREIGN KEY (sous_commande_id) REFERENCES sous_commande(id),
  CONSTRAINT fk_ligne_commande_offre FOREIGN KEY (offre_id) REFERENCES offre(id),
  CONSTRAINT ck_ligne_commande_quantite CHECK (quantite > 0),
  INDEX idx_ligne_commande_sous_commande (sous_commande_id),
  INDEX idx_ligne_commande_offre (offre_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS paiement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id BIGINT NOT NULL,
  id_transaction VARCHAR(100) NOT NULL,
  montant DECIMAL(12,2) NOT NULL,
  statut ENUM('EN_ATTENTE','REUSSI','ECHEC','REMBOURSE') NOT NULL DEFAULT 'EN_ATTENTE',
  date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_paiement_transaction UNIQUE (id_transaction),
  CONSTRAINT fk_paiement_commande FOREIGN KEY (commande_id) REFERENCES commande(id),
  INDEX idx_paiement_commande (commande_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS expedition (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL,
  transporteur VARCHAR(100) NOT NULL,
  numero_suivi VARCHAR(100) NOT NULL,
  date_expedition DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_expedition_sous_commande UNIQUE (sous_commande_id),
  CONSTRAINT fk_expedition_sous_commande FOREIGN KEY (sous_commande_id) REFERENCES sous_commande(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS evenement_suivi (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  expedition_id BIGINT NOT NULL,
  statut ENUM('PREPAREE','EXPEDIEE','EN_TRANSIT','LIVREE','ECHEC') NOT NULL,
  horodatage DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  description VARCHAR(255),
  CONSTRAINT fk_evenement_expedition FOREIGN KEY (expedition_id) REFERENCES expedition(id),
  INDEX idx_evenement_expedition_date (expedition_id, horodatage)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS avis (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  ligne_commande_id BIGINT NOT NULL,
  utilisateur_id BIGINT NOT NULL,
  note TINYINT NOT NULL,
  commentaire TEXT,
  date_avis DATE NOT NULL DEFAULT (CURRENT_DATE),
  CONSTRAINT uq_avis_ligne_commande UNIQUE (ligne_commande_id),
  CONSTRAINT ck_avis_note CHECK (note BETWEEN 1 AND 5),
  CONSTRAINT fk_avis_ligne_commande FOREIGN KEY (ligne_commande_id) REFERENCES ligne_commande(id),
  CONSTRAINT fk_avis_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  INDEX idx_avis_utilisateur (utilisateur_id)
) ENGINE=InnoDB;