-- Create tags table
CREATE TABLE tags (
                      id BIGSERIAL PRIMARY KEY,
                      name VARCHAR(50) NOT NULL UNIQUE,
                      description VARCHAR(200),
                      usage_count INTEGER NOT NULL DEFAULT 0,
                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                      updated_at TIMESTAMP
);

-- Create stream_tags join table (many-to-many relationship)
CREATE TABLE stream_tags (
                             id BIGSERIAL PRIMARY KEY,
                             stream_id BIGINT NOT NULL REFERENCES streams(id) ON DELETE CASCADE,
                             tag_id BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             UNIQUE(stream_id, tag_id)
);

-- Create indexes for performance
CREATE INDEX idx_tags_name ON tags(name);
CREATE INDEX idx_tags_usage_count ON tags(usage_count DESC);
CREATE INDEX idx_stream_tags_stream_id ON stream_tags(stream_id);
CREATE INDEX idx_stream_tags_tag_id ON stream_tags(tag_id);

-- Insert some popular default tags
INSERT INTO tags (name, description, usage_count) VALUES
                                                      ('Gaming', 'Gaming related content', 0),
                                                      ('Esports', 'Competitive gaming and esports', 0),
                                                      ('IRL', 'In Real Life streams', 0),
                                                      ('Music', 'Music performances and DJ sets', 0),
                                                      ('Art', 'Digital art and creative content', 0),
                                                      ('Educational', 'Tutorial and educational content', 0),
                                                      ('Chatting', 'Just chatting with viewers', 0),
                                                      ('Speedrun', 'Speedrunning games', 0),
                                                      ('FPS', 'First-person shooter games', 0),
                                                      ('RPG', 'Role-playing games', 0),
                                                      ('Strategy', 'Strategy games', 0),
                                                      ('MOBA', 'Multiplayer Online Battle Arena', 0),
                                                      ('Minecraft', 'Minecraft gameplay', 0),
                                                      ('Fortnite', 'Fortnite gameplay', 0),
                                                      ('Valorant', 'Valorant gameplay', 0);