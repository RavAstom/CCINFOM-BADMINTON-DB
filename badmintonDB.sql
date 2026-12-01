
-- Creation Script
-- Note: Script was derived from ccinfomdemo.sql

CREATE DATABASE IF NOT EXISTS `badmintonDB`;
USE `badmintonDB`;

-- Drop tables in reverse dependency order
DROP TABLE IF EXISTS `team_partners`;
DROP TABLE IF EXISTS `fees`;
DROP TABLE IF EXISTS `queueing_match`;
DROP TABLE IF EXISTS `player_record`;
DROP TABLE IF EXISTS `team`;
DROP TABLE IF EXISTS `queueing_sessions`;

-- player_record Table Creation
CREATE TABLE `player_record`
(
    `player_id`   INT(10)     NOT NULL,
    `player_name` VARCHAR(45) NOT NULL,
    `skill_level` ENUM("Beginner", "Intermediate", "Advanced") NOT NULL,
    PRIMARY KEY (`player_id`)
);

-- player_record Data Dumping
LOCK TABLES `player_record` WRITE;
INSERT INTO `player_record` (`player_id`, `player_name`, `skill_level`) VALUES 
(0001,'Gustave','Advanced'),
(0002,'Maelle','Intermediate'),
(0003,'Lune','Intermediate'),
(0004,'Sciel','Beginner'),
(0005,'Monoco','Beginner'),
(0006,'Esquie','Advanced'),
(0007,'Verso','Intermediate'),
(0008,'Alicia','Intermediate'),
(0009,'Aline','Beginner'),
(0010,'Renoir','Advanced');
UNLOCK TABLES;

-- queuingsessions Table Creation
CREATE TABLE `queueing_sessions`
(
    `session_id`    INT(10)     NOT NULL,
    `session_date`  DATE        NOT NULL,
    `location_name` VARCHAR(50) NOT NULL,
    `time_in`       TIME        NOT NULL, -- hi update ts to just say time
    `time_out`      TIME        NOT NULL,
    PRIMARY KEY(`session_id`)
);

LOCK TABLES `queueing_sessions` WRITE;
INSERT INTO `queueing_sessions` (`session_id`, `session_date`, `location_name`, `time_in`, `time_out`) VALUES
(0001, '2025-11-28', 'Malate District Public Court', '13:00:00', '19:00:00'),
(0002, '2025-11-28', 'Barangay Hall Court Commonwealth', '12:30:00', '21:00:00'),
(0003, '2025-11-30', 'Rental Court ni Rigby', '09:15:00', '15:00:00'),
(0004, '2025-12-03', '888 Rooftop Bar and Rental Court', '10:00:00', '16:00:00'),
(0005, '2025-12-12', 'Sunset Side Park and Courts', '11:00:00', '15:00:00'),
(0006, '2026-11-28', 'Renaissance Public Court', '13:00:00', '19:00:00'),
(0007, '2026-11-28', 'World View Skies Sports Center', '12:30:00', '21:00:00'),
(0008, '2026-11-30', 'Mall of Asia Arena', '09:15:00', '15:00:00'),
(0009, '2026-12-03', 'Rising Sun Beach Resort', '10:00:00', '16:00:00'),
(0010, '2026-12-15', 'Sunset Side Park and Courts', '11:00:00', '15:00:00');
UNLOCK TABLES;

-- team Table Creation
CREATE TABLE `team`
(
    `team_id`   INT(10)     NOT NULL,
    `team_name` VARCHAR(45) NOT NULL,
    PRIMARY KEY (`team_id`)
);

-- team Data Dumping (and funny ng team name sorry HAHAHAHAH)
LOCK TABLES `team` WRITE;
INSERT INTO `team` (`team_id`, `team_name`) VALUES 
(0001,'Shuttle Warriors'),
(0002,'Lasalle'),
(0003,'Court Kings'),
(0004,'Racket Masters'),
(0005,'Ateneo'),
(0006,'Knights Badminton'),
(0007,'Badminton Society'),
(0008,'Court Crushers'),
(0009,'Smash Squad'),
(0010,'UST'),
(0011,'Racket Scientists'),
(0012,'UP'),
(0013,'Shuttle Dominators'),
(0014,'The Iron Net'),
(0015,'PUP'),
(0016,'Badminators'),
(0017,'Court Commanders'),
(0018,'Love All'),
(0019,'Net Serve'),
(0020,'FEU');
UNLOCK TABLES;

-- queuing_match Table Creation
CREATE TABLE `queueing_match`
(
    `match_id`   INT(10) NOT NULL,
    `session_id` INT(10) NOT NULL, 
    PRIMARY KEY (`match_id`),
    FOREIGN KEY (`session_id`) REFERENCES `queueing_sessions` (`session_id`)
);

-- queuing_match Data Dumping
LOCK TABLES `queueing_match` WRITE;
INSERT INTO `queueing_match` (`match_id`, `session_id`) VALUES 
(0001,0001),(0002,0001),(0003,0001), -- session 1
(0004,0002),(0005,0002),(0006,0002),(0007,0002), -- session 2
(0008,0003),(0009,0003),(0010,0003), -- session 3
(0011,0004),(0012,0004),(0013,0004), -- session 4
(0014,0005),(0015,0005),(0016,0005),(0017,0005), -- session 5
(0018,0006),(0019,0006),(0020,0006), -- session 6
(0021,0007),(0022,0007),(0023,0007),(0024,0007); -- session 7

UNLOCK TABLES;

-- team_partners Table Creation
CREATE TABLE `team_partners`
(
    `team_id`   INT(10) NOT NULL,
    `player_id` INT(10) NOT NULL,
    `match_id`  INT(10) NOT NULL,
    `is_winner` ENUM("Winner", "Loser") NOT NULL,
    PRIMARY KEY (`team_id`,`player_id`, `match_id`),
    FOREIGN KEY (`team_id`)   REFERENCES `team` (`team_id`),
    FOREIGN KEY (`player_id`) REFERENCES `player_record` (`player_id`),
    FOREIGN KEY (`match_id`)  REFERENCES `queueing_match` (`match_id`)
);

-- team_partners Data Dumping
LOCK TABLES `team_partners` WRITE;
INSERT INTO `team_partners` (`team_id`, `player_id`, `match_id`, `is_winner`) VALUES
(0001, 0001, 0001, 'Winner'),(0001, 0006, 0001, 'Winner'),(0002, 0010, 0001, 'Loser'),(0002, 0002, 0001, 'Loser'), -- advanced group - session 1
(0003, 0004, 0002, 'Winner'),(0003, 0005, 0002, 'Winner'),(0004, 0009, 0002, 'Loser'),(0004, 0003, 0002, 'Loser'), -- beginner group - session 1
(0005, 0007, 0003, 'Loser'),(0005, 0008, 0003, 'Loser'),(0006, 0002, 0003, 'Winner'),(0006, 0003, 0003, 'Winner'), -- intermediate group - session 1
    
(0007, 0006, 0002, 'Winner'),(0007, 0007, 0003, 'Winner'),(0008, 0010, 0004, 'Loser'),(0008, 0008, 0004, 'Loser'), -- advanced/intermediate - session 2
(0009, 0002, 0005, 'Loser'),(0009, 0005, 0005, 'Loser'),(0010, 0003, 0005, 'Winner'),(0010, 0009, 0005, 'Winner'), -- intermediate/beginner - session 2
(0011, 0001, 0006, 'Loser'),(0011, 0004, 0006, 'Loser'),(0012, 0006, 0006, 'Winner'),(0012, 0005, 0006, 'Winner'), -- advanced/beginner - session 2
(0013, 0001, 0007, 'Winner'),(0013, 0010, 0007, 'Winner'),(0014, 0006, 0007, 'Loser'),(0014, 0007, 0007, 'Loser'), -- advanced group - session 2

(0015, 0004, 0008, 'Winner'),(0015, 0009, 0008, 'Winner'),(0016, 0005, 0008, 'Loser'),(0016, 0003, 0008, 'Loser'), -- beginner group - session 3
(0017, 0010, 0009, 'Winner'),(0017, 0007, 0009, 'Winner'),(0018, 0006, 0009, 'Loser'),(0018, 0003, 0009, 'Loser'), -- advanced/indermediate group - session 3
(0019, 0007, 0010, 'Loser'),(0019, 0009, 0010, 'Loser'),(0020, 0002, 0010, 'Winner'),(0020, 0004, 0010, 'Winner'); -- intermediate/beginner group - session 3
UNLOCK TABLES;

-- fees Table Creation
CREATE TABLE `fees`
(
    `player_id` INT(10) NOT NULL,
    `session_id` INT(10) NOT NULL,
    `number_of_matches` INT(10) NOT NULL,
    `court_fee` DOUBLE NOT NULL,
    `game_fee` DOUBLE NOT NULL,
    `total_fees` DOUBLE GENERATED ALWAYS AS ((`game_fee` * `number_of_matches`) + `court_fee`) VIRTUAL,
    `payment_mode` ENUM("Cash", "GCash", "Maya", "Bank Transfer") NULL,
    `payment_status` ENUM("Paid", "Unpaid") NOT NULL,
    PRIMARY KEY (`player_id`, `session_id`),
    FOREIGN KEY (`player_id`) REFERENCES `player_record`(`player_id`),
    FOREIGN KEY(`session_id`) REFERENCES `queueing_sessions`(`session_id`)
);

LOCK TABLES `fees` WRITE;
INSERT INTO `fees` (`player_id`, `session_id`, `number_of_matches`, `court_fee`, `game_fee`, `payment_mode`,`payment_status`) VALUES
(0001, 0001, 1, 70.00, 30.00, "GCash", "Paid"),
(0001, 0002, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0002, 0001, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0002, 0002, 1, 70.00, 30.00, "Bank Transfer", "Paid"),
(0002, 0003, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0003, 0001, 2, 70.00, 30.00, "GCash", "Paid"),
(0003, 0002, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0003, 0003, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0004, 0001, 1, 70.00, 30.00, "Maya", "Paid"),
(0004, 0002, 1, 70.00, 30.00, "Maya", "Paid"),
(0004, 0003, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0005, 0001, 1, 70.00, 30.00, "Bank Transfer", "Paid"),
(0005, 0002, 2, 70.00, 30.00, "Cash", "Paid"),
(0005, 0003, 1, 70.00, 30.00, "GCash", "Paid"),
(0006, 0001, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0006, 0002, 3, 70.00, 30.00, "Bank Transfer", "Paid"),
(0006, 0003, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0007, 0001, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0007, 0002, 2, 70.00, 30.00, "Maya", "Paid"),
(0007, 0003, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0008, 0001, 1, 70.00, 30.00, "Maya", "Paid"),
(0008, 0002, 1, 70.00, 30.00, "Maya", "Paid"),
(0009, 0001, 1, 70.00, 30.00, "Bank Transfer", "Paid"),
(0009, 0002, 1, 70.00, 30.00, "Cash", "Paid"),
(0009, 0003, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0010, 0001, 1, 70.00, 30.00, NULL, 'Unpaid'),
(0010, 0002, 2, 70.00, 30.00, NULL, 'Unpaid'),
(0010, 0003, 2, 70.00, 30.00, "GCash", "Paid");
UNLOCK TABLES;
