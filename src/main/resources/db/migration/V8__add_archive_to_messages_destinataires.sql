-- Ajoute la colonne 'archive' si elle n'existe pas déjà (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = 'public'
      AND table_name = 'messages_destinataires'
      AND column_name = 'archive'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN archive BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET archive = FALSE WHERE archive IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN archive SET NOT NULL';
END IF;
END$$;
