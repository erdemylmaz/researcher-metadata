INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('5eda4acb-6637-45c9-884e-789dbd6c7ee7', now(), now(), 'job_applicant001@researcher.com',
        '$2a$10$pLF2wMjF0WBPULy0NoRZ6ee0WT9zpDeX42cymLowzPAUwbkpBEpjm', 'JOB_APPLICANT');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('57ec4df2-2ca3-45cc-9c2e-9e6507855530', now(), now(), 'job_applicant002@researcher.com',
        '$2a$10$OVtgq9EDiuBRwewma3Pya.2KW9I02N2XpR4mCRVPfx56fYstogPJ6', 'JOB_APPLICANT');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('71c30044-023c-4496-9c05-b3af953dd340', now(), now(), 'job_applicant003@researcher.com',
        '$2a$10$WO6bCVwwW2v/rOa8OZoROObYAXkcphADtGl3ATXrRA6d60g0O29U2', 'JOB_APPLICANT');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('3ea6f600-8178-4df8-a3d7-f0e86d0f18b1', now(), now(), 'hr_specialist001@researcher.com',
        '$2a$10$fFJpivwyw5VtIjBTDVZeuu7GOIeNKPgEZvmZHMhaI5o5JZY6M5mXm', 'HR_SPECIALIST');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('242f2209-2424-401d-b60e-8a76390f0b81', now(), now(), 'hr_specialist002@researcher.com',
        '$2a$10$4Rm5jPc67meLopvu0hc2ge05dr8rMbkP4xbHaUeGYac714wj8nyhK', 'HR_SPECIALIST');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('2e137400-e174-4043-bf2c-809cfa88f52d', now(), now(), 'hr_specialist003@researcher.com',
        '$2a$10$xC3X8pWGKNGw8CNt1vPAEOmFFZhaatmF9eot.db1B4JxEgR6mjNLO', 'HR_SPECIALIST');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('4b51191c-e23a-43e6-84e3-effb7bbf0d63', now(), now(), 'researcher001@researcher.com',
        '$2a$10$PdafP3KJZT2.lDX2NszMkeMEpOYGT/BgnOVzBEe8myroisE3/QzbK', 'RESEARCHER');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('da4da21d-b7b8-40ef-82b4-7320a007e6d2', now(), now(), 'researcher002@researcher.com',
        '$2a$10$We12wLbEVeMTcixk/hr72e/rAQ1Ufu1fMG979vcYMLbudmPpu0wg2', 'RESEARCHER');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('4c706651-1f32-492c-a9ff-842be6343319', now(), now(), 'researcher003@researcher.com',
        '$2a$10$/QDweDZftyp6xCVpt87vG.Q02N1h3BHPpOOV/gVw/8djQEUERd4Oq', 'RESEARCHER');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('b6df50f0-71c9-40b9-ba74-727524262c4d', now(), now(), 'editor001@researcher.com',
        '$2a$10$YqC/9EszngYVxSgds/Im/.pC6QDQqPNS8L9UC0uFIAP/tFz.s/xRe', 'EDITOR');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('fe6b317b-9c35-47ef-9a5c-789c2f9313a5', now(), now(), 'editor002@researcher.com',
        '$2a$10$2ni.CXCGNOZKP/kWjoHbauFuptNzv5ZkdgjaEf3nluONkDDRfa2i.', 'EDITOR');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('34361cf1-b517-487c-a3ef-61d9a8ec3117', now(), now(), 'editor003@researcher.com',
        '$2a$10$ANLi9XB9mqJg4QY9FNNcvOst4YSKkAsFv48dw/CK6SnPZlvglkaZm', 'EDITOR');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('fb6a7ab8-9eb3-449c-94ec-31478beacab2', now(), now(), 'admin001@researcher.com',
        '$2a$10$amVqM6utuoMUslCo.mEpWORKzl9apfBl246Iwn9p0AT55o4WwfxWi', 'ADMIN');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('9fe91e41-cd6d-407b-ab8c-755bf8e8eece', now(), now(), 'admin002@researcher.com',
        '$2a$10$nvsIA4CGhjNmcLUknAl05OXzHLEplQpFtFqF8Qi5WaCDRVf/Nu0s6', 'ADMIN');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role)
VALUES ('dfd044d3-07de-4a75-b689-6198ebd25bf3', now(), now(), 'admin003@researcher.com',
        '$2a$10$p1PzlIAIuc0fG5qj1QvInubkKbuYivKbZ2NQMIdhdfGtXeU8zt7y2', 'ADMIN');
INSERT INTO cv_file (id, created_date, modified_date, name, title, path, size, owner_id)
VALUES ('e1237018-8c2b-4cf9-9cb4-77a264f76f0e', now(), now(), 'CV-edd38-f18e-4645-91b6-168f53960ca6.txt',
        'hr_specialist001_resume.txt', 'uploads/cvs/2025/3/4/CV-edd38-f18e-4645-91b6-168f53960ca6.txt', 3535,
        '3ea6f600-8178-4df8-a3d7-f0e86d0f18b1');
INSERT INTO cv_file (id, created_date, modified_date, name, title, path, size, owner_id)
VALUES ('4a33a85d-3a93-46e3-9c40-e095022921ec', now(), now(), 'CV-f3b00-f48a-4226-af3b-a006e11b6cdc.txt',
        'job_applicant001_resume.txt', 'uploads/cvs/2025/3/4/CV-f3b00-f48a-4226-af3b-a006e11b6cdc.txt', 3535,
        '5eda4acb-6637-45c9-884e-789dbd6c7ee7');