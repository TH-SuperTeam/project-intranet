SET NAMES utf8mb4;

-- Skolor
INSERT INTO schools (id, name) VALUES
(1, 'TH'),
(2, 'VH');

-- Program
INSERT INTO programs (id, name, school_id, is_active) VALUES
(1, 'Fullstackutveckling', 1, 1),
(2, 'Distributionselektriker', 1, 1),
(3, 'Tandsköterska', 2, 1);

-- Klasser
INSERT INTO classes (id, name, start_date, end_date, program_id, is_active) VALUES
(1, 'FU26', '2026-08-17', '2027-06-11', 1, 1),
(2, 'FU25', '2025-08-18', '2026-06-12', 1, 0),
(3, 'DE26', '2026-08-17', '2027-06-11', 2, 1),
(4, 'DE25', '2025-08-18', '2026-06-12', 2, 0),
(5, 'TS26', '2026-08-17', '2027-06-11', 3, 1),
(6, 'TS25', '2025-08-18', '2026-06-12', 3, 0);

-- Klassrum
INSERT INTO classrooms (id, name) VALUES
(1, 'Elsalen'),
(2, 'Fullstacksalen'),
(3, 'Tandsalen');

-- Användare (alla har lösenordet Demo-losenord-123)
SET @pw = '$2a$10$ltBK2fw3Ssc6iUcNJb9EBOP0cw6GbO0hLh2htlVhZUadhi/rU5hZa';

INSERT INTO users (id, first_name, last_name, email, password_hash, user_type, access_role, bio, status, program_id, class_id) VALUES
(1,  'Sofia',  'Lindberg',  'admin@example.com',      @pw, 'TEACHER', 'ADMIN', 'Administratör och lärare på Teknikhögskolan.', 'ACTIVE', 1, NULL),
(2,  'Erik',   'Nilsson',   'larare@example.com',     @pw, 'TEACHER', 'USER',  'Lärare i elkraft.',                           'ACTIVE', 2, NULL),
(3,  'Maja',   'Johansson', 'student.th@example.com', @pw, 'STUDENT', 'USER',  'Nyfiken på webbutveckling.',                  'ACTIVE', 1, 1),
(4,  'Oskar',  'Berg',      'student.vh@example.com', @pw, 'STUDENT', 'USER',  NULL,                                          'ACTIVE', 3, 5),
(5,  'Linnea', 'Holm',      'linnea.holm@example.com',     @pw, 'STUDENT', 'USER', NULL, 'ACTIVE',    1, 1),
(6,  'Hugo',   'Ekström',   'hugo.ekstrom@example.com',    @pw, 'STUDENT', 'USER', NULL, 'ACTIVE',    1, 1),
(7,  'Alice',  'Sandberg',  'alice.sandberg@example.com',  @pw, 'STUDENT', 'USER', NULL, 'GRADUATED', 1, 2),
(8,  'Viktor', 'Lund',      'viktor.lund@example.com',     @pw, 'STUDENT', 'USER', NULL, 'ACTIVE',    2, 3),
(9,  'Ida',    'Forsberg',  'ida.forsberg@example.com',    @pw, 'STUDENT', 'USER', NULL, 'ACTIVE',    2, 3),
(10, 'Noah',   'Strand',    'noah.strand@example.com',     @pw, 'STUDENT', 'USER', NULL, 'GRADUATED', 2, 4),
(11, 'Elsa',   'Wallin',    'elsa.wallin@example.com',     @pw, 'STUDENT', 'USER', NULL, 'ACTIVE',    3, 5),
(12, 'Leo',    'Axelsson',  'leo.axelsson@example.com',    @pw, 'STUDENT', 'USER', NULL, 'ON_LEAVE',  3, 5),
(13, 'Freja',  'Dahl',      'freja.dahl@example.com',      @pw, 'STUDENT', 'USER', NULL, 'GRADUATED', 3, 6),
(14, 'Melvin', 'Öberg',     'melvin.oberg@example.com',    @pw, 'STUDENT', 'USER', NULL, 'WITHDRAWN', 1, 1);

-- Nyheter (skrivna av admin, id 1)
INSERT INTO news (id, title, content, user_id, is_published, created_at, updated_at) VALUES
(1, 'Välkommen till terminen',
 'Nu är vi igång! Här på intranätet hittar du schema, nyheter och kontaktuppgifter till klasskamrater och lärare. Hör av dig om något känns oklart, så hjälper vi dig.',
 1, 1, DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 14 DAY)),
(2, 'Nya Tandsalen öppnar',
 'Tandsalen är nu färdig och tas i bruk på måndag. Där finns arbetsplatser med riktig utrustning, så att eleverna kan träna på det de möter i yrket.',
 1, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY)),
(3, 'Lärarmöte på torsdag',
 'Vi samlas på torsdag klockan 15 för att gå igenom terminsplaneringen. Ta gärna med dina frågor om scheman och lokaler.',
 1, 1, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),
(4, 'Studiebesök hos lokala företag',
 'Under månaden gör vi studiebesök hos några företag i Lund. Anmäl dig hos din lärare senast i slutet av veckan, eftersom platserna är begränsade.',
 1, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 'Schemaändring i Fullstacksalen',
 'På grund av ett tekniskt underhåll flyttas några lektioner i Fullstacksalen denna vecka. Kolla schemat för uppdaterade tider och salar.',
 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- Målgrupper
INSERT INTO news_target_audiences (news_id, target_audience) VALUES
(1, 'STUDENT'),
(1, 'TEACHER'),
(2, 'PUBLIC_DASHBOARD'),
(3, 'TEACHER'),
(4, 'STUDENT'),
(5, 'STUDENT'),
(5, 'PUBLIC_DASHBOARD');

-- Veckoschema (1 = måndag). Giltigt runt dagens datum, så att demot alltid fungerar.
INSERT INTO weekly_schedule (id, class_id, classroom_id, weekday, start_time, end_time, valid_from, valid_until) VALUES
(1, 1, 2, 1, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(2, 1, 2, 3, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(3, 1, 2, 5, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(4, 3, 1, 1, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(5, 3, 1, 2, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(6, 3, 1, 4, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(7, 5, 3, 2, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(8, 5, 3, 3, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY)),
(9, 5, 3, 5, '09:00:00', '12:00:00', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 150 DAY));

-- Avvikelser, giltiga i 7 dagar från idag (träffar varje veckodag en gång)
INSERT INTO schedule_overrides (id, weekly_schedule_id, override_type, classroom_id, start_time, end_time, valid_from, valid_until, note) VALUES
(1, 4, 'CANCEL',   NULL, NULL,       NULL,       CURDATE(), DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'Läraren är sjuk, lektionen är inställd.'),
(2, 7, 'MODIFY',   NULL, '10:00:00', '13:00:00', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'Lektionen börjar en timme senare.'),
(3, 2, 'ADD_ROOM', 1,    NULL,       NULL,       CURDATE(), DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'Extra sal på grund av gruppövning.');