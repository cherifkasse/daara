-- ============================================================================
-- Script de migration Flyway V1 - Schéma initial de la base de données Daara
-- Auteur: Mamadou Cherif KASSE
-- Date: 13/09/2025
-- ============================================================================



-- ============================================================================
-- TABLE: daaras
-- ============================================================================
CREATE TABLE daaras (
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
                        updated_by VARCHAR(100)
);

CREATE INDEX idx_daara_nom ON daaras(nom);
CREATE INDEX idx_daara_statut ON daaras(statut);

-- ============================================================================
-- TABLE: users (table parent pour Oustaz et Talibé)
-- ============================================================================
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       user_type VARCHAR(31) NOT NULL, -- Discriminator column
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
                       updated_by VARCHAR(100)
);

CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_user_statut ON users(statut);
CREATE INDEX idx_user_type ON users(user_type);

-- ============================================================================
-- TABLE: oustazs (hérite de users)
-- ============================================================================
CREATE TABLE oustazs (
                         id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                         daara_id BIGINT NOT NULL,
                         specialite VARCHAR(100),
                         biographie TEXT,
                         annees_experience INTEGER,
                         FOREIGN KEY (daara_id) REFERENCES daaras(id) ON DELETE RESTRICT
);

CREATE INDEX idx_oustaz_daara ON oustazs(daara_id);
CREATE INDEX idx_oustaz_specialite ON oustazs(specialite);

-- ============================================================================
-- TABLE: talibes (hérite de users)
-- ============================================================================
CREATE TABLE talibes (
                         id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                         oustaz_id BIGINT NOT NULL,
                         age INTEGER,
                         date_naissance DATE,
                         niveau VARCHAR(50),
                         contact_parent VARCHAR(100),
                         adresse VARCHAR(200),
                         date_inscription DATE DEFAULT CURRENT_DATE,
                         FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE RESTRICT,
                         CONSTRAINT chk_age CHECK (age >= 5 AND age <= 50)
);

CREATE INDEX idx_talibe_oustaz ON talibes(oustaz_id);
CREATE INDEX idx_talibe_niveau ON talibes(niveau);
CREATE INDEX idx_talibe_age ON talibes(age);

-- ============================================================================
-- TABLE: sourates
-- ============================================================================
CREATE TABLE sourates (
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
                          CONSTRAINT chk_ordre CHECK (ordre >= 1),
                          CONSTRAINT chk_nombre_versets CHECK (nombre_versets >= 1)
);

CREATE INDEX idx_sourate_ordre ON sourates(ordre);
CREATE INDEX idx_sourate_nom ON sourates(nom);

-- ============================================================================
-- TABLE: versets
-- ============================================================================
CREATE TABLE versets (
                         id BIGSERIAL PRIMARY KEY,
                         sourate_id BIGINT NOT NULL,
                         numero INTEGER NOT NULL,
                         texte_arabe TEXT NOT NULL,
                         traduction TEXT,
                         transliteration TEXT,
                         notes TEXT,
                         audio_url VARCHAR(255),
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         created_by VARCHAR(100),
                         updated_by VARCHAR(100),
                         FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE CASCADE,
                         CONSTRAINT uk_verset_sourate_numero UNIQUE (sourate_id, numero),
                         CONSTRAINT chk_numero CHECK (numero >= 1)
);

CREATE INDEX idx_verset_sourate ON versets(sourate_id);
CREATE INDEX idx_verset_numero ON versets(numero);
CREATE INDEX idx_verset_sourate_numero ON versets(sourate_id, numero);

-- ============================================================================
-- TABLE: progressions
-- ============================================================================
CREATE TABLE progressions (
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
                              FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE,
                              FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE RESTRICT,
                              CONSTRAINT uk_progression_talibe_sourate UNIQUE (talibe_id, sourate_id),
                              CONSTRAINT chk_pourcentage CHECK (pourcentage >= 0 AND pourcentage <= 100)
);

CREATE INDEX idx_progression_talibe ON progressions(talibe_id);
CREATE INDEX idx_progression_sourate ON progressions(sourate_id);
CREATE INDEX idx_progression_statut ON progressions(statut);
CREATE INDEX idx_progression_date_debut ON progressions(date_debut);

-- ============================================================================
-- TABLE: sessions_recitation
-- ============================================================================
CREATE TABLE sessions_recitation (
                                     id BIGSERIAL PRIMARY KEY,
                                     talibe_id BIGINT NOT NULL,
                                     sourate_id BIGINT NOT NULL,
                                     oustaz_id BIGINT NOT NULL,
                                     date_session TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     resultat VARCHAR(20),
                                     feedback TEXT,
                                     audio_url VARCHAR(255),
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
                                     FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE,
                                     FOREIGN KEY (sourate_id) REFERENCES sourates(id) ON DELETE RESTRICT,
                                     FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE RESTRICT,
                                     CONSTRAINT chk_score CHECK (score >= 0 AND score <= 100),
                                     CONSTRAINT chk_duree CHECK (duree_secondes >= 0),
                                     CONSTRAINT chk_erreurs CHECK (nombre_erreurs >= 0)
);

CREATE INDEX idx_session_talibe ON sessions_recitation(talibe_id);
CREATE INDEX idx_session_sourate ON sessions_recitation(sourate_id);
CREATE INDEX idx_session_oustaz ON sessions_recitation(oustaz_id);
CREATE INDEX idx_session_date ON sessions_recitation(date_session);
CREATE INDEX idx_session_resultat ON sessions_recitation(resultat);

-- ============================================================================
-- TABLE: groupes
-- ============================================================================
CREATE TABLE groupes (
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
                         FOREIGN KEY (oustaz_id) REFERENCES oustazs(id) ON DELETE CASCADE
);

CREATE INDEX idx_groupe_oustaz ON groupes(oustaz_id);
CREATE INDEX idx_groupe_nom ON groupes(nom);
CREATE INDEX idx_groupe_niveau ON groupes(niveau);

-- ============================================================================
-- TABLE: groupes_talibes (table de liaison Many-to-Many)
-- ============================================================================
CREATE TABLE groupes_talibes (
                                 groupe_id BIGINT NOT NULL,
                                 talibe_id BIGINT NOT NULL,
                                 PRIMARY KEY (groupe_id, talibe_id),
                                 FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE CASCADE,
                                 FOREIGN KEY (talibe_id) REFERENCES talibes(id) ON DELETE CASCADE
);

CREATE INDEX idx_groupe_talibe_groupe ON groupes_talibes(groupe_id);
CREATE INDEX idx_groupe_talibe_talibe ON groupes_talibes(talibe_id);

-- ============================================================================
-- TABLE: media
-- ============================================================================
CREATE TABLE media (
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
                       CONSTRAINT chk_taille CHECK (taille_bytes >= 0)
);

CREATE INDEX idx_media_type ON media(type);
CREATE INDEX idx_media_date ON media(date_upload);

-- ============================================================================
-- TABLE: messages
-- ============================================================================
CREATE TABLE messages (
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
                          FOREIGN KEY (emetteur_id) REFERENCES users(id) ON DELETE CASCADE,
                          FOREIGN KEY (media_id) REFERENCES media(id) ON DELETE SET NULL,
                          FOREIGN KEY (groupe_id) REFERENCES groupes(id) ON DELETE CASCADE
);

CREATE INDEX idx_message_emetteur ON messages(emetteur_id);
CREATE INDEX idx_message_groupe ON messages(groupe_id);
CREATE INDEX idx_message_date ON messages(date_envoi);
CREATE INDEX idx_message_type ON messages(type);

-- ============================================================================
-- TABLE: message_destinataires
-- ============================================================================
CREATE TABLE message_destinataires (
                                       id BIGSERIAL PRIMARY KEY,
                                       message_id BIGINT NOT NULL,
                                       destinataire_id BIGINT NOT NULL,
                                       lu BOOLEAN DEFAULT FALSE,
                                       date_lecture TIMESTAMP,
                                       date_reception TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
                                       FOREIGN KEY (destinataire_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_message_dest_message ON message_destinataires(message_id);
CREATE INDEX idx_message_dest_destinataire ON message_destinataires(destinataire_id);
CREATE INDEX idx_message_dest_lu ON message_destinataires(lu);

-- ============================================================================
-- TABLE: journal_activite
-- ============================================================================
CREATE TABLE journal_activite (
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
                                  FOREIGN KEY (utilisateur_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_journal_utilisateur ON journal_activite(utilisateur_id);
CREATE INDEX idx_journal_timestamp ON journal_activite(timestamp);
CREATE INDEX idx_journal_action ON journal_activite(action);
CREATE INDEX idx_journal_ip ON journal_activite(adresse_ip);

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
CREATE TRIGGER update_daaras_updated_at BEFORE UPDATE ON daaras
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sourates_updated_at BEFORE UPDATE ON sourates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_versets_updated_at BEFORE UPDATE ON versets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_progressions_updated_at BEFORE UPDATE ON progressions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sessions_recitation_updated_at BEFORE UPDATE ON sessions_recitation
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_groupes_updated_at BEFORE UPDATE ON groupes
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_media_updated_at BEFORE UPDATE ON media
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_messages_updated_at BEFORE UPDATE ON messages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- Commentaires sur les tables
-- ============================================================================
--- daaras IS 'Table des écoles coraniques (Daaras)';
--- users IS 'Table parent pour tous les utilisateurs du système';
--- oustazs IS 'Table des enseignants (Oustazs)';
--- talibes IS 'Table des élèves (Talibés)';
--- sourates IS 'Table des Sourates du Coran';
--- versets IS 'Table des versets (Ayat) de chaque Sourate';
--- progressions IS 'Table de suivi de la progression des Talibés';
--- sessions_recitation IS 'Table des sessions de récitation';
--- groupes IS 'Table des groupes de Talibés';
--- groupes_talibes IS 'Table de liaison entre Groupes et Talibés';
--- media IS 'Table des fichiers média (audio, vidéo, documents)';
--- messages IS 'Table des messages entre utilisateurs';
--- message_destinataires IS 'Table des destinataires de messages';
--- journal_activite IS 'Table de traçabilité des activités utilisateurs';

-- Fin du script V1__Initial_Schema.sql