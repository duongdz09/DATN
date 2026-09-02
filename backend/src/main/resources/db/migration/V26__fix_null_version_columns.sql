-- V26: Fix NULL version and phien_ban columns across tables

-- 1. Fix voucher version column
UPDATE [dbo].[voucher]
SET [version] = 0
WHERE [version] IS NULL;

-- 2. Fix san_pham_chi_tiet phien_ban column
UPDATE [dbo].[san_pham_chi_tiet]
SET [phien_ban] = 0
WHERE [phien_ban] IS NULL;

-- 3. Fix san_pham phien_ban column
UPDATE [dbo].[san_pham]
SET [phien_ban] = 0
WHERE [phien_ban] IS NULL;

-- 4. Fix nguoi_dung phien_ban column
UPDATE [dbo].[nguoi_dung]
SET [phien_ban] = 0
WHERE [phien_ban] IS NULL;

-- 5. Fix dot_giam_gia phien_ban column
UPDATE [dbo].[dot_giam_gia]
SET [phien_ban] = 0
WHERE [phien_ban] IS NULL;
