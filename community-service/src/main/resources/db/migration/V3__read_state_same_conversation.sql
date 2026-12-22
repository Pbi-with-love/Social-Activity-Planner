-- read_state.last_read_message_id may only point to a message of the same conversation
-- Uses message_conversation_id_id_key from V2

ALTER TABLE social_activity.read_state
  DROP CONSTRAINT read_state_last_read_message_id_fkey,
  ADD CONSTRAINT read_state_last_read_message_fkey
    FOREIGN KEY (conversation_id, last_read_message_id)
    REFERENCES social_activity.message (conversation_id, id)
    ON DELETE SET NULL (last_read_message_id);
