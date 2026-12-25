INSERT INTO app_role (code) VALUES ('CUSTOMER') ON CONFLICT (code) DO NOTHING;

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM app_user u
CROSS JOIN app_role r
WHERE r.code = 'CUSTOMER'
  AND NOT EXISTS (SELECT 1 FROM user_role existing_role WHERE existing_role.user_id = u.id)
ON CONFLICT DO NOTHING;

ALTER TABLE inventory_movement
    ADD COLUMN admin_note VARCHAR(240);
