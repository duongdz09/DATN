-- ==========================================
-- V4__add_ai_model_poses.sql
-- Create table for AI Model Poses and seed default data
-- ==========================================

CREATE TABLE ai_model_poses (
    id BIGINT IDENTITY(1,1) NOT NULL,
    ten_model NVARCHAR(100) NOT NULL,
    duong_dan_anh NVARCHAR(500) NOT NULL,
    danh_muc NVARCHAR(50) NOT NULL, -- LOW_TOP, HIGH_HEELS, SANDALS, PLATFORM_SANDALS
    gioi_tinh NVARCHAR(20) NOT NULL, -- MALE, FEMALE, UNISEX
    trang_thai BIT DEFAULT 1 NOT NULL,
    PRIMARY KEY (id)
);

-- Seed actual local low-top model poses
INSERT INTO ai_model_poses (ten_model, duong_dan_anh, danh_muc, gioi_tinh, trang_thai)
VALUES 
(N'Model Low-top 01', '/uploads/images/models_pose/low-top_shoes/10f6d89416464212a798d1ae3e06c6bf.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 02', '/uploads/images/models_pose/low-top_shoes/14d21ebc8a76479298e82548bd7baf2f.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 03', '/uploads/images/models_pose/low-top_shoes/17ef96b0965c419bbbdddb9adf4d899d.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 04', '/uploads/images/models_pose/low-top_shoes/204d2d272ab245eaba598706783a3bd5.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 05', '/uploads/images/models_pose/low-top_shoes/25a1a5a81ea443a4b0d3ce9cc6ece852.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 06', '/uploads/images/models_pose/low-top_shoes/3d2b07c37619497090416046de028233.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 07', '/uploads/images/models_pose/low-top_shoes/43b0e313d3d84bd4b889d1a2e85c263b.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 08', '/uploads/images/models_pose/low-top_shoes/5845e781fd0549978222a4bf47a21261.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 09', '/uploads/images/models_pose/low-top_shoes/7d5c164e27f047bbaa68ad4a746a4677.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 10', '/uploads/images/models_pose/low-top_shoes/8687732ab0a549d8aa3065e8d7f2dd67.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 11', '/uploads/images/models_pose/low-top_shoes/a5d1fcd0e2374b239bc9903f9c45c859.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 12', '/uploads/images/models_pose/low-top_shoes/ad8415419a5f46ea989e2aaacf5c4b38.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 13', '/uploads/images/models_pose/low-top_shoes/b599e76933d94c5c8bf3888d9c0cce52.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 14', '/uploads/images/models_pose/low-top_shoes/b930c57f83de4885a8286ee3ac7710dc.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 15', '/uploads/images/models_pose/low-top_shoes/bc1a32ea1c3a4ba8884be6da2350f720.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 16', '/uploads/images/models_pose/low-top_shoes/c6b4d31339684278837eb29136f00ee8.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 17', '/uploads/images/models_pose/low-top_shoes/ca95ad5fd6e34866a8412d75d0ad5310.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 18', '/uploads/images/models_pose/low-top_shoes/d5b1f02bc3aa426c8383ab3f44dc236f.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 19', '/uploads/images/models_pose/low-top_shoes/e683ec95e135419c8f0e86ed158744ea.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 20', '/uploads/images/models_pose/low-top_shoes/eab8f828e9d44fe499dde628643f1c3c.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 21', '/uploads/images/models_pose/low-top_shoes/f0e245a5cf6840aea7c588a576d5de4d.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 22', '/uploads/images/models_pose/low-top_shoes/f4aa424ba48346f0b4628d18f0cadf98.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 23', '/uploads/images/models_pose/low-top_shoes/f92a407d8d2b4f14847eb05b0e98e799.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 24', '/uploads/images/models_pose/low-top_shoes/fb2087e46fd34d3ca7abdbdc3cded72c.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Model Low-top 25', '/uploads/images/models_pose/low-top_shoes/fd5a52f3b3e24d9d91336e1585642ebc.avif', 'LOW_TOP', 'UNISEX', 1);
