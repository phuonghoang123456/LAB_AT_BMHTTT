-- 01_Tao_CSDL.sql — LAB14 (noi dung LAB5_HamBam trong file huong dan LAB5_HuongDan.pdf, muc 1.4)
-- Chay bang tai khoan SA trong SSMS / sqlcmd. Tao database LAB5_HamBam + 3 bang.
USE master;
GO
IF DB_ID(N'LAB5_HamBam') IS NULL CREATE DATABASE LAB5_HamBam;
GO
USE LAB5_HamBam;
GO
IF OBJECT_ID(N'dbo.HashHistory', N'U') IS NULL CREATE TABLE dbo.HashHistory (
    Id BIGINT IDENTITY(1,1) PRIMARY KEY,
    Algorithm VARCHAR(16) NOT NULL,
    InputType VARCHAR(10) NOT NULL,
    FileName NVARCHAR(260) NULL,
    HashValue CHAR(128) NOT NULL,
    CreatedAt DATETIME2(0) NOT NULL CONSTRAINT DF_HashHistory_CreatedAt DEFAULT SYSDATETIME()
);
GO
IF OBJECT_ID(N'dbo.PasswordUsers', N'U') IS NULL CREATE TABLE dbo.PasswordUsers (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(100) NOT NULL UNIQUE,
    PasswordHash VARCHAR(100) NOT NULL,
    CreatedAt DATETIME2(0) NOT NULL CONSTRAINT DF_PasswordUsers_CreatedAt DEFAULT SYSDATETIME()
);
GO
IF OBJECT_ID(N'dbo.CertificateHistory', N'U') IS NULL CREATE TABLE dbo.CertificateHistory (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    SubjectDN NVARCHAR(500) NOT NULL,
    SerialHex VARCHAR(64) NOT NULL,
    Sha256Fingerprint CHAR(64) NOT NULL,
    CreatedAt DATETIME2(0) NOT NULL CONSTRAINT DF_CertificateHistory_CreatedAt DEFAULT SYSDATETIME()
);
GO
SELECT DB_NAME() AS DatabaseName;
GO
