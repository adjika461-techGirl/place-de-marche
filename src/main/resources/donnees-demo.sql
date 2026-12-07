-- Données de démonstration (comptes fictifs, mots de passe non réels)
INSERT INTO utilisateur (nom, email, mot_de_passe_hache, sel, telephone, role) VALUES
('Awa Diop', 'awa.diop@demo.sn', 'hache-demo', 'sel-demo', '771110001', 'CLIENT'),
('Moussa Fall', 'moussa.fall@demo.sn', 'hache-demo', 'sel-demo', '771110002', 'VENDEUR'),
('Fatou Ndiaye', 'fatou.ndiaye@demo.sn', 'hache-demo', 'sel-demo', '771110003', 'VENDEUR'),
('Admin Marché', 'admin@demo.sn', 'hache-demo', 'sel-demo', NULL, 'ADMIN');

INSERT INTO boutique (utilisateur_id, nom, description, coordonnees_reversement, statut, taux_commission) VALUES
((SELECT id FROM utilisateur WHERE email = 'moussa.fall@demo.sn'), 'Tech Dakar', 'Électronique et accessoires', 'Wave 771110002', 'VALIDEE', 0.0800),
((SELECT id FROM utilisateur WHERE email = 'fatou.ndiaye@demo.sn'), 'Mode Teranga', 'Vêtements et tissus', 'Orange Money 771110003', 'EN_ATTENTE', NULL);

INSERT INTO categorie (nom, parent_id, taux_commission) VALUES
('Électronique', NULL, 0.0800),
('Mode', NULL, NULL);

INSERT INTO categorie (nom, parent_id, taux_commission) VALUES
('Téléphones', (SELECT id FROM (SELECT id FROM categorie WHERE nom = 'Électronique') AS c), NULL),
('Vêtements traditionnels', (SELECT id FROM (SELECT id FROM categorie WHERE nom = 'Mode') AS c), NULL);

INSERT INTO produit (categorie_id, nom, description, marque) VALUES
((SELECT id FROM categorie WHERE nom = 'Téléphones'), 'Smartphone Galaxy A15', 'Écran 6,5 pouces, 128 Go', 'Samsung'),
((SELECT id FROM categorie WHERE nom = 'Électronique'), 'Écouteurs sans fil', 'Bluetooth, autonomie 20 h', 'JBL'),
((SELECT id FROM categorie WHERE nom = 'Vêtements traditionnels'), 'Boubou brodé', 'Bazin riche, taille unique', 'Atelier Teranga');

INSERT INTO offre (produit_id, boutique_id, prix, stock_physique, stock_reserve, seuil_alerte, etat) VALUES
((SELECT id FROM produit WHERE nom = 'Smartphone Galaxy A15'), (SELECT id FROM boutique WHERE nom = 'Tech Dakar'), 95000.00, 20, 0, 5, 'NEUF'),
((SELECT id FROM produit WHERE nom = 'Écouteurs sans fil'), (SELECT id FROM boutique WHERE nom = 'Tech Dakar'), 18000.00, 50, 0, 10, 'NEUF'),
((SELECT id FROM produit WHERE nom = 'Boubou brodé'), (SELECT id FROM boutique WHERE nom = 'Mode Teranga'), 35000.00, 8, 0, 3, 'NEUF');
