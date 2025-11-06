-- ============================================================================
-- Script de migration Flyway V1 - Schéma initial complet de la base de données Daara
-- Auteur: Mamadou Cherif KASSE
-- Date: 13/09/2025
-- Version: 1.0.0
-- ============================================================================

-- Création de l'extension pour UUID si nécessaire
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================================
-- TABLE: daaras (Écoles coraniques)
-- ============================================================================
CREATE TABLE IF NOT EXISTS daaras (
                                      id BIGSERIAL PRIMARY KEY,
                                      nom VARCHAR(255) NOT NULL UNIQUE,
                                      localisation VARCHAR(500),
                                      statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF',
                                      description TEXT,
                                      telephone VARCHAR(20),
                                      email VARCHAR(100),
                                      nombre_max_talibes INTEGER,
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      created_by VARCHAR(100),
                                      updated_by VARCHAR(100),
                                      CONSTRAINT chk_daara_statut CHECK (statut IN ('ACTIF', 'INACTIF', 'SUSPENDU', 'EN_ATTENTE', 'ARCHIVE'))
);

CREATE INDEX IF NOT EXISTS  idx_daara_nom ON daaras(nom);
CREATE INDEX IF NOT EXISTS  idx_daara_statut ON daaras(statut);
CREATE INDEX IF NOT EXISTS  idx_daara_localisation ON daaras(localisation);

COMMENT ON TABLE daaras IS 'Table des écoles coraniques (Daaras)';
COMMENT ON COLUMN daaras.statut IS 'Statut du Daara: ACTIF, INACTIF, SUSPENDU, EN_ATTENTE, ARCHIVE';

-- ============================================================================
-- TABLE: users (Table parent pour tous les utilisateurs - Single Table Inheritance)
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     user_type VARCHAR(31) NOT NULL DEFAULT 'User',
                                     username VARCHAR(50) NOT NULL UNIQUE,
                                     password VARCHAR(255) NOT NULL,
                                     nom VARCHAR(100) NOT NULL,
                                     prenom VARCHAR(100) NOT NULL,
                                     email VARCHAR(100),
                                     telephone VARCHAR(20),
                                     role VARCHAR(20) NOT NULL DEFAULT 'TALIBE',
                                     statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF',
                                     last_login TIMESTAMP,
                                     password_changed_at TIMESTAMP,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     created_by VARCHAR(100),
                                     updated_by VARCHAR(100),
                                     CONSTRAINT chk_user_role CHECK (role IN ('SUPER_ADMIN', 'OUSTAZ', 'TALIBE')),
                                     CONSTRAINT chk_user_statut CHECK (statut IN ('ACTIF', 'INACTIF', 'SUSPENDU', 'EN_ATTENTE', 'ARCHIVE'))
);

CREATE UNIQUE INDEX IF NOT EXISTS  idx_user_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_user_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_user_statut ON users(statut);
CREATE INDEX IF NOT EXISTS idx_user_type ON users(user_type);
CREATE INDEX IF NOT EXISTS idx_user_nom_prenom ON users(nom, prenom);

COMMENT ON TABLE users IS 'Table parent pour tous les utilisateurs du système (Single Table Inheritance)';
COMMENT ON COLUMN users.user_type IS 'Discriminator pour l''héritage: User, Oustaz, Talibe';
COMMENT ON COLUMN users.role IS 'Rôle de l''utilisateur: SUPER_ADMIN, OUSTAZ, TALIBE';
COMMENT ON COLUMN users.statut IS 'Statut du compte: ACTIF, INACTIF, SUSPENDU, EN_ATTENTE, ARCHIVE';

-- ============================================================================
-- TABLE: oustazs (Enseignants - Extension de users)
-- ============================================================================
CREATE TABLE IF NOT EXISTS oustazs (
                                       id BIGINT PRIMARY KEY,
                                       daara_id BIGINT NOT NULL,
                                       specialite VARCHAR(100),
                                       biographie TEXT,
                                       annees_experience INTEGER,
                                       CONSTRAINT fk_oustaz_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE,
                                       CONSTRAINT fk_oustaz_daara FOREIGN KEY (daara_id) REFERENCES daaras(id) ON DELETE RESTRICT,
                                       CONSTRAINT chk_oustaz_experience CHECK (annees_experience >= 0)
);

CREATE INDEX IF NOT EXISTS idx_oustaz_daara ON oustazs(daara_id);
CREATE INDEX IF NOT EXISTS idx_oustaz_specialite ON oustazs(specialite);
CREATE INDEX IF NOT EXISTS idx_oustaz_experience ON oustazs(annees_experience);

COMMENT ON TABLE oustazs IS 'Table des enseignants (Oustazs) - Extension de users';
COMMENT ON COLUMN oustazs.specialite IS 'Spécialité de l''Oustaz (ex: Tajwid, Mémorisation)';
COMMENT ON COLUMN oustazs.annees_experience IS 'Années d''expérience en enseignement';

-- ============================================================================
-- TABLE: talibes (Élèves - Extension de users)
-- ============================================================================
CREATE TABLE IF NOT EXISTS talibes (
                                       id BIGINT PRIMARY KEY,
                                       oustaz_id BIGINT NOT NULL,
                                       age INTEGER,
                                       date_naissance DATE,
                                       niveau VARCHAR(50),
                                       contact_parent VARCHAR(100),
                                       adresse VARCHAR(200),
                                       date_inscription DATE DEFAULT CURRENT_DATE,
                                       CONSTRAINT fk_talibe_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE,
                                       CONSTRAINT fk_talibe_oustaz FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE RESTRICT,
                                       CONSTRAINT chk_talibe_age CHECK (age >= 5 AND age <= 50)
);

CREATE INDEX IF NOT EXISTS idx_talibe_oustaz ON talibes(oustaz_id);
CREATE INDEX IF NOT EXISTS idx_talibe_niveau ON talibes(niveau);
CREATE INDEX IF NOT EXISTS idx_talibe_age ON talibes(age);
CREATE INDEX IF NOT EXISTS idx_talibe_date_inscription ON talibes(date_inscription);

COMMENT ON TABLE talibes IS 'Table des élèves (Talibés) - Extension de users';
COMMENT ON COLUMN talibes.niveau IS 'Niveau d''apprentissage du Talibé';
COMMENT ON COLUMN talibes.contact_parent IS 'Contact du parent ou tuteur';

-- ============================================================================
-- TABLE: sourates (Chapitres du Coran)
-- ============================================================================
CREATE TABLE IF NOT EXISTS sourates (
                                        id BIGSERIAL PRIMARY KEY,
                                        nom VARCHAR(100) NOT NULL UNIQUE,
                                        nom_arabe VARCHAR(100),
                                        ordre INTEGER NOT NULL UNIQUE,
                                        nombre_versets INTEGER NOT NULL,
                                        description TEXT,
                                        lieu_revelation VARCHAR(50),
                                        ordre_revelation INTEGER,
                                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        created_by VARCHAR(100),
                                        updated_by VARCHAR(100),
                                        CONSTRAINT chk_sourate_ordre CHECK (ordre >= 1 AND ordre <= 114),
                                        CONSTRAINT chk_sourate_versets CHECK (nombre_versets >= 1),
                                        CONSTRAINT chk_sourate_lieu CHECK (lieu_revelation IN ('Mecque', 'Médine', NULL))
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_sourate_ordre ON sourates(ordre);
CREATE UNIQUE INDEX IF NOT EXISTS idx_sourate_nom ON sourates(nom);
CREATE INDEX IF NOT EXISTS idx_sourate_nom_arabe ON sourates(nom_arabe);
CREATE INDEX IF NOT EXISTS idx_sourate_lieu ON sourates(lieu_revelation);
CREATE INDEX IF NOT EXISTS idx_sourate_nombre_versets ON sourates(nombre_versets);

COMMENT ON TABLE sourates IS 'Table des Sourates (chapitres) du Saint Coran';
COMMENT ON COLUMN sourates.ordre IS 'Ordre de la Sourate dans le Coran (1-114)';
COMMENT ON COLUMN sourates.ordre_revelation IS 'Ordre chronologique de révélation';
COMMENT ON COLUMN sourates.lieu_revelation IS 'Lieu de révélation: Mecque ou Médine';

-- ============================================================================
-- TABLE: versets (Versets de chaque Sourate)
-- ============================================================================
CREATE TABLE IF NOT EXISTS versets (
                                       id BIGSERIAL PRIMARY KEY,
                                       sourate_id BIGINT NOT NULL,
                                       numero INTEGER NOT NULL,
                                       texte_arabe TEXT NOT NULL,
                                       traduction TEXT,
                                       transliteration TEXT,
                                       notes TEXT,
                                       audio_url VARCHAR(500),
                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       created_by VARCHAR(100),
                                       updated_by VARCHAR(100),
                                       CONSTRAINT fk_verset_sourate FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE CASCADE,
                                       CONSTRAINT uk_verset_sourate_numero UNIQUE (sourate_id, numero),
                                       CONSTRAINT chk_verset_numero CHECK (numero >= 1)
);

CREATE INDEX IF NOT EXISTS idx_verset_sourate ON versets(sourate_id);
CREATE INDEX IF NOT EXISTS idx_verset_numero ON versets(numero);
CREATE INDEX IF NOT EXISTS idx_verset_sourate_numero ON versets(sourate_id, numero);
CREATE INDEX IF NOT EXISTS idx_verset_audio ON versets(audio_url) WHERE audio_url IS NOT NULL;

COMMENT ON TABLE versets IS 'Table des versets (Ayat) de chaque Sourate';
COMMENT ON COLUMN versets.texte_arabe IS 'Texte du verset en arabe';
COMMENT ON COLUMN versets.traduction IS 'Traduction du verset en français';
COMMENT ON COLUMN versets.transliteration IS 'Translittération phonétique du verset';

-- ============================================================================
-- TABLE: progressions (Suivi de progression des Talibés)
-- ============================================================================
CREATE TABLE IF NOT EXISTS progressions (
                                            id BIGSERIAL PRIMARY KEY,
                                            talibe_id BIGINT NOT NULL,
                                            sourate_id BIGINT NOT NULL,
                                            versets_valides TEXT,
                                            statut VARCHAR(20) NOT NULL DEFAULT 'NON_EVALUE',
                                            pourcentage INTEGER NOT NULL DEFAULT 0,
                                            date_debut TIMESTAMP,
                                            date_fin TIMESTAMP,
                                            date_derniere_recitation TIMESTAMP,
                                            commentaire TEXT,
                                            nombre_sessions INTEGER DEFAULT 0,
                                            temps_total_minutes INTEGER DEFAULT 0,
                                            objectif_completion TIMESTAMP,
                                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                            created_by VARCHAR(100),
                                            updated_by VARCHAR(100),
                                            CONSTRAINT fk_progression_talibe FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE,
                                            CONSTRAINT fk_progression_sourate FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE RESTRICT,
                                            CONSTRAINT uk_progression_talibe_sourate UNIQUE (talibe_id, sourate_id),
                                            CONSTRAINT chk_progression_pourcentage CHECK (pourcentage >= 0 AND pourcentage <= 100),
                                            CONSTRAINT chk_progression_statut CHECK (statut IN ('VALIDE', 'A_REPRENDRE', 'NON_EVALUE')),
                                            CONSTRAINT chk_progression_sessions CHECK (nombre_sessions >= 0),
                                            CONSTRAINT chk_progression_temps CHECK (temps_total_minutes >= 0)
);

CREATE INDEX IF NOT EXISTS idx_progression_talibe ON progressions(talibe_id);
CREATE INDEX IF NOT EXISTS idx_progression_sourate ON progressions(sourate_id);
CREATE INDEX IF NOT EXISTS idx_progression_statut ON progressions(statut);
CREATE INDEX IF NOT EXISTS idx_progression_pourcentage ON progressions(pourcentage);
CREATE INDEX IF NOT EXISTS idx_progression_date_debut ON progressions(date_debut);
CREATE INDEX IF NOT EXISTS idx_progression_date_fin ON progressions(date_fin);

COMMENT ON TABLE progressions IS 'Table de suivi de la progression des Talibés dans l''apprentissage des Sourates';
COMMENT ON COLUMN progressions.versets_valides IS 'JSON array des numéros de versets validés';
COMMENT ON COLUMN progressions.statut IS 'Statut de progression: VALIDE, A_REPRENDRE, NON_EVALUE';
COMMENT ON COLUMN progressions.pourcentage IS 'Pourcentage de complétion (0-100)';

-- ============================================================================
-- TABLE: sessions_recitation (Sessions de récitation)
-- ============================================================================
CREATE TABLE IF NOT EXISTS sessions_recitation (
                                                   id BIGSERIAL PRIMARY KEY,
                                                   talibe_id BIGINT NOT NULL,
                                                   sourate_id BIGINT NOT NULL,
                                                   oustaz_id BIGINT NOT NULL,
                                                   date_session TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                   resultat VARCHAR(20),
                                                   feedback TEXT,
                                                   audio_url VARCHAR(500),
                                                   duree_secondes INTEGER,
                                                   versets_recites VARCHAR(500),
                                                   score INTEGER,
                                                   nombre_erreurs INTEGER DEFAULT 0,
                                                   notes TEXT,
                                                   session_publique BOOLEAN DEFAULT FALSE,
                                                   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                   created_by VARCHAR(100),
                                                   updated_by VARCHAR(100),
                                                   CONSTRAINT fk_session_talibe FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE,
                                                   CONSTRAINT fk_session_sourate FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE RESTRICT,
                                                   CONSTRAINT fk_session_oustaz FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE RESTRICT,
                                                   CONSTRAINT chk_session_score CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
                                                   CONSTRAINT chk_session_duree CHECK (duree_secondes IS NULL OR duree_secondes >= 0),
                                                   CONSTRAINT chk_session_erreurs CHECK (nombre_erreurs >= 0),
                                                   CONSTRAINT chk_session_resultat CHECK (resultat IN ('VALIDE', 'A_REPRENDRE', 'NON_EVALUE', NULL))
);

CREATE INDEX IF NOT EXISTS idx_session_talibe ON sessions_recitation(talibe_id);
CREATE INDEX IF NOT EXISTS idx_session_sourate ON sessions_recitation(sourate_id);
CREATE INDEX IF NOT EXISTS idx_session_oustaz ON sessions_recitation(oustaz_id);
CREATE INDEX IF NOT EXISTS idx_session_date ON sessions_recitation(date_session);
CREATE INDEX IF NOT EXISTS idx_session_resultat ON sessions_recitation(resultat);
CREATE INDEX IF NOT EXISTS idx_session_score ON sessions_recitation(score);
CREATE INDEX IF NOT EXISTS idx_session_publique ON sessions_recitation(session_publique);

COMMENT ON TABLE sessions_recitation IS 'Table des sessions de récitation des Talibés';
COMMENT ON COLUMN sessions_recitation.versets_recites IS 'JSON array des numéros de versets récités';
COMMENT ON COLUMN sessions_recitation.resultat IS 'Résultat de la session: VALIDE, A_REPRENDRE, NON_EVALUE';
COMMENT ON COLUMN sessions_recitation.score IS 'Score sur 100';

-- ============================================================================
-- TABLE: groupes (Groupes de Talibés)
-- ============================================================================
CREATE TABLE IF NOT EXISTS groupes (
                                       id BIGSERIAL PRIMARY KEY,
                                       nom VARCHAR(100) NOT NULL,
                                       description TEXT,
                                       niveau VARCHAR(50),
                                       couleur_groupe VARCHAR(7),
                                       actif BOOLEAN DEFAULT TRUE,
                                       nombre_max_talibes INTEGER,
                                       oustaz_id BIGINT NOT NULL,
                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       created_by VARCHAR(100),
                                       updated_by VARCHAR(100),
                                       CONSTRAINT fk_groupe_oustaz FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE CASCADE,
                                       CONSTRAINT chk_groupe_max_talibes CHECK (nombre_max_talibes IS NULL OR nombre_max_talibes > 0)
);

CREATE INDEX IF NOT EXISTS idx_groupe_oustaz ON groupes(oustaz_id);
CREATE INDEX IF NOT EXISTS idx_groupe_nom ON groupes(nom);
CREATE INDEX IF NOT EXISTS idx_groupe_niveau ON groupes(niveau);
CREATE INDEX IF NOT EXISTS idx_groupe_actif ON groupes(actif);

COMMENT ON TABLE groupes IS 'Table des groupes de Talibés';
COMMENT ON COLUMN groupes.couleur_groupe IS 'Code couleur hexadécimal pour l''identification visuelle';
COMMENT ON COLUMN groupes.actif IS 'Indique si le groupe est actif';

-- ============================================================================
-- TABLE: groupes_talibes (Table de liaison Many-to-Many)
-- ============================================================================
CREATE TABLE IF NOT EXISTS groupes_talibes (
                                               groupe_id BIGINT NOT NULL,
                                               talibe_id BIGINT NOT NULL,

                                               PRIMARY KEY (groupe_id, talibe_id),
                                               CONSTRAINT fk_gt_groupe FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE CASCADE,
                                               CONSTRAINT fk_gt_talibe FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_groupe_talibe_groupe ON groupes_talibes(groupe_id);
CREATE INDEX IF NOT EXISTS idx_groupe_talibe_talibe ON groupes_talibes(talibe_id);


COMMENT ON TABLE groupes_talibes IS 'Table de liaison Many-to-Many entre Groupes et Talibés';

-- ============================================================================
-- TABLE: media (Fichiers multimédias)
-- ============================================================================
CREATE TABLE IF NOT EXISTS media (
                                     id BIGSERIAL PRIMARY KEY,
                                     nom VARCHAR(255) NOT NULL,
                                     type VARCHAR(50) NOT NULL,
                                     taille_bytes BIGINT NOT NULL,
                                     url VARCHAR(500) NOT NULL,
                                     mime_type VARCHAR(100),
                                     description TEXT,
                                     date_upload TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     uploaded_by VARCHAR(100),
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     created_by VARCHAR(100),
                                     updated_by VARCHAR(100),
                                     CONSTRAINT chk_media_taille CHECK (taille_bytes >= 0),
                                     CONSTRAINT chk_media_type CHECK (type IN ('AUDIO', 'VIDEO', 'IMAGE', 'DOCUMENT', 'OTHER'))
);

CREATE INDEX IF NOT EXISTS idx_media_type ON media(type);
CREATE INDEX IF NOT EXISTS idx_media_date ON media(date_upload);
CREATE INDEX IF NOT EXISTS idx_media_uploaded_by ON media(uploaded_by);
CREATE INDEX IF NOT EXISTS idx_media_mime_type ON media(mime_type);

COMMENT ON TABLE media IS 'Table des fichiers multimédias (audio, vidéo, documents)';
COMMENT ON COLUMN media.type IS 'Type de média: AUDIO, VIDEO, IMAGE, DOCUMENT, OTHER';
COMMENT ON COLUMN media.taille_bytes IS 'Taille du fichier en octets';

-- ============================================================================
-- TABLE: messages (Système de messagerie)
-- ============================================================================
CREATE TABLE IF NOT EXISTS messages (
                                        id BIGSERIAL PRIMARY KEY,
                                        emetteur_id BIGINT NOT NULL,
                                        type VARCHAR(20) NOT NULL,
                                        contenu TEXT,
                                        sujet VARCHAR(200),
                                        media_id BIGINT,
                                        groupe_id BIGINT,
                                        date_envoi TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        message_urgent BOOLEAN DEFAULT FALSE,
                                        accuse_reception BOOLEAN DEFAULT FALSE,
                                        expire_at TIMESTAMP,
                                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        created_by VARCHAR(100),
                                        updated_by VARCHAR(100),
                                        CONSTRAINT fk_message_emetteur FOREIGN KEY (emetteur_id) REFERENCES users(id) ON DELETE CASCADE,
                                        CONSTRAINT fk_message_media FOREIGN KEY (media_id) REFERENCES media(id) ON DELETE SET NULL,
                                        CONSTRAINT fk_message_groupe FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE CASCADE,
                                        CONSTRAINT chk_message_type CHECK (type IN ('TEXTE', 'AUDIO', 'VIDEO', 'FICHIER'))
);

CREATE INDEX IF NOT EXISTS idx_message_emetteur ON messages(emetteur_id);
CREATE INDEX IF NOT EXISTS idx_message_groupe ON messages(groupe_id);
CREATE INDEX IF NOT EXISTS idx_message_media ON messages(media_id);
CREATE INDEX IF NOT EXISTS idx_message_date ON messages(date_envoi);
CREATE INDEX IF NOT EXISTS idx_message_type ON messages(type);
CREATE INDEX IF NOT EXISTS idx_message_urgent ON messages(message_urgent);
CREATE INDEX IF NOT EXISTS idx_message_expire ON messages(expire_at) WHERE expire_at IS NOT NULL;

COMMENT ON TABLE messages IS 'Table des messages du système de messagerie';
COMMENT ON COLUMN messages.type IS 'Type de message: TEXTE, AUDIO, VIDEO, FICHIER';
COMMENT ON COLUMN messages.message_urgent IS 'Indique si le message est urgent';

-- ============================================================================
-- TABLE: message_destinataires (Destinataires des messages)
-- ============================================================================
CREATE TABLE IF NOT EXISTS message_destinataires (
                                                     id BIGSERIAL PRIMARY KEY,
                                                     message_id BIGINT NOT NULL,
                                                     destinataire_id BIGINT NOT NULL,
                                                     lu BOOLEAN DEFAULT FALSE,
                                                     date_lecture TIMESTAMP,
                                                     date_reception TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                     CONSTRAINT fk_md_message FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
                                                     CONSTRAINT fk_md_destinataire FOREIGN KEY (destinataire_id) REFERENCES users(id) ON DELETE CASCADE,
                                                     CONSTRAINT uk_message_destinataire UNIQUE (message_id, destinataire_id)
);

CREATE INDEX IF NOT EXISTS idx_message_dest_message ON message_destinataires(message_id);
CREATE INDEX IF NOT EXISTS idx_message_dest_destinataire ON message_destinataires(destinataire_id);
CREATE INDEX IF NOT EXISTS idx_message_dest_lu ON message_destinataires(lu);
CREATE INDEX IF NOT EXISTS idx_message_dest_date_lecture ON message_destinataires(date_lecture);

COMMENT ON TABLE message_destinataires IS 'Table des destinataires de messages';
COMMENT ON COLUMN message_destinataires.lu IS 'Indique si le message a été lu';

-- ============================================================================
-- TABLE: journal_activite (Audit et traçabilité)
-- ============================================================================
CREATE TABLE IF NOT EXISTS journal_activite (
                                                id BIGSERIAL PRIMARY KEY,
                                                utilisateur_id BIGINT,
                                                action VARCHAR(255) NOT NULL,
                                                details TEXT,
                                                adresse_ip VARCHAR(45),
                                                user_agent VARCHAR(500),
                                                timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                entite_nom VARCHAR(100),
                                                entite_id BIGINT,
                                                type_operation VARCHAR(50),
                                                success BOOLEAN DEFAULT TRUE,
                                                error_message VARCHAR(500),
                                                CONSTRAINT fk_journal_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES users(id) ON DELETE SET NULL,
                                                CONSTRAINT chk_journal_operation CHECK (type_operation IN ('CREATE', 'UPDATE', 'DELETE', 'READ', NULL))
);

CREATE INDEX IF NOT EXISTS idx_journal_utilisateur ON journal_activite(utilisateur_id);
CREATE INDEX IF NOT EXISTS idx_journal_timestamp ON journal_activite(timestamp);
CREATE INDEX IF NOT EXISTS idx_journal_action ON journal_activite(action);
CREATE INDEX IF NOT EXISTS idx_journal_ip ON journal_activite(adresse_ip);
CREATE INDEX IF NOT EXISTS idx_journal_entite ON journal_activite(entite_nom, entite_id);
CREATE INDEX IF NOT EXISTS idx_journal_operation ON journal_activite(type_operation);
CREATE INDEX IF NOT EXISTS idx_journal_success ON journal_activite(success);

COMMENT ON TABLE journal_activite IS 'Table de traçabilité et d''audit des activités utilisateurs';
COMMENT ON COLUMN journal_activite.type_operation IS 'Type d''opération: CREATE, UPDATE, DELETE, READ';
COMMENT ON COLUMN journal_activite.success IS 'Indique si l''opération a réussi';

-- ============================================================================
-- TRIGGERS pour updated_at automatique
-- ============================================================================

-- Fonction générique pour mettre à jour updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Appliquer le trigger sur toutes les tables avec updated_at
CREATE TRIGGER trg_daaras_updated_at
    BEFORE UPDATE ON daaras
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_sourates_updated_at
    BEFORE UPDATE ON sourates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_versets_updated_at
    BEFORE UPDATE ON versets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_progressions_updated_at
    BEFORE UPDATE ON progressions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_sessions_recitation_updated_at
    BEFORE UPDATE ON sessions_recitation
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_groupes_updated_at
    BEFORE UPDATE ON groupes
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_media_updated_at
    BEFORE UPDATE ON media
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_messages_updated_at
    BEFORE UPDATE ON messages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- VUES utiles pour les rapports
-- ============================================================================

-- Vue pour les statistiques des Talibés
CREATE OR REPLACE VIEW v_talibe_stats AS
SELECT
    t.id AS talibe_id,
    u.nom,
    u.prenom,
    u.username,
    t.niveau,
    o.id AS oustaz_id,
    ou.nom || ' ' || ou.prenom AS oustaz_nom,
    COUNT(DISTINCT p.id) AS total_sourates_assignees,
    COUNT(DISTINCT CASE WHEN p.statut = 'VALIDE' THEN p.id END) AS sourates_validees,
    COUNT(DISTINCT sr.id) AS total_sessions,
    COALESCE(AVG(sr.score), 0) AS score_moyen,
    COALESCE(SUM(p.temps_total_minutes), 0) AS temps_total_minutes
FROM talibes t
         INNER JOIN users u ON t.id = u.id
         INNER JOIN oustazs o ON t.oustaz_id = o.id
         INNER JOIN users ou ON o.id = ou.id
         LEFT JOIN progressions p ON t.id = p.talibe_id
         LEFT JOIN sessions_recitation sr ON t.id = sr.talibe_id
WHERE u.statut = 'ACTIF'
GROUP BY t.id, u.nom, u.prenom, u.username, t.niveau, o.id, ou.nom, ou.prenom;

COMMENT ON VIEW v_talibe_stats IS 'Vue des statistiques agrégées par Talibé';

-- Vue pour les statistiques des Sourates
CREATE OR REPLACE VIEW v_sourate_stats AS
SELECT
    s.id AS sourate_id,
    s.nom,
    s.nom_arabe,
    s.ordre,
    s.nombre_versets,
    COUNT(DISTINCT p.talibe_id) AS total_talibes,
    COUNT(DISTINCT CASE WHEN p.statut = 'VALIDE' THEN p.talibe_id END) AS talibes_valides,
    COALESCE(AVG(p.pourcentage), 0) AS pourcentage_moyen,
    COALESCE(AVG(sr.score), 0) AS score_moyen
FROM sourates s
         LEFT JOIN progressions p ON s.id = p.sourate_id
         LEFT JOIN sessions_recitation sr ON s.id = sr.sourate_id
GROUP BY s.id, s.nom, s.nom_arabe, s.ordre, s.nombre_versets;

COMMENT ON VIEW v_sourate_stats IS 'Vue des statistiques agrégées par Sourate';

-- ============================================================================
-- GRANTS (Permissions) - À ajuster selon vos besoins
-- ============================================================================

-- Exemple: Créer un rôle pour l'application
-- CREATE ROLE daara_app_role;
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO daara_app_role;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO daara_app_role;

-- ============================================================================
-- FIN DU SCRIPT V1__Initial_Schema.sql
-- ============================================================================

-- Vérification de la création des tables
DO $$
DECLARE
    table_count INTEGER;
BEGIN
SELECT COUNT(*) INTO table_count
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE';

RAISE NOTICE 'Nombre de tables créées: %', table_count;
END $$;