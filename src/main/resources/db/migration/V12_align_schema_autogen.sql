-- =====================================================================
-- Alignment Migration (PostgreSQL) - Idempotent
-- Couvre :
--  - messages_destinataires : table + colonnes (lu, archive, favori, date_reception, date_lecture) + index
--  - groupes_talibes       : table de jointure (sans date_ajout) + index
--  - daaras.version         : ajout si manquante
--  - medias.archive         : ajout si manquante + index conformes à l'entité Media
-- =====================================================================

-- (Optionnel) forcer le schéma par défaut
-- SET search_path TO public;

-----------------------------------------------------------------------
-- 1) TABLE messages_destinataires (clé composite message_id + destinataire_id)
-----------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.messages_destinataires (
                                                             message_id      BIGINT NOT NULL,
                                                             destinataire_id BIGINT NOT NULL,
                                                             lu              BOOLEAN NOT NULL DEFAULT FALSE,
                                                             date_reception  TIMESTAMP NULL,
                                                             date_lecture    TIMESTAMP NULL,
                                                             archive         BOOLEAN NOT NULL DEFAULT FALSE,
                                                             favori          BOOLEAN NOT NULL DEFAULT FALSE,
                                                             CONSTRAINT pk_messages_destinataires PRIMARY KEY (message_id, destinataire_id)
);

-- Colonnes manquantes (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='messages_destinataires' AND column_name='lu'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN lu BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET lu = FALSE WHERE lu IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN lu SET NOT NULL';
END IF;

IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='messages_destinataires' AND column_name='archive'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN archive BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET archive = FALSE WHERE archive IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN archive SET NOT NULL';
END IF;

IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='messages_destinataires' AND column_name='favori'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN favori BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET favori = FALSE WHERE favori IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN favori SET NOT NULL';
END IF;

IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='messages_destinataires' AND column_name='date_reception'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN date_reception TIMESTAMP';
END IF;

IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='messages_destinataires' AND column_name='date_lecture'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN date_lecture TIMESTAMP';
END IF;
END$$;

-- Index (conformes à l’entité)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_msg_dest_message') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_message ON public.messages_destinataires(message_id)';
END IF;
IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_msg_dest_destinataire') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_destinataire ON public.messages_destinataires(destinataire_id)';
END IF;
IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_msg_dest_lu') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_lu ON public.messages_destinataires(lu)';
END IF;
IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_msg_dest_date_lecture') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_date_lecture ON public.messages_destinataires(date_lecture)';
END IF;
END$$;

-----------------------------------------------------------------------
-- 2) TABLE de jointure groupes_talibes (ManyToMany) - sans date_ajout
-----------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.groupes_talibes (
                                                      groupe_id BIGINT NOT NULL,
                                                      talibe_id BIGINT NOT NULL,
                                                      CONSTRAINT pk_groupes_talibes PRIMARY KEY (groupe_id, talibe_id)
);

-- S’assurer que les colonnes existent (si la table existait partiellement)
DO $$
BEGIN
    IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='groupes_talibes' AND column_name='groupe_id'
  ) THEN
    EXECUTE 'ALTER TABLE public.groupes_talibes ADD COLUMN groupe_id BIGINT NOT NULL';
END IF;

IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='groupes_talibes' AND column_name='talibe_id'
  ) THEN
    EXECUTE 'ALTER TABLE public.groupes_talibes ADD COLUMN talibe_id BIGINT NOT NULL';
END IF;
END$$;

-- Index de jointure (alignés sur les annotations)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_groupe_talibe_groupe') THEN
    EXECUTE 'CREATE INDEX idx_groupe_talibe_groupe ON public.groupes_talibes(groupe_id)';
END IF;
IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_groupe_talibe_talibe') THEN
    EXECUTE 'CREATE INDEX idx_groupe_talibe_talibe ON public.groupes_talibes(talibe_id)';
END IF;
END$$;

-- (Optionnel) FK si les tables existent et s’appellent bien 'groupes' et 'talibes'
-- DO $$
-- BEGIN
--   IF to_regclass('public.groupes') IS NOT NULL AND NOT EXISTS (
--     SELECT 1 FROM information_schema.table_constraints
--     WHERE table_schema='public' AND table_name='groupes_talibes' AND constraint_name='fk_gt_groupe'
--   ) THEN
--     EXECUTE 'ALTER TABLE public.groupes_talibes
--              ADD CONSTRAINT fk_gt_groupe FOREIGN KEY (groupe_id) REFERENCES public.groupes(id)';
--   END IF;
--
--   IF to_regclass('public.talibes') IS NOT NULL AND NOT EXISTS (
--     SELECT 1 FROM information_schema.table_constraints
--     WHERE table_schema='public' AND table_name='groupes_talibes' AND constraint_name='fk_gt_talibe'
--   ) THEN
--     EXECUTE 'ALTER TABLE public.groupes_talibes
--              ADD CONSTRAINT fk_gt_talibe FOREIGN KEY (talibe_id) REFERENCES public.talibes(id)';
--   END IF;
-- END$$;

-----------------------------------------------------------------------
-- 3) DAARAS.version (pour @Version ou base entity)
-----------------------------------------------------------------------
DO $$
BEGIN
    IF to_regclass('public.daaras') IS NOT NULL AND NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='daaras' AND column_name='version'
  ) THEN
    EXECUTE 'ALTER TABLE public.daaras ADD COLUMN version BIGINT';
EXECUTE 'UPDATE public.daaras SET version = 0 WHERE version IS NULL';
EXECUTE 'ALTER TABLE public.daaras ALTER COLUMN version SET NOT NULL';
END IF;
END$$;

-----------------------------------------------------------------------
-- 4) MEDIAS.archive (+ index de l’entité Media)
-----------------------------------------------------------------------
DO $$
BEGIN
    IF to_regclass('public.medias') IS NOT NULL AND NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema='public' AND table_name='medias' AND column_name='archive'
  ) THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN archive BOOLEAN';
EXECUTE 'UPDATE public.medias SET archive = FALSE WHERE archive IS NULL';
EXECUTE 'ALTER TABLE public.medias ALTER COLUMN archive SET NOT NULL';
END IF;
END$$;

-- Index déclarés sur Media (si la table existe)
DO $$
BEGIN
    IF to_regclass('public.medias') IS NOT NULL THEN
    IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_media_proprietaire') THEN
      EXECUTE 'CREATE INDEX idx_media_proprietaire ON public.medias(proprietaire_id)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_media_type') THEN
      EXECUTE 'CREATE INDEX idx_media_type ON public.medias(type)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_media_date') THEN
      EXECUTE 'CREATE INDEX idx_media_date ON public.medias(date_upload)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname='idx_media_nom') THEN
      EXECUTE 'CREATE INDEX idx_media_nom ON public.medias(nom)';
END IF;
END IF;
END$$;

-----------------------------------------------------------------------
-- 5) (Optionnel) Vous pouvez ajouter ici d’autres alignements similaires
--    en recopiant les blocs ci-dessus pour d'autres tables/colonnes/index.
-----------------------------------------------------------------------

-- Fin du script
