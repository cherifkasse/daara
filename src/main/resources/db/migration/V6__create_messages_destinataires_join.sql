-- Crée une table de jointure idempotente messages_destinataires
CREATE TABLE IF NOT EXISTS public.messages_destinataires (
                                                             message_id       BIGINT NOT NULL,
                                                             destinataire_id  BIGINT NOT NULL,
                                                             est_lu           BOOLEAN NOT NULL DEFAULT FALSE,
                                                             date_envoi       TIMESTAMP NOT NULL DEFAULT NOW(),
                                                             date_lecture     TIMESTAMP,
                                                             PRIMARY KEY (message_id, destinataire_id)
);

-- Index utiles
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'idx_msg_dest_message') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_message ON public.messages_destinataires(message_id)';
END IF;
IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'idx_msg_dest_destinataire') THEN
    EXECUTE 'CREATE INDEX idx_msg_dest_destinataire ON public.messages_destinataires(destinataire_id)';
END IF;
END$$;

-- Contraintes FK (ajuste les tables cibles !)
-- Remplace 'messages(id)' et 'users(id)' si tes noms diffèrent
DO $$
BEGIN
    IF NOT EXISTS (
      SELECT 1 FROM information_schema.table_constraints
      WHERE table_name='messages_destinataires' AND constraint_name='fk_msg_dest_message'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires
             ADD CONSTRAINT fk_msg_dest_message
             FOREIGN KEY (message_id) REFERENCES messages(id)';
END IF;

IF NOT EXISTS (
      SELECT 1 FROM information_schema.table_constraints
      WHERE table_name='messages_destinataires' AND constraint_name='fk_msg_dest_destinataire'
  ) THEN
    EXECUTE 'ALTER TABLE public.messages_destinataires
             ADD CONSTRAINT fk_msg_dest_destinataire
             FOREIGN KEY (destinataire_id) REFERENCES users(id)';
END IF;
END$$;
