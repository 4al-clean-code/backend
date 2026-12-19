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
    owner_id     TEXT NOT NULL,
    session_date TEXT NOT NULL,
    PRIMARY KEY (owner_id, session_date)
);

CREATE TABLE IF NOT EXISTS review_session_card (
    owner_id     TEXT    NOT NULL,
    session_date TEXT    NOT NULL,
    card_id      TEXT    NOT NULL REFERENCES card (id),
    position     INTEGER NOT NULL,
    reviewed     INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (owner_id, session_date, card_id),
    FOREIGN KEY (owner_id, session_date) REFERENCES review_session (owner_id, session_date)
);
