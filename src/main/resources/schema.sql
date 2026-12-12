CREATE TABLE IF NOT EXISTS snapshots (category VARCHAR(40) NOT NULL, player_id BIGINT NOT NULL, username VARCHAR(100) NOT NULL, rating INT NOT NULL, player_rank INT NOT NULL, captured_at BIGINT NOT NULL, PRIMARY KEY(category, player_id, captured_at));
CREATE TABLE IF NOT EXISTS api_cache (cache_key VARCHAR(200) PRIMARY KEY, payload LONGTEXT NOT NULL, fetched_at BIGINT NOT NULL);
