-- Auto-generated alignment migration for table 'medias' and daaras.version
-- This script is idempotent and safe for PostgreSQL

DO $$
BEGIN
  IF to_regclass('public.media') IS NOT NULL AND to_regclass('public.medias') IS NULL THEN
    EXECUTE 'ALTER TABLE public.media RENAME TO medias';
  END IF;
END$$;

CREATE TABLE IF NOT EXISTS public.medias (
  id               BIGSERIAL PRIMARY KEY,
  nom              VARCHAR(255) NOT NULL,
  chemin_fichier   VARCHAR(500) NOT NULL,
  type             VARCHAR(20)  NOT NULL,
  taille           BIGINT,
  content_type     VARCHAR(100),
  date_upload      TIMESTAMP NOT NULL DEFAULT NOW(),
  description      TEXT,
  public_access    BOOLEAN NOT NULL DEFAULT FALSE,
  duree_secondes   INTEGER,
  largeur          INTEGER,
  hauteur          INTEGER,
  thumbnail_url    VARCHAR(200),
  proprietaire_id  BIGINT,
  version          BIGINT NOT NULL DEFAULT 0,
  archive          BOOLEAN NOT NULL DEFAULT FALSE
);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='nom') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN nom VARCHAR(255)';
    UPDATE public.medias SET nom = COALESCE(nom, 'inconnu');
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN nom SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='chemin_fichier') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN chemin_fichier VARCHAR(500)';
    UPDATE public.medias SET chemin_fichier = COALESCE(chemin_fichier, '/unknown');
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN chemin_fichier SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='type') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN type VARCHAR(20)';
    UPDATE public.medias SET type = COALESCE(type, 'IMAGE');
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN type SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='taille') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN taille BIGINT';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='content_type') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN content_type VARCHAR(100)';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='date_upload') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN date_upload TIMESTAMP';
    UPDATE public.medias SET date_upload = NOW() WHERE date_upload IS NULL;
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN date_upload SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='description') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN description TEXT';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='public_access') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN public_access BOOLEAN';
    UPDATE public.medias SET public_access = FALSE WHERE public_access IS NULL;
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN public_access SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='duree_secondes') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN duree_secondes INTEGER';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='largeur') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN largeur INTEGER';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='hauteur') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN hauteur INTEGER';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='thumbnail_url') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN thumbnail_url VARCHAR(200)';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='proprietaire_id') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN proprietaire_id BIGINT';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='version') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN version BIGINT';
    UPDATE public.medias SET version = 0 WHERE version IS NULL;
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN version SET NOT NULL';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='medias' AND column_name='archive') THEN
    EXECUTE 'ALTER TABLE public.medias ADD COLUMN archive BOOLEAN';
    UPDATE public.medias SET archive = FALSE WHERE archive IS NULL;
    EXECUTE 'ALTER TABLE public.medias ALTER COLUMN archive SET NOT NULL';
  END IF;
END$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_class c WHERE c.relkind='i' AND c.relname='idx_media_proprietaire') THEN
    EXECUTE 'CREATE INDEX idx_media_proprietaire ON public.medias(proprietaire_id)';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_class c WHERE c.relkind='i' AND c.relname='idx_media_type') THEN
    EXECUTE 'CREATE INDEX idx_media_type ON public.medias(type)';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_class c WHERE c.relkind='i' AND c.relname='idx_media_date') THEN
    EXECUTE 'CREATE INDEX idx_media_date ON public.medias(date_upload)';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_class c WHERE c.relkind='i' AND c.relname='idx_media_nom') THEN
    EXECUTE 'CREATE INDEX idx_media_nom ON public.medias(nom)';
  END IF;
END$$;

-- Ensure daaras.version column exists (for optimistic locking)
DO $$
BEGIN
  IF to_regclass('public.daaras') IS NOT NULL THEN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='daaras' AND column_name='version') THEN
      EXECUTE 'ALTER TABLE public.daaras ADD COLUMN version BIGINT';
      EXECUTE 'UPDATE public.daaras SET version = 0 WHERE version IS NULL';
      EXECUTE 'ALTER TABLE public.daaras ALTER COLUMN version SET NOT NULL';
    END IF;
  END IF;
END$$;