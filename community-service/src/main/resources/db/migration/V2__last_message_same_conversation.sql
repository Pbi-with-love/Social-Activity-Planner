-- conversation.last_message_id may only point to a message of the same conversation

-- Replaces the (conversation_id, id DESC) index: a unique index can be read backwards for "newest first"
ALTER TABLE social_activity.message
  ADD CONSTRAINT message_conversation_id_id_key UNIQUE (conversation_id, id);
DROP INDEX social_activity.message_conversation_id_id_idx;

ALTER TABLE social_activity.conversation
  DROP CONSTRAINT conversation_last_message_id_fkey,
  ADD CONSTRAINT conversation_last_message_fkey
    FOREIGN KEY (id, last_message_id)
    REFERENCES social_activity.message (conversation_id, id)
    ON DELETE SET NULL (last_message_id);
