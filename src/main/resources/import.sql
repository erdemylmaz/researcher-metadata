-- Insert HR Specialist
INSERT INTO users
    (id, created_date, modified_date, email, password_encoded, role)
VALUES
    ('4e693843-d09c-4a12-a34d-d86661b344fc', now(), now(), 'hr001@researcher.com', '$2a$10$mKMnKIW.xd3WpfLW/37yTu4id/sQh6kMu1KZATpY.0YRjP/MHOYdi', 'HR_SPECIALIST');

-- Insert Editor
INSERT INTO users
(id, created_date, modified_date, email, password_encoded, role)
VALUES
    ('19afa422-7c45-4e92-81b6-c9e07af1950c', now(), now(), 'editor001@researcher.com', '$2a$10$PfaqoTbXE.3gbazW1ggYd.llRjo7RIhS4055vP2aatZ1Zf8d.zRaq', 'EDITOR');
