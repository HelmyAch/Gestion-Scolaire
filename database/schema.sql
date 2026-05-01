

CREATE TABLE `emploi_du_temps` (
                                   `id` int(11) NOT NULL,
                                   `groupe_id` int(11) DEFAULT NULL,
                                   `matiere_id` int(11) DEFAULT NULL,
                                   `enseignant_id` int(11) DEFAULT NULL,
                                   `jour` enum('LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI') DEFAULT NULL,
                                   `heure_debut` time DEFAULT NULL,
                                   `heure_fin` time DEFAULT NULL,
                                   `salle` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;



INSERT INTO `emploi_du_temps` (`id`, `groupe_id`, `matiere_id`, `enseignant_id`, `jour`, `heure_debut`, `heure_fin`, `salle`) VALUES
                                                                                                                                  (24, 6, 6, 6, 'LUNDI', '08:30:00', '10:00:00', 'A1'),
                                                                                                                                  (25, 6, 10, 5, 'MARDI', '10:15:00', '12:00:00', 'A1'),


CREATE TABLE `enseignants` (
                               `id` int(11) NOT NULL,
                               `nom` varchar(50) NOT NULL,
                               `prenom` varchar(50) NOT NULL,
                               `specialite` varchar(100) DEFAULT NULL,
                               `email` varchar(100) DEFAULT NULL,
                               `telephone` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


INSERT INTO `enseignants` (`id`, `nom`, `prenom`, `specialite`, `email`, `telephone`) VALUES
                                                                                          (5, 'Achour', 'Helmi', 'Programmation', 'helmi.achour@gmail.com', '55123456'),
                                                                                          (6, 'Ben Ali', 'Sarra', 'Algorithmique', 'sarra.benali@gmail.com', '55234567'),
                                                                                          (7, 'Trabelsi', 'Omar', 'Base de données', 'omar.trabelsi@gmail.com', '55345678'),
                                                                                          (8, 'Masmoudi', 'Nour', 'Réseaux', 'nour.masmoudi@gmail.com', '55456789');



CREATE TABLE `etudiants` (
                             `id` int(11) NOT NULL,
                             `nom` varchar(50) NOT NULL,
                             `prenom` varchar(50) NOT NULL,
                             `date_naissance` date DEFAULT NULL,
                             `email` varchar(100) DEFAULT NULL,
                             `telephone` varchar(20) DEFAULT NULL,
                             `groupe_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


INSERT INTO `etudiants` (`id`, `nom`, `prenom`, `date_naissance`, `email`, `telephone`, `groupe_id`) VALUES
                                                                                                         (8, 'Achour', 'Helmi', '2001-05-10', 'helmi@gmail.com', '55555555', 1),
                                                                                                         (9, 'Ben Ali', 'Sarra', '2002-02-12', 'sarra@gmail.com', '55666666', 2),
                                                                                                         (10, 'Trabelsi', 'Omar', '2000-09-23', 'omar@gmail.com', '55777777', 2),
                                                                                                         (11, 'Mejri', 'Skander', '2001-12-01', 'skander@gmail.com', '55888888', 1),
                                                                                                         (12, 'Karim', 'Slimen', '2003-06-06', 'karim@gmail.com', '55999999', 3),
                                                                                                         (13, 'Achour', 'Helmi', '2001-05-10', 'helmi@gmail.com', '55555555', 1),
                                                                                                         (14, 'Ben Ali', 'Sarra', '2002-02-12', 'sarra@gmail.com', '55666666', 2),
                                                                                                         (15, 'Trabelsi', 'Omar', '2000-09-23', 'omar@gmail.com', '55777777', 2),
                                                                                                         (16, 'Mejri', 'Skander', '2001-12-01', 'skander@gmail.com', '55888888', 1),
                                                                                                         (17, 'Karim', 'Slimen', '2003-06-06', 'karim@gmail.com', '55999999', 3);


CREATE TABLE `groupes` (
                           `id` int(11) NOT NULL,
                           `nom` varchar(50) NOT NULL,
                           `effectif_max` int(11) DEFAULT NULL,
                           `niveau` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;



INSERT INTO `groupes` (`id`, `nom`, `effectif_max`, `niveau`) VALUES
                                                                  (6, 'G1-INFO', 30, 'L1 INFO'),
                                                                  (7, 'G2-INFO', 28, 'L2 INFO'),
                                                                  (8, 'M1-INFO', 25, 'M1 INFO'),
                                                                  (9, 'M2-INFO', 22, 'M2 INFO');



CREATE TABLE `matieres` (
                            `id` int(11) NOT NULL,
                            `nom` varchar(100) NOT NULL,
                            `coefficient` int(11) DEFAULT 1,
                            `volume_horaire` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;



INSERT INTO `matieres` (`id`, `nom`, `coefficient`, `volume_horaire`) VALUES
                                                                          (6, 'Algorithmique', 2, 30),
                                                                          (7, 'Algorithmique', 2, 30),
                                                                          (9, 'Algorithmique', 2, 30),
                                                                          (10, 'Programmation Java', 3, 45),
                                                                          (11, 'Base de données', 2, 40),
                                                                          (12, 'Réseaux', 2, 35),
                                                                          (13, 'Systèmes d’exploitation', 2, 40),
                                                                          (14, 'Algorithmique', 2, 30),
                                                                          (15, 'Programmation Java', 3, 45),
                                                                          (16, 'Base de données', 2, 40),
                                                                          (17, 'Réseaux', 2, 35),
                                                                          (18, 'Systèmes d’exploitation', 2, 40);



ALTER TABLE `emploi_du_temps`
    ADD PRIMARY KEY (`id`),
  ADD KEY `groupe_id` (`groupe_id`),
  ADD KEY `matiere_id` (`matiere_id`),
  ADD KEY `enseignant_id` (`enseignant_id`);


ALTER TABLE `enseignants`
    ADD PRIMARY KEY (`id`);


ALTER TABLE `etudiants`
    ADD PRIMARY KEY (`id`);


ALTER TABLE `groupes`
    ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_groupes_nom` (`nom`);


ALTER TABLE `matieres`
    ADD PRIMARY KEY (`id`);


ALTER TABLE `emploi_du_temps`
    MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=28;


ALTER TABLE `enseignants`
    MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;


ALTER TABLE `etudiants`
    MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

ALTER TABLE `groupes`
    MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;


ALTER TABLE `matieres`
    MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;


ALTER TABLE `emploi_du_temps`
    ADD CONSTRAINT `emploi_du_temps_ibfk_1` FOREIGN KEY (`groupe_id`) REFERENCES `groupes` (`id`),
  ADD CONSTRAINT `emploi_du_temps_ibfk_2` FOREIGN KEY (`matiere_id`) REFERENCES `matieres` (`id`),
  ADD CONSTRAINT `emploi_du_temps_ibfk_3` FOREIGN KEY (`enseignant_id`) REFERENCES `enseignants` (`id`);
COMMIT;

