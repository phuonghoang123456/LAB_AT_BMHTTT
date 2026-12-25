-- 03_Kiem_Tra.sql — LAB14 (cuoi file huong dan LAB5_HuongDan.pdf, Phan 3)
-- Chay sau khi thuc hanh de xem du lieu 3 bang.
USE LAB5_HamBam;
GO
SELECT TOP (20) Id, Algorithm, InputType, FileName, HashValue, CreatedAt FROM dbo.HashHistory ORDER BY Id DESC;
SELECT TOP (20) Username, PasswordHash, CreatedAt FROM dbo.PasswordUsers ORDER BY Id DESC;
SELECT TOP (20) SubjectDN, SerialHex, Sha256Fingerprint, CreatedAt FROM dbo.CertificateHistory ORDER BY Id DESC;
GO
