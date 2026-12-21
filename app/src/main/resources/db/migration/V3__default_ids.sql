ALTER TABLE policy ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE data ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE protection_rule ALTER COLUMN id SET DEFAULT gen_random_uuid();
