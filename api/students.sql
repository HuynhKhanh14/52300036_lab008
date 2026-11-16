-- Script khởi tạo cơ sở dữ liệu và bảng students cho Lab 08
-- Giảng viên biên soạn: Mai Văn Mạnh - ĐH Tôn Đức Thắng

CREATE DATABASE IF NOT EXISTS `students` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `students`;

DROP TABLE IF EXISTS `students`;

CREATE TABLE `students` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `phone` VARCHAR(20) NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Thêm dữ liệu mẫu tương tự như hình chụp trong đề bài Lab 08
INSERT INTO `students` (`name`, `email`, `phone`) VALUES
('Student 1', 'student1@gmail.com', '18001001'),
('Student 2', 'student2@gmail.com', '18001002'),
('Student 3', 'student3@gmail.com', '18001003'),
('Student 4', 'student4@gmail.com', '18001004'),
('Student 5', 'student5@gmail.com', '18001005'),
('Student 6', 'student6@gmail.com', '18001006'),
('Student 7', 'student7@gmail.com', '18001007');
