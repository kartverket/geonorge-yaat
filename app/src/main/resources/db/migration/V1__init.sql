CREATE TABLE policy (
    id   uuid PRIMARY KEY,
    name text NOT NULL
);

CREATE TABLE data (
    id   uuid PRIMARY KEY,
    name text NOT NULL
);

CREATE TABLE metadata (
    id uuid PRIMARY KEY
);

CREATE TABLE protection_rule (
    id          uuid PRIMARY KEY,
    policy_id   uuid NOT NULL REFERENCES policy (id),
    data_id     uuid REFERENCES data (id),
    metadata_id uuid NOT NULL REFERENCES metadata (id)
);

CREATE INDEX protection_rule_policy_id_idx ON protection_rule (policy_id);
CREATE INDEX protection_rule_data_id_idx ON protection_rule (data_id);
CREATE INDEX protection_rule_metadata_id_idx ON protection_rule (metadata_id);
