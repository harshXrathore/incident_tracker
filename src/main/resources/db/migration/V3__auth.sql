ALTER TABLE users ADD COLUMN password_hash VARCHAR(100);
ALTER TABLE incident_history ADD COLUMN changed_by INT REFERENCES users(id);
