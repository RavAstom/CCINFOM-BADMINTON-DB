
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
    `skill_level` ENUM("Beginner", "Intermediate", "Advanced") NOT NULL,
    PRIMARY KEY (`player_id`)
);

-- playerrecord Data Dumping
LOCK TABLES `playerrecord` WRITE;
INSERT INTO `playerrecord` (`player_id`, `player_name`, `skill_level`) VALUES 
('0001','Gustave','Advanced'),
('0002','Maelle','Intermediate'),
('0003','Lune','Intermediate'),
('0004','Sciel','Beginner'),
('0005','Monoco','Beginner'),
('0006','Esquie','Advanced'),
('0007','Verso','Intermediate'),
('0008','Alicia','Intermediate'),
('0009','Aline','Beginner'),
('0010','Renoir','Advanced');
UNLOCK TABLES;

-- queuingsessions Table Creation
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

-- team Table Creation
DROP TABLE IF EXISTS `team`;
CREATE TABLE `team`
(
    `team_id`   INT(10)     NOT NULL,
    `team_name` VARCHAR(45) NOT NULL,
    PRIMARY KEY (`team_id`)
);

-- team Data Dumping (and funny ng team name sorry HAHAHAHAH)
LOCK TABLES `team` WRITE;
INSERT INTO `team` (`team_id`, `team_name`) VALUES 
('0001','Shuttle Warriors'),
('0002','Lasalle'),
('0003','Court Kings'),
('0004','Racket Masters'),
('0005','Ateneo'),
('0006','Knights Badminton'),
('0007','Badminton Society'),
('0008','Court Crushers'),
('0009','Smash Squad'),
('0010','UST');
UNLOCK TABLES;


-- queuing_match Table Creation
DROP TABLE IF EXISTS `queuing_match`;
CREATE TABLE `queuing_match`
(
    `match_id`   INT(10) NOT NULL,
    `session_id` INT(10) NOT NULL, 
    PRIMARY KEY (`match_id`,`session_id`),
    FOREIGN KEY (`session_id`) REFERENCES `queuingsessions` (`session_id`)
);

-- queuing_match Data Dumping
LOCK TABLES `queuing_match` WRITE;
INSERT INTO `queuing_match` (`match_id`, `session_id`) VALUES 
('0001','0001'),('0002','0001'),('0003','0001'), -- session 1
('0004','0002'),('0005','0002'),('0006','0002'),('0007','0002'); -- session 2
UNLOCK TABLES;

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

-- team_partners Data Dumping
LOCK TABLES `team_partners` WRITE;
INSERT INTO `team_partners` (`team_id`, `player_id`, `match_id`, `is_winner`) VALUES
(0001, 0001, 0001, 'Winner'),(0001, 0006, 0001, 'Winner'),(0002, 0010, 0001, 'Loser'),(0002, 0002, 0001, 'Loser'), -- advanced group
(0003, 0004, 0002, 'Winner'),(0003, 0005, 0002, 'Winner'),(0004, 0009, 0002, 'Loser'),(0004, 0003, 0002, 'Loser'), -- beginner group
(0005, 0007, 0003, 'Loser'),(0005, 0008, 0003, 'Loser'),(0006, 0002, 0003, 'Winner'),(0006, 0003, 0003, 'Winner'), -- intermediate group
(0007, 0006, 0002, 'Winner'),(0007, 0007, 0003, 'Winner'),(0008, 0010, 0004, 'Loser'),(0008, 0008, 0004, 'Loser'), -- advanced/intermediate
(0001, 0002, 0005, 'Loser'),(0001, 0005, 0005, 'Loser'),(0002, 0003, 0005, 'Winner'),(0002, 0009, 0005, 'Winner'), -- intermediate/beginner
(0003, 0001, 0006, 'Loser'),(0003, 0004, 0006, 'Loser'),(0004, 0006, 0006, 'Winner'),(0004, 0005, 0006, 'Winner'), -- advanced/beginner
(0005, 0001, 0007, 'Winner'),(0005, 0010, 0007, 'Winner'),(0006, 0006, 0007, 'Loser'),(0006, 0007, 0007, 'Loser'); -- advanced group
UNLOCK TABLES;

-- fees Table Creation
DROP TABLE IF EXISTS `fees`;
CREATE TABLE `fees`
(
    `player_id` INT(10) NOT NULL,
    `session_id` INT(10) NOT NULL,
    `total_fees` GENERATED ALWAYS AS ((`game_fee` * `number_of_matches`) + `court_fee`) STORED, -- im not sure abt this guys sorry ;; 
    `number_of_matches` INT(10) NOT NULL,
    `court_fee` DOUBLE NOT NULL,
    `game_fee` DOUBLE NOT NULL,
    `payment_mode` ENUM("Cash", "GCash", "Maya", "Bank Transfer") NULL,
    `payment_status` ENUM("Paid", "Unpaid") NOT NULL,
    PRIMARY KEY (`player_id`, `session_id`),
    FOREIGN KEY (`player_id`) REFERENCES `player`(`player_id`),
    FOREIGN KEY(`session_id`) REFERENCES `queueingsession`(`session_id`)
);

LOCK TABLES `fees` WRITE;
INSERT INTO `fees` (`player_id`, `session_id`, `number_of_matches`, `court_fee`, `game_fee`, `payment_mode`,`payment_status`) VALUES
(0001, 131, 3, 70.00, 30.00, "GCash", "Paid"),
(0002, 142, 3, 70.00, 30.00, NULL, 'Unpaid'),
(0003, 131, 3, 70.00, 30.00, NULL, 'Unpaid'),
(0004, 156, 2, 70.00, 30.00, "Bank Transfer", "Paid"),
(0005, 142, 3, 70.00, 30.00, NULL, 'Unpaid'),
(0006, 167, 4, 70.00, 30.00, NULL, 'Unpaid'),
(0007, 142, 3, 70.00, 30.00, "Maya", "Paid"),
(0008, 178, 2, 70.00, 30.00, "Maya", "Paid"),
(0009, 178, 2, 70.00, 30.00, "Bank Transfer", "Paid"),
(0010, 142, 3, 70.00, 30.00, "Cash", "Paid");
UNLOCK TABLES;

