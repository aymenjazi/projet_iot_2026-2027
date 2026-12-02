-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : mer. 02 déc. 2026 à 12:17
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `projet_iot`
--

-- --------------------------------------------------------

--
-- Structure de la table `chambre`
--

CREATE TABLE `chambre` (
  `id` int(11) NOT NULL,
  `nom_chambre` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `chambre`
--

INSERT INTO `chambre` (`id`, `nom_chambre`) VALUES
(1, 'chambre_1'),
(2, 'chambre_2'),
(3, 'chambre_3'),
(4, 'chambre_4');

-- --------------------------------------------------------

--
-- Structure de la table `manipulation_chambre`
--

CREATE TABLE `manipulation_chambre` (
  `id` int(11) NOT NULL,
  `ec_auto` bit(1) NOT NULL,
  `allumee` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `id_chambre` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `manipulation_chambre`
--

INSERT INTO `manipulation_chambre` (`id`, `ec_auto`, `allumee`, `created_at`, `id_chambre`) VALUES
(6, b'0', b'1', '2026-11-19 22:58:06.000000', 1),
(7, b'0', b'0', '2026-11-19 22:58:06.000000', 2),
(8, b'0', b'0', '2026-11-19 22:58:06.000000', 3),
(9, b'0', b'0', '2026-11-19 22:58:06.000000', 4),
(10, b'0', b'1', '2026-11-20 19:51:19.000000', 1),
(11, b'0', b'0', '2026-11-20 19:51:19.000000', 2),
(12, b'0', b'0', '2026-11-20 19:51:19.000000', 3),
(13, b'0', b'0', '2026-11-20 19:51:19.000000', 4);

-- --------------------------------------------------------

--
-- Structure de la table `utilisateur`
--

CREATE TABLE `utilisateur` (
  `id` int(11) NOT NULL,
  `email` varchar(30) NOT NULL,
  `nom` varchar(20) NOT NULL,
  `password` varchar(200) NOT NULL,
  `phone` int(11) NOT NULL,
  `prenom` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `chambre`
--
ALTER TABLE `chambre`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `manipulation_chambre`
--
ALTER TABLE `manipulation_chambre`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKq9nw5fm0bm1pky3djxqpiyiuo` (`id_chambre`);

--
-- Index pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `chambre`
--
ALTER TABLE `chambre`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pour la table `manipulation_chambre`
--
ALTER TABLE `manipulation_chambre`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT pour la table `utilisateur`
--
ALTER TABLE `utilisateur`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `manipulation_chambre`
--
ALTER TABLE `manipulation_chambre`
  ADD CONSTRAINT `FKq9nw5fm0bm1pky3djxqpiyiuo` FOREIGN KEY (`id_chambre`) REFERENCES `chambre` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
