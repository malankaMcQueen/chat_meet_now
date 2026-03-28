-- ==============================
-- CHAT ROOM
-- ==============================

CREATE TABLE chat_room (
                           id BIGSERIAL PRIMARY KEY,
                           event_id BIGINT NOT NULL UNIQUE,
                           created_at TIMESTAMP NOT NULL,
                           last_message_at TIMESTAMP,
                            organizer_id BIGINT
);

CREATE INDEX idx_chat_room_last_message_at
    ON chat_room (last_message_at DESC);


-- ==============================
-- CHAT MEMBER
-- ==============================

CREATE TABLE chat_member (
                             id BIGSERIAL PRIMARY KEY,
                             chat_room_id BIGINT NOT NULL,
                             user_id BIGINT NOT NULL,
                             last_read_message_id BIGINT DEFAULT 0,
                             joined_at TIMESTAMP NOT NULL,

                             CONSTRAINT fk_chat_member_chat
                                 FOREIGN KEY (chat_room_id)
                                     REFERENCES chat_room(id)
                                     ON DELETE CASCADE
);

-- уникальность: один пользователь один раз в чате
CREATE UNIQUE INDEX uq_chat_member_chat_user
    ON chat_member (chat_room_id, user_id);

-- быстрый поиск всех чатов пользователя
CREATE INDEX idx_chat_member_user
    ON chat_member (user_id);


-- ==============================
-- MESSAGE
-- ==============================

CREATE TABLE message (
                         id BIGSERIAL PRIMARY KEY,
                         chat_room_id BIGINT NOT NULL,
                         sender_id BIGINT NOT NULL,
                         content TEXT NOT NULL,
                         created_at TIMESTAMP NOT NULL,

                         CONSTRAINT fk_message_chat
                             FOREIGN KEY (chat_room_id)
                                 REFERENCES chat_room(id)
                                 ON DELETE CASCADE
);

-- быстрый поиск сообщений чата
CREATE INDEX idx_message_chat_created
    ON message (chat_room_id, created_at DESC);

-- для unread count
CREATE INDEX idx_message_chat_id_id
    ON message (chat_room_id, id);

-- CREATE TABLE IF NOT EXISTS chat.chat_rooms (
--     id BIGSERIAL PRIMARY KEY,
--     first_user_id UUID,
--     second_user_id UUID,
--     time_created TIMESTAMP,
--     time_last_update TIMESTAMP
-- );
--
-- CREATE TABLE IF NOT EXISTS chat.messages (
--     id BIGSERIAL PRIMARY KEY,
--     chat_room_id BIGINT REFERENCES chat.chat_rooms(id) ON DELETE CASCADE,
--     sender_id UUID,
--     time TIMESTAMP,
--     status SMALLINT,
--     content VARCHAR(255)
-- );