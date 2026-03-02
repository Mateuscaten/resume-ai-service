CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
CREATE TYPE summary_origin AS ENUM ('MANUAL', 'FILE', 'TOPIC');

CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    role user_role NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE discipline (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE lesson (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    discipline_id UUID NOT NULL REFERENCES discipline(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    lesson_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE summary (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    lesson_id UUID NOT NULL UNIQUE REFERENCES lesson(id) ON DELETE CASCADE,
    title VARCHAR(255),
    content TEXT NOT NULL,
    origin summary_origin NOT NULL,
    size_chars INT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE tag (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    CONSTRAINT ck_tag_name_lowercase CHECK (name = lower(name)),
    CONSTRAINT uq_tag_user_name UNIQUE (user_id, name)
);

CREATE TABLE summary_tag (
    summary_id UUID NOT NULL REFERENCES summary(id) ON DELETE CASCADE,
    tag_id UUID NOT NULL REFERENCES tag(id) ON DELETE CASCADE,
    PRIMARY KEY (summary_id, tag_id)
);

CREATE INDEX idx_app_user_username ON app_user(username);
CREATE INDEX idx_discipline_user_id ON discipline(user_id);
CREATE INDEX idx_lesson_user_id ON lesson(user_id);
CREATE INDEX idx_lesson_discipline_id ON lesson(discipline_id);
CREATE INDEX idx_summary_user_id ON summary(user_id);
CREATE INDEX idx_summary_created_at ON summary(created_at DESC);
CREATE INDEX idx_summary_size_chars ON summary(size_chars DESC);
CREATE INDEX idx_summary_origin ON summary(origin);
CREATE INDEX idx_tag_user_id ON tag(user_id);
CREATE INDEX idx_summary_tag_tag_id ON summary_tag(tag_id);
CREATE INDEX idx_summary_fts ON summary USING gin (
    to_tsvector('simple', coalesce(title, '') || ' ' || coalesce(content, ''))
);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_app_user_updated_at
BEFORE UPDATE ON app_user
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_discipline_updated_at
BEFORE UPDATE ON discipline
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_lesson_updated_at
BEFORE UPDATE ON lesson
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

CREATE TRIGGER trg_summary_updated_at
BEFORE UPDATE ON summary
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

INSERT INTO app_user (username, password_hash, role, active)
VALUES ('mateus', '$2y$12$qGhR8g.KcYJaYrweywhvMOwdX4f/YKziDQHUFGmIiBrb6vUqrXC6G', 'ADMIN', TRUE)
ON CONFLICT (username) DO NOTHING;
