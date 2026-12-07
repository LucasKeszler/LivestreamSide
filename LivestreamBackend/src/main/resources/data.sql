-- Demo data for local development and customer demos.
-- Runs on every start (spring.sql.init.mode=always). INSERT IGNORE skips rows that
-- already exist, so the app can be restarted without errors. Tests do NOT use this file.
--
-- Logins:
--   admin@folkemoedet.dk / admin123   (ADMIN)
--   kunde@folkemoedet.dk / test1234   (USER)
--   anna@folkemoedet.dk  / test1234   (USER, linked to the speaker profile "Anna Holm" – sees "Mine foredrag")
--
-- video_reference is the id the video has at the hosting service. Until a real service
-- (Bunny/Mux) is chosen, FakeVideoProvider turns it into a signed link to our own test player
-- (/test-stream/{reference}), so it must be a simple id without slashes.
-- Video 9 has no file yet ("kommer snart").
--
-- If your local database was filled with an older version of this file, run once in MySQL:
--   DELETE FROM video_speaker; DELETE FROM video;
-- and restart the app (INSERT IGNORE does not update rows that already exist).

-- ---------- Accounts (passwords are BCrypt hashes) ----------
INSERT
IGNORE INTO users (id, email, name, password_hash, role, created_at) VALUES
(1, 'admin@folkemoedet.dk', 'Admin', '$2a$10$uG5fk/xZSu.q1qkhPJwl8ePBvsBnnNBx3DRj6QFfAl/Yr./1t9BIa', 'ADMIN', NOW()),
(2, 'kunde@folkemoedet.dk', 'Test Kunde', '$2a$10$TNpt/wdFFuV.aMTN/aEnXuxXnGOl6zugVOx4gc./ohKwmpFfeAD8W', 'USER', NOW());

-- ---------- Events (one per year) ----------
INSERT
IGNORE INTO event (id, title, event_year, location, year_pass_price) VALUES
(1, 'Folkemødet 2025', 2025, 'Allinge', 299.00),
(2, 'Folkemødet 2024', 2024, 'Allinge', 249.00);

-- ---------- Speakers ----------
INSERT
IGNORE INTO speaker (id, name, title, organization, bio) VALUES
(1, 'Anna Holm', 'Klimaforsker', 'Københavns Universitet', 'Forsker i klimatilpasning og grøn omstilling.'),
(2, 'Jonas Berg', 'Direktør', 'Dansk Erhvervsforum', 'Arbejder med erhvervslivets rolle i den grønne omstilling.'),
(3, 'Mette Lund', 'Journalist', 'Bornholms Avis', 'Dækker lokalpolitik og demokrati på Bornholm.'),
(4, 'Peter Skov', 'Formand', 'Ungdomsrådet', 'Taler for unges stemme i dansk politik.'),
(5, 'Sara Nielsen', 'Professor', 'Aarhus Universitet', 'Forsker i kunstig intelligens og samfund.');

-- ---------- Videos ----------
INSERT
IGNORE INTO video (id, title, description, duration_minutes, price, video_reference, thumbnail_url, event_id) VALUES
(1, 'Klimadebat: Hvem betaler for den grønne omstilling?', 'Forskere og erhvervsliv diskuterer, hvordan regningen for klimaet skal fordeles.', 45, 49.00,
   'demo-video-1', NULL, 1),
(2, 'Unge og demokrati', 'Hvordan får vi flere unge til at stemme og engagere sig?', 30, 39.00,
   'demo-video-2', NULL, 1),
(3, 'Kunstig intelligens i den offentlige sektor', 'Muligheder og faldgruber, når kommuner og stat bruger AI.', 50, 49.00,
   'demo-video-3', NULL, 1),
(4, 'Lokale medier under pres', 'Hvad betyder det for demokratiet, når lokalaviserne forsvinder?', 35, 39.00,
   'demo-video-4', NULL, 1),
(5, 'Bornholm som grøn ø', 'Erfaringer fra Bornholms energiø-projekt.', 40, 49.00,
   'demo-video-5', NULL, 2),
(6, 'Fremtidens arbejdsmarked', 'Hvordan ændrer automatisering og AI vores jobs?', 55, 49.00,
   'demo-video-6', NULL, 2),
(7, 'Politikere svarer unge', 'Ungdomsrådet stiller spørgsmål til partiernes politikere.', 60, 39.00,
   'demo-video-7', NULL, 2),
(8, 'Tillid til medierne', 'Debat om misinformation og journalistikkens rolle.', 30, 29.00,
   'demo-video-8', NULL, 2),
(9, 'Afslutningsdebat 2025', 'Partiledernes afslutningsdebat. Videoen lægges op snarest.', 90, 59.00,
   NULL, NULL, 1);

-- Upload time and views ("Talere: … • 1,2 t. visninger • for 1 år siden" on the cards).
-- UPDATE instead of columns in the INSERT above, so databases filled before these columns existed get them too.
-- Only rows without an upload time are changed, so views counted locally are kept.
UPDATE video SET published_at = '2025-06-14 18:00:00', view_count = 1243 WHERE id = 1 AND published_at IS NULL;
UPDATE video SET published_at = '2025-06-15 12:00:00', view_count = 587  WHERE id = 2 AND published_at IS NULL;
UPDATE video SET published_at = '2025-06-20 09:00:00', view_count = 2310 WHERE id = 3 AND published_at IS NULL;
UPDATE video SET published_at = '2026-04-20 10:00:00', view_count = 96   WHERE id = 4 AND published_at IS NULL;
UPDATE video SET published_at = '2024-06-15 16:00:00', view_count = 3480 WHERE id = 5 AND published_at IS NULL;
UPDATE video SET published_at = '2024-06-16 11:00:00', view_count = 1874 WHERE id = 6 AND published_at IS NULL;
UPDATE video SET published_at = '2024-06-16 15:00:00', view_count = 942  WHERE id = 7 AND published_at IS NULL;
UPDATE video SET published_at = '2024-06-17 13:00:00', view_count = 12   WHERE id = 8 AND published_at IS NULL;

-- ---------- Which speakers are in which video ----------
INSERT
IGNORE INTO video_speaker (video_id, speaker_id) VALUES
(1, 1), (1, 2),
(2, 4), (2, 3),
(3, 5),
(4, 3),
(5, 1), (5, 2),
(6, 5), (6, 2),
(7, 4),
(8, 3),
(9, 2), (9, 4);

-- ---------- Speaker accounts (user stories A–C, doc/user-stories/mine-foredrag.md) ----------
-- The demo logins count as verified, so they work as before. UPDATE (not INSERT IGNORE), so existing databases get it too.
UPDATE users
SET email_verified_at = NOW()
WHERE email IN ('admin@folkemoedet.dk', 'kunde@folkemoedet.dk')
  AND email_verified_at IS NULL;

-- Anna Holm has an e-mail on her profile and a verified account with it, so the account is linked to her profile.
UPDATE speaker
SET email = 'anna@folkemoedet.dk'
WHERE id = 1
  AND email IS NULL;

-- No id: the unique e-mail stops a second insert. Same password as the test customer (test1234).
INSERT
IGNORE INTO users (email, name, password_hash, role, created_at, email_verified_at, speaker_id) VALUES
('anna@folkemoedet.dk', 'Anna Holm', '$2a$10$TNpt/wdFFuV.aMTN/aEnXuxXnGOl6zugVOx4gc./ohKwmpFfeAD8W', 'USER', NOW(), NOW(), 1);
