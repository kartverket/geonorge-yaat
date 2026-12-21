CREATE TABLE organisation (
    id        uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    orgnumber text NOT NULL UNIQUE
);

CREATE TABLE data_organisation (
    data_id         uuid NOT NULL REFERENCES data (id),
    organisation_id uuid NOT NULL REFERENCES organisation (id),
    PRIMARY KEY (data_id, organisation_id)
);

CREATE INDEX data_organisation_organisation_id_idx ON data_organisation (organisation_id);
