-- Vx__add_lu_to_messages_destinataires.sql
DO $$
BEGIN
    IF NOT EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema='public'
      AND table_name='messages_destinataires'
      AND column_name='lu'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires ADD COLUMN lu BOOLEAN';
EXECUTE 'UPDATE public.messages_destinataires SET lu = FALSE WHERE lu IS NULL';
EXECUTE 'ALTER TABLE public.messages_destinataires ALTER COLUMN lu SET NOT NULL';
END IF;
END$$;
