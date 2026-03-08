-- Create categories table for stream categorization
CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL UNIQUE,
                            description VARCHAR(500),
                            icon_url VARCHAR(255),
                            stream_count INTEGER DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index for category name lookups
CREATE INDEX idx_category_name ON categories(name);

-- Insert default categories
INSERT INTO categories (name, description, stream_count, created_at) VALUES
                                                                         ('Gaming', 'Video game streams and gaming content', 0, CURRENT_TIMESTAMP),
                                                                         ('Music & Performing Arts', 'Musical performances, concerts, and live music', 0, CURRENT_TIMESTAMP),
                                                                         ('Creative', 'Art, crafts, design, and creative projects', 0, CURRENT_TIMESTAMP),
                                                                         ('Just Chatting', 'Conversations, Q&A, and casual hangouts', 0, CURRENT_TIMESTAMP),
                                                                         ('Science & Technology', 'Tech reviews, coding, science experiments', 0, CURRENT_TIMESTAMP),
                                                                         ('Sports & Fitness', 'Workouts, sports commentary, fitness routines', 0, CURRENT_TIMESTAMP),
                                                                         ('Food & Drink', 'Cooking, baking, food reviews, and tastings', 0, CURRENT_TIMESTAMP),
                                                                         ('Travel & Outdoors', 'Travel vlogs, hiking, outdoor adventures', 0, CURRENT_TIMESTAMP),
                                                                         ('Education', 'Tutorials, lessons, educational content', 0, CURRENT_TIMESTAMP),
                                                                         ('Talk Shows & Podcasts', 'Interviews, discussions, podcast recordings', 0, CURRENT_TIMESTAMP);