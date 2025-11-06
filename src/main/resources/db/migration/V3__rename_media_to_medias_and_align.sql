-- 1) Renommer la table si elle existe encore en singulier
DO $$
BEGIN
    IF to_regclass('public.media') IS NOT NULL
     AND to_regclass('public.medias') IS NULL THEN
    EXECUTE 'ALTER TABLE public.media RENAME TO medias';
END IF;
END$$;

-- 2) Créer la table si elle n’existe pas (en cas d’install propre)
CREATE TABLE IF NOT EXISTS public.medias (
                                             id             BIGSERIAL PRIMARY KEY,
                                             nom            VARCHAR(255) NOT NULL,
                                             type           VARCHAR(100),                -- ajuste si tu utilises un Enum mappé par String
                                             date_upload    TIMESTAMP,                   -- ajuste si ZonedDateTime/OffsetDateTime
                                             proprietaire_id BIGINT,                     -- FK optionnelle : on indexe déjà
                                             version        BIGINT NOT NULL DEFAULT 0    -- pour @Version si présent dans BaseEntity
);

-- 3) Colonnes manquantes (si la table existait déjà sans certaines colonnes)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name='medias' AND column_name='nom') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN nom VARCHAR(255) NOT NULL';
END IF;

IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name='medias' AND column_name='type') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN type VARCHAR(100)';
END IF;

IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name='medias' AND column_name='date_upload') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN date_upload TIMESTAMP';
END IF;

IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name='medias' AND column_name='proprietaire_id') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN proprietaire_id BIGINT';
END IF;

IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name='medias' AND column_name='version') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN version BIGINT NOT NULL DEFAULT 0';
END IF;
END$$;

-- 4) Index (noms identiques à ceux dans l’annotation)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                 WHERE c.relkind='i' AND c.relname='idx_media_proprietaire') THEN
    EXECUTE 'CREATE INDEX idx_media_proprietaire ON public.medias(proprietaire_id)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                 WHERE c.relkind='i' AND c.relname='idx_media_type') THEN
    EXECUTE 'CREATE INDEX idx_media_type ON public.medias(type)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                 WHERE c.relkind='i' AND c.relname='idx_media_date') THEN
    EXECUTE 'CREATE INDEX idx_media_date ON public.medias(date_upload)';
END IF;

IF NOT EXISTS (SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
                 WHERE c.relkind='i' AND c.relname='idx_media_nom') THEN
    EXECUTE 'CREATE INDEX idx_media_nom ON public.medias(nom)';
END IF;
END$$;

-- 5) (Optionnel) Clé étrangère si tu as l’info (remplace la table cible)
-- ALTER TABLE public.medias
--   ADD CONSTRAINT fk_medias_proprietaire
--   FOREIGN KEY (proprietaire_id) REFERENCES users(id);
