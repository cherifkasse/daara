-- ============================================================================
-- Script de migration Flyway V2 - Données par défaut
-- Auteur: Mamadou Cherif KASSE
-- Date: 13/09/2025
-- ============================================================================

-- ============================================================================
-- 1. INSERTION DU SUPER ADMIN PAR DÉFAUT
-- ============================================================================
-- Mot de passe: Admin@123 (hashé avec BCrypt)
INSERT INTO users (id, user_type, username, password, nom, prenom, email, role, statut, created_at, updated_at)
VALUES (1, 'User', 'admin', '$2a$10$rLjkZjf2c5V8WXgNJ5FUK.W.YE8x/FKk0qZQJZ8hQXq1Qz6pYx5Yu', 'Super', 'Admin', 'admin@daara.com', 'SUPER_ADMIN', 'ACTIF', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Ajuster la séquence pour éviter les conflits
ALTER SEQUENCE users_id_seq RESTART WITH 100;

-- ============================================================================
-- 2. INSERTION DES 114 SOURATES DU CORAN
-- ============================================================================
INSERT INTO sourates (ordre, nom, nom_arabe, nombre_versets, lieu_revelation, ordre_revelation) VALUES
                                                                                                    (1, 'Al-Fatiha', 'الفاتحة', 7, 'Mecque', 5),
                                                                                                    (2, 'Al-Baqara', 'البقرة', 286, 'Médine', 87),
                                                                                                    (3, 'Ali Imran', 'آل عمران', 200, 'Médine', 89),
                                                                                                    (4, 'An-Nisa', 'النساء', 176, 'Médine', 92),
                                                                                                    (5, 'Al-Maida', 'المائدة', 120, 'Médine', 112),
                                                                                                    (6, 'Al-Anam', 'الأنعام', 165, 'Mecque', 55),
                                                                                                    (7, 'Al-Araf', 'الأعراف', 206, 'Mecque', 39),
                                                                                                    (8, 'Al-Anfal', 'الأنفال', 75, 'Médine', 88),
                                                                                                    (9, 'At-Tawba', 'التوبة', 129, 'Médine', 113),
                                                                                                    (10, 'Yunus', 'يونس', 109, 'Mecque', 51),
                                                                                                    (11, 'Hud', 'هود', 123, 'Mecque', 52),
                                                                                                    (12, 'Yusuf', 'يوسف', 111, 'Mecque', 53),
                                                                                                    (13, 'Ar-Rad', 'الرعد', 43, 'Médine', 96),
                                                                                                    (14, 'Ibrahim', 'ابراهيم', 52, 'Mecque', 72),
                                                                                                    (15, 'Al-Hijr', 'الحجر', 99, 'Mecque', 54),
                                                                                                    (16, 'An-Nahl', 'النحل', 128, 'Mecque', 70),
                                                                                                    (17, 'Al-Isra', 'الإسراء', 111, 'Mecque', 50),
                                                                                                    (18, 'Al-Kahf', 'الكهف', 110, 'Mecque', 69),
                                                                                                    (19, 'Maryam', 'مريم', 98, 'Mecque', 44),
                                                                                                    (20, 'Ta-Ha', 'طه', 135, 'Mecque', 45),
                                                                                                    (21, 'Al-Anbiya', 'الأنبياء', 112, 'Mecque', 73),
                                                                                                    (22, 'Al-Hajj', 'الحج', 78, 'Médine', 103),
                                                                                                    (23, 'Al-Muminun', 'المؤمنون', 118, 'Mecque', 74),
                                                                                                    (24, 'An-Nur', 'النور', 64, 'Médine', 102),
                                                                                                    (25, 'Al-Furqan', 'الفرقان', 77, 'Mecque', 42),
                                                                                                    (26, 'Ash-Shuara', 'الشعراء', 227, 'Mecque', 47),
                                                                                                    (27, 'An-Naml', 'النمل', 93, 'Mecque', 48),
                                                                                                    (28, 'Al-Qasas', 'القصص', 88, 'Mecque', 49),
                                                                                                    (29, 'Al-Ankabut', 'العنكبوت', 69, 'Mecque', 85),
                                                                                                    (30, 'Ar-Rum', 'الروم', 60, 'Mecque', 84),
                                                                                                    (31, 'Luqman', 'لقمان', 34, 'Mecque', 57),
                                                                                                    (32, 'As-Sajda', 'السجدة', 30, 'Mecque', 75),
                                                                                                    (33, 'Al-Ahzab', 'الأحزاب', 73, 'Médine', 90),
                                                                                                    (34, 'Saba', 'سبإ', 54, 'Mecque', 58),
                                                                                                    (35, 'Fatir', 'فاطر', 45, 'Mecque', 43),
                                                                                                    (36, 'Ya-Sin', 'يس', 83, 'Mecque', 41),
                                                                                                    (37, 'As-Saffat', 'الصافات', 182, 'Mecque', 56),
                                                                                                    (38, 'Sad', 'ص', 88, 'Mecque', 38),
                                                                                                    (39, 'Az-Zumar', 'الزمر', 75, 'Mecque', 59),
                                                                                                    (40, 'Ghafir', 'غافر', 85, 'Mecque', 60),
                                                                                                    (41, 'Fussilat', 'فصلت', 54, 'Mecque', 61),
                                                                                                    (42, 'Ash-Shura', 'الشورى', 53, 'Mecque', 62),
                                                                                                    (43, 'Az-Zukhruf', 'الزخرف', 89, 'Mecque', 63),
                                                                                                    (44, 'Ad-Dukhan', 'الدخان', 59, 'Mecque', 64),
                                                                                                    (45, 'Al-Jathiya', 'الجاثية', 37, 'Mecque', 65),
                                                                                                    (46, 'Al-Ahqaf', 'الأحقاف', 35, 'Mecque', 66),
                                                                                                    (47, 'Muhammad', 'محمد', 38, 'Médine', 95),
                                                                                                    (48, 'Al-Fath', 'الفتح', 29, 'Médine', 111),
                                                                                                    (49, 'Al-Hujurat', 'الحجرات', 18, 'Médine', 106),
                                                                                                    (50, 'Qaf', 'ق', 45, 'Mecque', 34),
                                                                                                    (51, 'Adh-Dhariyat', 'الذاريات', 60, 'Mecque', 67),
                                                                                                    (52, 'At-Tur', 'الطور', 49, 'Mecque', 76),
                                                                                                    (53, 'An-Najm', 'النجم', 62, 'Mecque', 23),
                                                                                                    (54, 'Al-Qamar', 'القمر', 55, 'Mecque', 37),
                                                                                                    (55, 'Ar-Rahman', 'الرحمن', 78, 'Médine', 97),
                                                                                                    (56, 'Al-Waqia', 'الواقعة', 96, 'Mecque', 46),
                                                                                                    (57, 'Al-Hadid', 'الحديد', 29, 'Médine', 94),
                                                                                                    (58, 'Al-Mujadila', 'المجادلة', 22, 'Médine', 105),
                                                                                                    (59, 'Al-Hashr', 'الحشر', 24, 'Médine', 101),
                                                                                                    (60, 'Al-Mumtahana', 'الممتحنة', 13, 'Médine', 91),
                                                                                                    (61, 'As-Saff', 'الصف', 14, 'Médine', 109),
                                                                                                    (62, 'Al-Jumua', 'الجمعة', 11, 'Médine', 110),
                                                                                                    (63, 'Al-Munafiqun', 'المنافقون', 11, 'Médine', 104),
                                                                                                    (64, 'At-Taghabun', 'التغابن', 18, 'Médine', 108),
                                                                                                    (65, 'At-Talaq', 'الطلاق', 12, 'Médine', 99),
                                                                                                    (66, 'At-Tahrim', 'التحريم', 12, 'Médine', 107),
                                                                                                    (67, 'Al-Mulk', 'الملك', 30, 'Mecque', 77),
                                                                                                    (68, 'Al-Qalam', 'القلم', 52, 'Mecque', 2),
                                                                                                    (69, 'Al-Haqqa', 'الحاقة', 52, 'Mecque', 78),
                                                                                                    (70, 'Al-Maarij', 'المعارج', 44, 'Mecque', 79),
                                                                                                    (71, 'Nuh', 'نوح', 28, 'Mecque', 71),
                                                                                                    (72, 'Al-Jinn', 'الجن', 28, 'Mecque', 40),
                                                                                                    (73, 'Al-Muzzammil', 'المزمل', 20, 'Mecque', 3),
                                                                                                    (74, 'Al-Muddaththir', 'المدثر', 56, 'Mecque', 4),
                                                                                                    (75, 'Al-Qiyama', 'القيامة', 40, 'Mecque', 31),
                                                                                                    (76, 'Al-Insan', 'الانسان', 31, 'Médine', 98),
                                                                                                    (77, 'Al-Mursalat', 'المرسلات', 50, 'Mecque', 33),
                                                                                                    (78, 'An-Naba', 'النبإ', 40, 'Mecque', 80),
                                                                                                    (79, 'An-Naziat', 'النازعات', 46, 'Mecque', 81),
                                                                                                    (80, 'Abasa', 'عبس', 42, 'Mecque', 24),
                                                                                                    (81, 'At-Takwir', 'التكوير', 29, 'Mecque', 7),
                                                                                                    (82, 'Al-Infitar', 'الإنفطار', 19, 'Mecque', 82),
                                                                                                    (83, 'Al-Mutaffifin', 'المطففين', 36, 'Mecque', 86),
                                                                                                    (84, 'Al-Inshiqaq', 'الإنشقاق', 25, 'Mecque', 83),
                                                                                                    (85, 'Al-Buruj', 'البروج', 22, 'Mecque', 27),
                                                                                                    (86, 'At-Tariq', 'الطارق', 17, 'Mecque', 36),
                                                                                                    (87, 'Al-Ala', 'الأعلى', 19, 'Mecque', 8),
                                                                                                    (88, 'Al-Ghashiya', 'الغاشية', 26, 'Mecque', 68),
                                                                                                    (89, 'Al-Fajr', 'الفجر', 30, 'Mecque', 10),
                                                                                                    (90, 'Al-Balad', 'البلد', 20, 'Mecque', 35),
                                                                                                    (91, 'Ash-Shams', 'الشمس', 15, 'Mecque', 26),
                                                                                                    (92, 'Al-Layl', 'الليل', 21, 'Mecque', 9),
                                                                                                    (93, 'Ad-Duha', 'الضحى', 11, 'Mecque', 11),
                                                                                                    (94, 'Ash-Sharh', 'الشرح', 8, 'Mecque', 12),
                                                                                                    (95, 'At-Tin', 'التين', 8, 'Mecque', 28),
                                                                                                    (96, 'Al-Alaq', 'العلق', 19, 'Mecque', 1),
                                                                                                    (97, 'Al-Qadr', 'القدر', 5, 'Mecque', 25),
                                                                                                    (98, 'Al-Bayyina', 'البينة', 8, 'Médine', 100),
                                                                                                    (99, 'Az-Zalzala', 'الزلزلة', 8, 'Médine', 93),
                                                                                                    (100, 'Al-Adiyat', 'العاديات', 11, 'Mecque', 14),
                                                                                                    (101, 'Al-Qaria', 'القارعة', 11, 'Mecque', 30),
                                                                                                    (102, 'At-Takathur', 'التكاثر', 8, 'Mecque', 16),
                                                                                                    (103, 'Al-Asr', 'العصر', 3, 'Mecque', 13),
                                                                                                    (104, 'Al-Humaza', 'الهمزة', 9, 'Mecque', 32),
                                                                                                    (105, 'Al-Fil', 'الفيل', 5, 'Mecque', 19),
                                                                                                    (106, 'Quraysh', 'قريش', 4, 'Mecque', 29),
                                                                                                    (107, 'Al-Maun', 'الماعون', 7, 'Mecque', 17),
                                                                                                    (108, 'Al-Kawthar', 'الكوثر', 3, 'Mecque', 15),
                                                                                                    (109, 'Al-Kafirun', 'الكافرون', 6, 'Mecque', 18),
                                                                                                    (110, 'An-Nasr', 'النصر', 3, 'Médine', 114),
                                                                                                    (111, 'Al-Masad', 'المسد', 5, 'Mecque', 6),
                                                                                                    (112, 'Al-Ikhlas', 'الإخلاص', 4, 'Mecque', 22),
                                                                                                    (113, 'Al-Falaq', 'الفلق', 5, 'Mecque', 20),
                                                                                                    (114, 'An-Nas', 'الناس', 6, 'Mecque', 21);

-- ============================================================================
-- 3. INSERTION D'UN DAARA DE DÉMONSTRATION
-- ============================================================================
INSERT INTO daaras (nom, localisation, statut, description, telephone, email, nombre_max_talibes)
VALUES
    ('Daara Al-Azhar', 'Pikine, Dakar, Sénégal', 'ACTIF', 'École coranique de référence pour la mémorisation du Saint Coran', '+221 33 123 45 67', 'contact@daaraalazhar.sn', 100);

-- ============================================================================
-- 4. COMMENTAIRES ET DESCRIPTIONS DES SOURATES
-- ============================================================================
UPDATE sourates SET description = 'La Sourate d''ouverture, récitée dans chaque unité de prière' WHERE ordre = 1;
UPDATE sourates SET description = 'La plus longue Sourate du Coran, abordant des thèmes législatifs et narratifs' WHERE ordre = 2;
UPDATE sourates SET description = 'Parle de la famille d''Imran et contient de nombreux enseignements' WHERE ordre = 3;
UPDATE sourates SET description = 'Traite des lois familiales et sociales' WHERE ordre = 4;
UPDATE sourates SET description = 'Aborde les questions de foi et de contrats' WHERE ordre = 5;

-- Sourates courtes populaires pour débutants
UPDATE sourates SET description = 'Sourate courte sur l''unicité divine, très populaire' WHERE ordre = 112;
UPDATE sourates SET description = 'Sourate de protection contre le mal' WHERE ordre = 113;
UPDATE sourates SET description = 'Sourate de protection contre les tentations' WHERE ordre = 114;
UPDATE sourates SET description = 'Sourate sur l''importance du temps' WHERE ordre = 103;
UPDATE sourates SET description = 'Sourate révélant l''abondance divine' WHERE ordre = 108;

-- ============================================================================
-- 5. INSERTION DE VERSETS POUR LES SOURATES COURTES (Exemples)
-- ============================================================================

-- Versets de Al-Fatiha (Sourate 1)
INSERT INTO versets (sourate_id, numero, texte_arabe, traduction) VALUES
                                                                      (1, 1, 'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ', 'Au nom d''Allah, le Tout Miséricordieux, le Très Miséricordieux'),
                                                                      (1, 2, 'الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ', 'Louange à Allah, Seigneur de l''univers'),
                                                                      (1, 3, 'الرَّحْمَٰنِ الرَّحِيمِ', 'Le Tout Miséricordieux, le Très Miséricordieux'),
                                                                      (1, 4, 'مَالِكِ يَوْمِ الدِّينِ', 'Maître du Jour de la rétribution'),
                                                                      (1, 5, 'إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ', 'C''est Toi que nous adorons, et c''est Toi dont nous implorons secours'),
                                                                      (1, 6, 'اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ', 'Guide-nous dans le droit chemin'),
                                                                      (1, 7, 'صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ', 'le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés');

-- Versets de Al-Ikhlas (Sourate 112)
INSERT INTO versets (sourate_id, numero, texte_arabe, traduction) VALUES
                                                                      (112, 1, 'قُلْ هُوَ اللَّهُ أَحَدٌ', 'Dis : Il est Allah, Unique'),
                                                                      (112, 2, 'اللَّهُ الصَّمَدُ', 'Allah, Le Seul à être imploré pour ce que nous désirons'),
                                                                      (112, 3, 'لَمْ يَلِدْ وَلَمْ يُولَدْ', 'Il n''a jamais engendré, n''a pas été engendré non plus'),
                                                                      (112, 4, 'وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ', 'Et nul n''est égal à Lui');

-- Versets de Al-Asr (Sourate 103)
INSERT INTO versets (sourate_id, numero, texte_arabe, traduction) VALUES
                                                                      (103, 1, 'وَالْعَصْرِ', 'Par le Temps !'),
                                                                      (103, 2, 'إِنَّ الْإِنسَانَ لَفِي خُسْرٍ', 'L''homme est certes, en perdition'),
                                                                      (103, 3, 'إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ', 'sauf ceux qui croient et accomplissent les bonnes œuvres, s''enjoignent mutuellement la vérité et s''enjoignent mutuellement l''endurance');

-- ============================================================================
-- 6. COMMENTAIRES FINAUX
-- ============================================================================
COMMENT ON COLUMN sourates.ordre IS 'Ordre de la Sourate dans le Coran (1-114)';
COMMENT ON COLUMN sourates.ordre_revelation IS 'Ordre chronologique de révélation';
COMMENT ON COLUMN sourates.lieu_revelation IS 'Mecque ou Médine';

-- Fin du script V2__Insert_Default_Data.sql