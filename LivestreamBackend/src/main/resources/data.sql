-- Demo data for local development and customer demos.
-- Runs on every start (spring.sql.init.mode=always). INSERT IGNORE skips rows that
-- already exist, so the app can be restarted without errors. Tests do NOT use this file.
--
-- Logins:
--   admin@folkemoedet.dk / admin123   (ADMIN)
--   kunde@folkemoedet.dk / test1234   (USER)
--
-- Videos point to free public test videos (Google sample bucket) until a real
-- video service (Bunny/Mux) is chosen. Video 9 has no file yet ("kommer snart").

-- ---------- Accounts (passwords are BCrypt hashes) ----------
INSERT IGNORE INTO users (id, email, name, password_hash, role, created_at) VALUES
(1, 'admin@folkemoedet.dk', 'Admin', '$2a$10$uG5fk/xZSu.q1qkhPJwl8ePBvsBnnNBx3DRj6QFfAl/Yr./1t9BIa', 'ADMIN', NOW()),
(2, 'kunde@folkemoedet.dk', 'Test Kunde', '$2a$10$TNpt/wdFFuV.aMTN/aEnXuxXnGOl6zugVOx4gc./ohKwmpFfeAD8W', 'USER', NOW());

-- ---------- Events (one per year) ----------
INSERT IGNORE INTO event (id, title, event_year, location, year_pass_price) VALUES
(1, 'Folkemødet 2025', 2025, 'Allinge', 299.00),
(2, 'Folkemødet 2024', 2024, 'Allinge', 249.00);

-- ---------- Speakers ----------
INSERT IGNORE INTO speaker (id, name, title, organization, bio) VALUES
(1, 'Anna Holm', 'Klimaforsker', 'Københavns Universitet', 'Forsker i klimatilpasning og grøn omstilling.'),
(2, 'Jonas Berg', 'Direktør', 'Dansk Erhvervsforum', 'Arbejder med erhvervslivets rolle i den grønne omstilling.'),
(3, 'Mette Lund', 'Journalist', 'Bornholms Avis', 'Dækker lokalpolitik og demokrati på Bornholm.'),
(4, 'Peter Skov', 'Formand', 'Ungdomsrådet', 'Taler for unges stemme i dansk politik.'),
(5, 'Sara Nielsen', 'Professor', 'Aarhus Universitet', 'Forsker i kunstig intelligens og samfund.');

-- ---------- Videos ----------
INSERT IGNORE INTO video (id, title, description, duration_minutes, price, video_reference, thumbnail_url, event_id) VALUES
(1, 'Klimadebat: Hvem betaler for den grønne omstilling?', 'Forskere og erhvervsliv diskuterer, hvordan regningen for klimaet skal fordeles.', 45, 49.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4', NULL, 1),
(2, 'Unge og demokrati', 'Hvordan får vi flere unge til at stemme og engagere sig?', 30, 39.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4', NULL, 1),
(3, 'Kunstig intelligens i den offentlige sektor', 'Muligheder og faldgruber, når kommuner og stat bruger AI.', 50, 49.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4', NULL, 1),
(4, 'Lokale medier under pres', 'Hvad betyder det for demokratiet, når lokalaviserne forsvinder?', 35, 39.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4', NULL, 1),
(5, 'Bornholm som grøn ø', 'Erfaringer fra Bornholms energiø-projekt.', 40, 49.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4', NULL, 2),
(6, 'Fremtidens arbejdsmarked', 'Hvordan ændrer automatisering og AI vores jobs?', 55, 49.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4', NULL, 2),
(7, 'Politikere svarer unge', 'Ungdomsrådet stiller spørgsmål til partiernes politikere.', 60, 39.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4', NULL, 2),
(8, 'Tillid til medierne', 'Debat om misinformation og journalistikkens rolle.', 30, 29.00,
   'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4', NULL, 2),
(9, 'Afslutningsdebat 2025', 'Partiledernes afslutningsdebat. Videoen lægges op snarest.', 90, 59.00,
   NULL, NULL, 1);

-- ---------- Which speakers are in which video ----------
INSERT IGNORE INTO video_speaker (video_id, speaker_id) VALUES
(1, 1), (1, 2),
(2, 4), (2, 3),
(3, 5),
(4, 3),
(5, 1), (5, 2),
(6, 5), (6, 2),
(7, 4),
(8, 3),
(9, 2), (9, 4);
