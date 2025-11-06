-- Ajoute la colonne 'favori' si absente (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema='public'
      AND table_name='messages_destinataires'
      AND column_name='favori'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN favori BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET favori = FALSE WHERE favori IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN favori SET NOT NULL';
END IF;
END$$;
