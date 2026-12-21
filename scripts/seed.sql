INSERT INTO organisation (orgnumber)
SELECT jsonb_array_elements_text(doc -> 'organisations') FROM seed
ON CONFLICT DO NOTHING;

INSERT INTO policy (name)
SELECT p ->> 'name' FROM seed CROSS JOIN LATERAL jsonb_array_elements(doc -> 'policies') p
WHERE NOT EXISTS (SELECT 1 FROM policy WHERE name = p ->> 'name');

INSERT INTO data (name)
SELECT d ->> 'name' FROM seed CROSS JOIN LATERAL jsonb_array_elements(doc -> 'data') d
WHERE NOT EXISTS (SELECT 1 FROM data WHERE name = d ->> 'name');

INSERT INTO metadata (id)
SELECT (jsonb_array_elements_text(doc -> 'metadata'))::uuid FROM seed
ON CONFLICT DO NOTHING;

INSERT INTO data_organisation (data_id, organisation_id)
SELECT d.id, o.id
FROM seed
CROSS JOIN LATERAL jsonb_array_elements(doc -> 'data') e
CROSS JOIN LATERAL jsonb_array_elements_text(e -> 'organisations') n
JOIN data d ON d.name = e ->> 'name'
JOIN organisation o ON o.orgnumber = n
ON CONFLICT DO NOTHING;

INSERT INTO protection_rule (policy_id, data_id, metadata_id)
SELECT p.id, d.id, (r ->> 'metadata')::uuid
FROM seed
CROSS JOIN LATERAL jsonb_array_elements(doc -> 'protectionRules') r
JOIN policy p ON p.name = r ->> 'policy'
LEFT JOIN data d ON d.name = r ->> 'data'
WHERE NOT EXISTS (
    SELECT 1 FROM protection_rule x
    WHERE x.policy_id = p.id
      AND x.data_id IS NOT DISTINCT FROM d.id
      AND x.metadata_id = (r ->> 'metadata')::uuid
);
