-- Part 1: Config-driven Rebrand of Tenant 1 to The National Institute of Engineering, Mysuru (Demo)
UPDATE tenants
SET name = 'The National Institute of Engineering, Mysuru'
WHERE slug = 'die';
