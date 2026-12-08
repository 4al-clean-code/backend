CREATE TABLE IF NOT EXISTS card (
    id               TEXT PRIMARY KEY,
    owner_id         TEXT NOT NULL,
    module           TEXT NOT NULL,
    metric_code      TEXT NOT NULL,
    threshold        TEXT NOT NULL,
    level            TEXT NOT NULL,
    last_review_date TEXT
);

CREATE TABLE IF NOT EXISTS card_tag (
    card_id TEXT NOT NULL REFERENCES card (id) ON DELETE CASCADE,
    tag     TEXT NOT NULL,
    PRIMARY KEY (card_id, tag)
);

CREATE TABLE IF NOT EXISTS review_session (
    session_date TEXT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS review_session_card (
    session_date TEXT    NOT NULL REFERENCES review_session (session_date),
    card_id      TEXT    NOT NULL REFERENCES card (id),
    position     INTEGER NOT NULL,
    reviewed     INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (session_date, card_id)
);
