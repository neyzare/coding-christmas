-- Unicité du pseudo sans tenir compte de la casse, garantie par la base :
-- sans elle, deux inscriptions simultanées « Bob » et « bob » passaient toutes les deux,
-- puis la connexion de l'un comme de l'autre plantait (deux résultats pour un seul pseudo).
ALTER TABLE app_user ADD COLUMN username_key VARCHAR(32);
UPDATE app_user SET username_key = LOWER(username);
ALTER TABLE app_user ALTER COLUMN username_key SET NOT NULL;
ALTER TABLE app_user ADD CONSTRAINT uk_app_user_username_key UNIQUE (username_key);
