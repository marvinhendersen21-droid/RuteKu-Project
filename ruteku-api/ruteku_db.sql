-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 26 Bulan Mei 2026 pada 15.59
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `ruteku_db`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `admins`
--

CREATE TABLE `admins` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(50) DEFAULT 'admin',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `admins`
--

INSERT INTO `admins` (`id`, `name`, `email`, `password`, `role`, `created_at`) VALUES
(1, 'Admin RuteKu', 'admin@ruteku.com', '$2y$10$O6ppEl767izC3qfrWoTfYuPyt6Ypkp/5anv4YlexIAuntlJxuEHXy', 'super_admin', '2026-05-25 03:02:04');

-- --------------------------------------------------------

--
-- Struktur dari tabel `community_posts`
--

CREATE TABLE `community_posts` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `category` varchar(50) NOT NULL,
  `location` varchar(100) NOT NULL,
  `content` text NOT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `like_count` int(11) DEFAULT 0,
  `comment_count` int(11) DEFAULT 0,
  `share_count` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `community_posts`
--

INSERT INTO `community_posts` (`id`, `user_id`, `category`, `location`, `content`, `image_url`, `like_count`, `comment_count`, `share_count`, `created_at`) VALUES
(1, 2, 'Fasilitas Rusak', 'Stasiun Manggarai', 'Lift di peron 6/7 sedang tidak berfungsi. Antrean eskalator cukup panjang.', NULL, 1, 0, 1, '2026-05-24 16:23:11'),
(2, 2, 'Kepadatan', 'Halte Tosari', 'Antrean TransJakarta cukup ramai, tapi bus datang setiap beberapa menit.', NULL, 1, 0, 1, '2026-05-24 16:23:11'),
(3, 2, 'Info Rute', 'Stasiun Sudirman', 'Akses jalan kaki menuju Halte Tosari cukup lancar sore ini.', NULL, 1, 0, 0, '2026-05-24 16:23:11'),
(4, 2, 'Kepadatan', 'Stasiun Poris', 'Jalan di depan stasiun Poris macet parah, buat kalian yang takut ketinggalan kereta, dateng lebih awal yaaa', 'uploads/community/post_4_1779722794_0.jpg', 1, 0, 0, '2026-05-25 15:26:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `community_post_images`
--

CREATE TABLE `community_post_images` (
  `id` int(11) NOT NULL,
  `post_id` int(11) NOT NULL,
  `image_url` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `community_post_images`
--

INSERT INTO `community_post_images` (`id`, `post_id`, `image_url`, `created_at`) VALUES
(1, 4, 'uploads/community/post_4_1779722794_0.jpg', '2026-05-25 15:26:34');

-- --------------------------------------------------------

--
-- Struktur dari tabel `favorites`
--

CREATE TABLE `favorites` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `origin` varchar(100) NOT NULL,
  `destination` varchar(100) NOT NULL,
  `estimated_time_minute` int(11) DEFAULT 0,
  `transit_count` int(11) DEFAULT 0,
  `transport_summary` varchar(255) DEFAULT NULL,
  `route_json` longtext DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `line_stops`
--

CREATE TABLE `line_stops` (
  `id` int(11) NOT NULL,
  `line_id` int(11) NOT NULL,
  `stop_id` int(11) NOT NULL,
  `stop_order` int(11) NOT NULL,
  `time_to_next_minute` int(11) DEFAULT 0,
  `distance_to_next_meter` int(11) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `line_stops`
--

INSERT INTO `line_stops` (`id`, `line_id`, `stop_id`, `stop_order`, `time_to_next_minute`, `distance_to_next_meter`) VALUES
(1, 1, 1, 1, 35, 24000),
(2, 1, 2, 2, 28, 20000),
(3, 1, 3, 3, 6, 3500),
(4, 1, 4, 4, 8, 4300),
(5, 1, 5, 5, 6, 3000),
(6, 1, 6, 6, 0, 0),
(7, 2, 6, 1, 6, 3000),
(8, 2, 5, 2, 8, 4300),
(9, 2, 4, 3, 6, 3500),
(10, 2, 3, 4, 28, 20000),
(11, 2, 2, 5, 35, 24000),
(12, 2, 1, 6, 0, 0),
(13, 3, 7, 1, 4, 1200),
(14, 3, 8, 2, 6, 2500),
(15, 3, 9, 3, 4, 1800),
(16, 3, 10, 4, 4, 1600),
(17, 3, 11, 5, 3, 900),
(18, 3, 12, 6, 2, 700),
(19, 3, 13, 7, 4, 1500),
(20, 3, 14, 8, 4, 1400),
(21, 3, 15, 9, 6, 2500),
(22, 3, 16, 10, 4, 1000),
(23, 3, 17, 11, 0, 0),
(24, 4, 17, 1, 4, 1000),
(25, 4, 16, 2, 6, 2500),
(26, 4, 15, 3, 4, 1400),
(27, 4, 14, 4, 4, 1500),
(28, 4, 13, 5, 2, 700),
(29, 4, 12, 6, 3, 900),
(30, 4, 11, 7, 4, 1600),
(31, 4, 10, 8, 4, 1800),
(32, 4, 9, 9, 6, 2500),
(33, 4, 8, 10, 4, 1200),
(34, 4, 7, 11, 0, 0);

-- --------------------------------------------------------

--
-- Struktur dari tabel `post_comments`
--

CREATE TABLE `post_comments` (
  `id` int(11) NOT NULL,
  `post_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `comment` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `post_likes`
--

CREATE TABLE `post_likes` (
  `id` int(11) NOT NULL,
  `post_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `post_likes`
--

INSERT INTO `post_likes` (`id`, `post_id`, `user_id`, `created_at`) VALUES
(44, 3, 2, '2026-05-25 16:25:18'),
(45, 2, 2, '2026-05-25 16:25:19'),
(46, 1, 2, '2026-05-25 16:25:20'),
(47, 4, 2, '2026-05-25 16:25:22');

-- --------------------------------------------------------

--
-- Struktur dari tabel `post_shares`
--

CREATE TABLE `post_shares` (
  `id` int(11) NOT NULL,
  `post_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `post_shares`
--

INSERT INTO `post_shares` (`id`, `post_id`, `user_id`, `created_at`) VALUES
(1, 2, 2, '2026-05-24 17:07:12'),
(2, 1, 2, '2026-05-24 17:07:21');

-- --------------------------------------------------------

--
-- Struktur dari tabel `route_points`
--

CREATE TABLE `route_points` (
  `id` int(11) NOT NULL,
  `line_id` int(11) NOT NULL,
  `point_order` int(11) NOT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `route_points`
--

INSERT INTO `route_points` (`id`, `line_id`, `point_order`, `latitude`, `longitude`) VALUES
(1, 1, 1, -6.59441, 106.79057),
(2, 1, 2, -6.5, 106.805),
(3, 1, 3, -6.40559, 106.81728),
(4, 1, 4, -6.3, 106.83),
(5, 1, 5, -6.20976, 106.85025),
(6, 1, 6, -6.20224, 106.82312),
(7, 1, 7, -6.16687, 106.83047),
(8, 1, 8, -6.13762, 106.81478),
(9, 2, 1, -6.13762, 106.81478),
(10, 2, 2, -6.16687, 106.83047),
(11, 2, 3, -6.20224, 106.82312),
(12, 2, 4, -6.20976, 106.85025),
(13, 2, 5, -6.3, 106.83),
(14, 2, 6, -6.40559, 106.81728),
(15, 2, 7, -6.5, 106.805),
(16, 2, 8, -6.59441, 106.79057),
(17, 3, 1, -6.2439, 106.80018),
(18, 3, 2, -6.23884, 106.79857),
(19, 3, 3, -6.22416, 106.80255),
(20, 3, 4, -6.21613, 106.81656),
(21, 3, 5, -6.2048, 106.82272),
(22, 3, 6, -6.1989, 106.82342),
(23, 3, 7, -6.19366, 106.8231),
(24, 3, 8, -6.17562, 106.82715),
(25, 3, 9, -6.16585, 106.82041),
(26, 3, 10, -6.14483, 106.81543),
(27, 3, 11, -6.1372, 106.81485),
(28, 4, 1, -6.1372, 106.81485),
(29, 4, 2, -6.14483, 106.81543),
(30, 4, 3, -6.16585, 106.82041),
(31, 4, 4, -6.17562, 106.82715),
(32, 4, 5, -6.19366, 106.8231),
(33, 4, 6, -6.1989, 106.82342),
(34, 4, 7, -6.2048, 106.82272),
(35, 4, 8, -6.21613, 106.81656),
(36, 4, 9, -6.22416, 106.80255),
(37, 4, 10, -6.23884, 106.79857),
(38, 4, 11, -6.2439, 106.80018);

-- --------------------------------------------------------

--
-- Struktur dari tabel `route_stops`
--

CREATE TABLE `route_stops` (
  `id` int(11) NOT NULL,
  `line_id` int(11) NOT NULL,
  `stop_id` int(11) NOT NULL,
  `stop_order` int(11) NOT NULL,
  `estimated_time_to_next` int(11) DEFAULT 0,
  `distance_to_next` int(11) DEFAULT 0,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `stops`
--

CREATE TABLE `stops` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` enum('stasiun','halte') NOT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `address` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `stops`
--

INSERT INTO `stops` (`id`, `name`, `type`, `latitude`, `longitude`, `address`, `is_active`, `created_at`) VALUES
(1, 'Stasiun Bogor', 'stasiun', -6.59441, 106.79057, 'Jl. Nyi Raja Permas, Bogor', 1, '2026-05-26 11:50:04'),
(2, 'Stasiun Depok', 'stasiun', -6.40559, 106.81728, 'Depok, Jawa Barat', 1, '2026-05-26 11:50:04'),
(3, 'Stasiun Manggarai', 'stasiun', -6.20976, 106.85025, 'Manggarai, Jakarta Selatan', 1, '2026-05-26 11:50:04'),
(4, 'Stasiun Sudirman', 'stasiun', -6.20224, 106.82312, 'Jl. Kendal, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(5, 'Stasiun Juanda', 'stasiun', -6.16687, 106.83047, 'Jl. Ir. H. Juanda, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(6, 'Stasiun Jakarta Kota', 'stasiun', -6.13762, 106.81478, 'Kota Tua, Jakarta Barat', 1, '2026-05-26 11:50:04'),
(7, 'Halte Blok M', 'halte', -6.2439, 106.80018, 'Terminal Blok M, Jakarta Selatan', 1, '2026-05-26 11:50:04'),
(8, 'Halte ASEAN', 'halte', -6.23884, 106.79857, 'Jl. Sisingamangaraja, Jakarta Selatan', 1, '2026-05-26 11:50:04'),
(9, 'Halte Gelora Bung Karno', 'halte', -6.22416, 106.80255, 'Jl. Jenderal Sudirman, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(10, 'Halte Bendungan Hilir', 'halte', -6.21613, 106.81656, 'Jl. Jenderal Sudirman, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(11, 'Halte Dukuh Atas', 'halte', -6.2048, 106.82272, 'Dukuh Atas, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(12, 'Halte Tosari', 'halte', -6.1989, 106.82342, 'Jl. M.H. Thamrin, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(13, 'Halte Bundaran HI', 'halte', -6.19366, 106.8231, 'Bundaran HI, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(14, 'Halte Monas', 'halte', -6.17562, 106.82715, 'Jl. Medan Merdeka Barat, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(15, 'Halte Harmoni', 'halte', -6.16585, 106.82041, 'Harmoni, Jakarta Pusat', 1, '2026-05-26 11:50:04'),
(16, 'Halte Glodok', 'halte', -6.14483, 106.81543, 'Glodok, Jakarta Barat', 1, '2026-05-26 11:50:04'),
(17, 'Halte Kota', 'halte', -6.1372, 106.81485, 'Kota Tua, Jakarta Barat', 1, '2026-05-26 11:50:04');

-- --------------------------------------------------------

--
-- Struktur dari tabel `transfers`
--

CREATE TABLE `transfers` (
  `id` int(11) NOT NULL,
  `from_stop_id` int(11) NOT NULL,
  `to_stop_id` int(11) NOT NULL,
  `transfer_type` enum('walk','same_station','bridge','underpass') DEFAULT 'walk',
  `distance_meter` int(11) DEFAULT 0,
  `walking_time_minute` int(11) DEFAULT 0,
  `instruction` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `transfers`
--

INSERT INTO `transfers` (`id`, `from_stop_id`, `to_stop_id`, `transfer_type`, `distance_meter`, `walking_time_minute`, `instruction`) VALUES
(1, 4, 12, 'walk', 450, 7, 'Keluar dari Stasiun Sudirman, berjalan menuju Halte Tosari melalui akses pedestrian di kawasan Dukuh Atas.'),
(2, 12, 4, 'walk', 450, 7, 'Keluar dari Halte Tosari, berjalan menuju Stasiun Sudirman melalui akses pedestrian di kawasan Dukuh Atas.');

-- --------------------------------------------------------

--
-- Struktur dari tabel `transit_lines`
--

CREATE TABLE `transit_lines` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `transport_type` enum('KRL','TransJakarta','MRT','LRT') NOT NULL,
  `direction` varchar(100) DEFAULT NULL,
  `color` varchar(20) DEFAULT '#3B82F6',
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `transit_lines`
--

INSERT INTO `transit_lines` (`id`, `name`, `transport_type`, `direction`, `color`, `is_active`, `created_at`) VALUES
(1, 'KRL Bogor Line arah Jakarta Kota', 'KRL', 'Jakarta Kota', '#2563EB', 1, '2026-05-26 11:50:04'),
(2, 'KRL Bogor Line arah Bogor', 'KRL', 'Bogor', '#2563EB', 1, '2026-05-26 11:50:04'),
(3, 'TransJakarta Koridor 1 arah Kota', 'TransJakarta', 'Kota', '#DC2626', 1, '2026-05-26 11:50:04'),
(4, 'TransJakarta Koridor 1 arah Blok M', 'TransJakarta', 'Blok M', '#DC2626', 1, '2026-05-26 11:50:04');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `profile_photo` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id`, `full_name`, `username`, `email`, `phone`, `location`, `password`, `profile_photo`, `created_at`) VALUES
(1, 'User RuteKu', 'ruteku_user', 'user@example.com', '+6281234567890', 'Jakarta, ID', '12345678', NULL, '2026-05-24 13:08:48'),
(2, 'Marvin H', 'Hndersnn', 'marvinhendersen21@gmail.com', '08976774932', 'Kota Tangerang, Banten', '$2y$10$UtcGURvSDSZtjKX2y1Pmle.3415FenY8EgJv.ZwVj8/SXJXtafsyS', NULL, '2026-05-24 14:50:27');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `admins`
--
ALTER TABLE `admins`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indeks untuk tabel `community_posts`
--
ALTER TABLE `community_posts`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indeks untuk tabel `community_post_images`
--
ALTER TABLE `community_post_images`
  ADD PRIMARY KEY (`id`),
  ADD KEY `post_id` (`post_id`);

--
-- Indeks untuk tabel `favorites`
--
ALTER TABLE `favorites`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indeks untuk tabel `line_stops`
--
ALTER TABLE `line_stops`
  ADD PRIMARY KEY (`id`),
  ADD KEY `line_id` (`line_id`),
  ADD KEY `stop_id` (`stop_id`);

--
-- Indeks untuk tabel `post_comments`
--
ALTER TABLE `post_comments`
  ADD PRIMARY KEY (`id`),
  ADD KEY `post_id` (`post_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indeks untuk tabel `post_likes`
--
ALTER TABLE `post_likes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_post_like` (`post_id`,`user_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indeks untuk tabel `post_shares`
--
ALTER TABLE `post_shares`
  ADD PRIMARY KEY (`id`),
  ADD KEY `post_id` (`post_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indeks untuk tabel `route_points`
--
ALTER TABLE `route_points`
  ADD PRIMARY KEY (`id`),
  ADD KEY `line_id` (`line_id`);

--
-- Indeks untuk tabel `route_stops`
--
ALTER TABLE `route_stops`
  ADD PRIMARY KEY (`id`),
  ADD KEY `line_id` (`line_id`),
  ADD KEY `stop_id` (`stop_id`);

--
-- Indeks untuk tabel `stops`
--
ALTER TABLE `stops`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `transfers`
--
ALTER TABLE `transfers`
  ADD PRIMARY KEY (`id`),
  ADD KEY `from_stop_id` (`from_stop_id`),
  ADD KEY `to_stop_id` (`to_stop_id`);

--
-- Indeks untuk tabel `transit_lines`
--
ALTER TABLE `transit_lines`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `admins`
--
ALTER TABLE `admins`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `community_posts`
--
ALTER TABLE `community_posts`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `community_post_images`
--
ALTER TABLE `community_post_images`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `favorites`
--
ALTER TABLE `favorites`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `line_stops`
--
ALTER TABLE `line_stops`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=35;

--
-- AUTO_INCREMENT untuk tabel `post_comments`
--
ALTER TABLE `post_comments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `post_likes`
--
ALTER TABLE `post_likes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=48;

--
-- AUTO_INCREMENT untuk tabel `post_shares`
--
ALTER TABLE `post_shares`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `route_points`
--
ALTER TABLE `route_points`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=39;

--
-- AUTO_INCREMENT untuk tabel `route_stops`
--
ALTER TABLE `route_stops`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT untuk tabel `stops`
--
ALTER TABLE `stops`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT untuk tabel `transfers`
--
ALTER TABLE `transfers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `transit_lines`
--
ALTER TABLE `transit_lines`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `community_posts`
--
ALTER TABLE `community_posts`
  ADD CONSTRAINT `community_posts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `community_post_images`
--
ALTER TABLE `community_post_images`
  ADD CONSTRAINT `community_post_images_ibfk_1` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `favorites`
--
ALTER TABLE `favorites`
  ADD CONSTRAINT `favorites_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `line_stops`
--
ALTER TABLE `line_stops`
  ADD CONSTRAINT `line_stops_ibfk_1` FOREIGN KEY (`line_id`) REFERENCES `transit_lines` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `line_stops_ibfk_2` FOREIGN KEY (`stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `post_comments`
--
ALTER TABLE `post_comments`
  ADD CONSTRAINT `post_comments_ibfk_1` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `post_comments_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `post_likes`
--
ALTER TABLE `post_likes`
  ADD CONSTRAINT `post_likes_ibfk_1` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `post_likes_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `post_shares`
--
ALTER TABLE `post_shares`
  ADD CONSTRAINT `post_shares_ibfk_1` FOREIGN KEY (`post_id`) REFERENCES `community_posts` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `post_shares_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `route_points`
--
ALTER TABLE `route_points`
  ADD CONSTRAINT `route_points_ibfk_1` FOREIGN KEY (`line_id`) REFERENCES `transit_lines` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `route_stops`
--
ALTER TABLE `route_stops`
  ADD CONSTRAINT `route_stops_ibfk_1` FOREIGN KEY (`line_id`) REFERENCES `transit_lines` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `route_stops_ibfk_2` FOREIGN KEY (`stop_id`) REFERENCES `stops` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `transfers`
--
ALTER TABLE `transfers`
  ADD CONSTRAINT `transfers_ibfk_1` FOREIGN KEY (`from_stop_id`) REFERENCES `stops` (`id`),
  ADD CONSTRAINT `transfers_ibfk_2` FOREIGN KEY (`to_stop_id`) REFERENCES `stops` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
