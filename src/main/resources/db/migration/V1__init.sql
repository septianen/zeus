CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE works (
    id            UUID        PRIMARY KEY,
    title         TEXT        NOT NULL,
    description   TEXT        NOT NULL,
    category      TEXT        NOT NULL CHECK (category IN ('PAINTING', 'SONG', 'MUSIC_VIDEO', 'ANDROID_APP')),
    created_date  DATE        NOT NULL,
    thumbnail_url TEXT,
    video_url     TEXT,
    inserted_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE work_screenshots (
    work_id  UUID NOT NULL REFERENCES works (id) ON DELETE CASCADE,
    position INT  NOT NULL,
    url      TEXT NOT NULL,
    PRIMARY KEY (work_id, position)
);

CREATE INDEX idx_works_category     ON works (category);
CREATE INDEX idx_works_created_date ON works (created_date DESC);
CREATE INDEX idx_works_title_trgm   ON works USING gin (title gin_trgm_ops);
