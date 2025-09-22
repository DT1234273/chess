-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Aug 24, 2024 at 09:54 AM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `chess`
--

-- --------------------------------------------------------

--
-- Table structure for table `admin`
--

CREATE TABLE `admin` (
  `username` varchar(50) NOT NULL,
  `password` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `admin`
--

INSERT INTO `admin` (`username`, `password`) VALUES
('b4', '2605');

-- --------------------------------------------------------

--
-- Table structure for table `move`
--

CREATE TABLE `move` (
  `move_number` int(10) NOT NULL,
  `to_col` int(20) NOT NULL,
  `to_row` int(20) NOT NULL,
  `piece_type` varchar(30) NOT NULL,
  `color` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `move`
--

INSERT INTO `move` (`move_number`, `to_col`, `to_row`, `piece_type`, `color`) VALUES
(1, 4, 4, 'pawn', 'White'),
(2, 4, 3, 'pawn', 'Black'),
(3, 2, 4, 'bishop', 'White'),
(4, 2, 3, 'bishop', 'Black'),
(5, 5, 5, 'knight', 'White'),
(6, 5, 2, 'knight', 'Black'),
(7, 6, 7, 'king', 'White'),
(8, 4, 4, 'knight', 'Black'),
(9, 5, 1, 'bishop', 'White'),
(10, 2, 5, 'knight', 'Black'),
(1, 4, 4, 'pawn', 'White'),
(2, 4, 3, 'pawn', 'Black'),
(3, 7, 3, 'queen', 'White'),
(4, 5, 2, 'pawn', 'Black'),
(1, 4, 4, 'pawn', 'White'),
(2, 4, 3, 'pawn', 'Black'),
(3, 2, 4, 'bishop', 'White');

-- --------------------------------------------------------

--
-- Table structure for table `player`
--

CREATE TABLE `player` (
  `id` int(20) NOT NULL,
  `name` varchar(50) NOT NULL,
  `rating` int(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `player`
--

INSERT INTO `player` (`id`, `name`, `rating`) VALUES
(1, '1', 2),
(2, '3', 4),
(3, 'Dharamveer', 1200),
(4, 'dhruv', 1100),
(5, 'manish', 900),
(6, 'rudhra', 800),
(7, 'abc', 700),
(18, 'a', 100),
(19, 'b', 1100),
(20, 'c', 1200),
(21, 'e', 1200),
(22, 'f', 1100);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `player`
--
ALTER TABLE `player`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `player`
--
ALTER TABLE `player`
  MODIFY `id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
