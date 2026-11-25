
-- Creation Script
-- Note: Script was derived from ccinfomdemo.sql

CREATE DATABASE IF NOT EXISTS `badmintonDB`;
USE `badmintonDB`;

-- playerrecord Table Creation

DROP TABLE IF EXISTS `playerrecord`;
CREATE TABLE `playerrecord`
(
    `player_id`   INT(10)     NOT NULL,
    `player_name` VARCHAR(45) NOT NULL,
    `skill_level` VARCHAR(2)  NOT NULL,
    PRIMARY KEY (`player_id`)
);

DROP TABLE IF EXISTS `queuingsessions`;
CREATE TABLE `queuingsessions`
(
    `session_id`    INT(10)     NOT NULL,
    `session_date`  DATE        NOT NULL,
    `location_name` VARCHAR(50) NOT NULL,
    `time_in`       DATETIME    NOT NULL,
    `time_out`      DATETIME    NOT NULL,
    PRIMARY KEY(`session_id`)
);

-- Data Dumping

LOCK TABLES `playerrecord` WRITE;
INSERT INTO `playerrecord` VALUES ('0001','Gustave','A'),('0002','Maelle','A'),('0003','Lune','A'),('0004','Sciel','A'),('0005','Monoco','A'),('0006','Esquie','A'),('0007','Verso','A'),('0008','Alicia','A'),('0009','Aline','A'),('0010','Renoir','A');
UNLOCK TABLES;

-- ROMERO WORK (team record, team_partners record, queuing_match record) irono if tama mga toh HAHAHAH

-- team Table Creation
DROP TABLE IF EXISTS `team`;
CREATE TABLE `team`
(
    `team_id`   INT(10)     NOT NULL,
    `team_name` VARCHAR(45) NOT NULL,
    PRIMARY KEY (`team_id`)
);
DROP TABLE IF EXISTS `queuing_match`;
CREATE TABLE `queuing_match`
(
    `match_id`   INT(10) NOT NULL,
    `session_id` INT(10) NOT NULL, 
    PRIMARY KEY (`match_id`),
    FOREIGN KEY (`session_id`) REFERENCES `queuingsessions` (`session_id`)
);
-- team_partners Table Creation
DROP TABLE IF EXISTS `team_partners`;
CREATE TABLE `team_partners`
(
    `team_id`   INT(10) NOT NULL,
    `player_id` INT(10) NOT NULL,
    `match_id`  INT(10) NOT NULL,
    `is_winner` ENUM("Winner", "Loser") NOT NULL,
    PRIMARY KEY (`team_id`,`player_id`, `match_id`),
    FOREIGN KEY (`team_id`)   REFERENCES `team` (`team_id`),
    FOREIGN KEY (`player_id`) REFERENCES `playerrecord` (`player_id`),
    FOREIGN KEY (`match_id`)  REFERENCES `queuing_match` (`match_id`)
);

-- queuing_match Table Creation


-- END OF ROMERO WORK
