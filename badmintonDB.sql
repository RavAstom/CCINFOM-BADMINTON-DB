
-- Creation Script
-- Note: Script was derived from ccinfomdemo.sql

CREATE DATABASE IF NOT EXISTS `badmintonDB`;
USE `badmintonDB`

-- playerrecord Table Creation

DROP TABLE IF EXISTS `playerrecord`;
CREATE TABLE `playerrecord`
(
    `player_id` VARCHAR(10) NOT NULL,
    `player_name` VARCHAR(45) NOT NULL,
    `skill_level` VARCHAR(2) NOT NULL,
    PRIMARY KEY (`player_id`)
);

-- Data Dumping

LOCK TABLES `playerrecord` WRITE;
INSERT INTO `playerrecord` VALUES ('0001','Gustave','A'),('0002','Maelle','A'),('0003','Lune','A'),('0004','Sciel','A'),('0005','Monoco','A'),('0006','Esquie','A'),('0007','Verso','A'),('0008','Alicia','A'),('0009','Aline','A'),('0010','Renoir','A');
UNLOCK TABLES;