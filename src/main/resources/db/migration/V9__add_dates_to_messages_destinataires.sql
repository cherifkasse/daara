-- Ajoute les colonnes de dates manquantes sur messages_destinataires (idempotent)
DO $$
BEGIN
    -- date_reception (nullable dans l'entité)
    IF NOT EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema='public'
      AND table_name='messages_destinataires'
      AND column_name='date_reception'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN date_reception TIMESTAMP';
END IF;

-- (optionnel) date_lecture aussi, pour éviter une prochaine erreur si absente
IF NOT EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema='public'
      AND table_name='messages_destinataires'
      AND column_name='date_lecture'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN date_lecture TIMESTAMP';
END IF;
END$$;
