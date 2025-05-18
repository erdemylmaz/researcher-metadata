-- Job Applicant
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role, job_application_state_name) VALUES ('5eda4acb-6637-45c9-884e-789dbd6c7ee7', now(), now(), 'job_applicant001@researcher.com', '$2a$10$pLF2wMjF0WBPULy0NoRZ6ee0WT9zpDeX42cymLowzPAUwbkpBEpjm', 'JOB_APPLICANT', 'READY_SEND_FORM');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role, job_application_state_name) VALUES ('57ec4df2-2ca3-45cc-9c2e-9e6507855530', now(), now(), 'job_applicant002@researcher.com', '$2a$10$OVtgq9EDiuBRwewma3Pya.2KW9I02N2XpR4mCRVPfx56fYstogPJ6', 'JOB_APPLICANT', 'READY_SEND_CV');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role, job_application_state_name) VALUES ('71c30044-023c-4496-9c05-b3af953dd340', now(), now(), 'job_applicant003@researcher.com', '$2a$10$WO6bCVwwW2v/rOa8OZoROObYAXkcphADtGl3ATXrRA6d60g0O29U2', 'JOB_APPLICANT', 'WAIT_CV_ACCEPTANCE');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role, job_application_state_name) VALUES ('72c30044-023c-4496-9c05-b3af953dd340', now(), now(), 'job_applicant003_2@researcher.com', '$2a$10$WO6bCVwwW2v/rOa8OZoROObYAXkcphADtGl3ATXrRA6d60g0O29U2', 'JOB_APPLICANT', 'WAIT_FORM_ACCEPTANCE');
-- HR Specialist
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('3ea6f600-8178-4df8-a3d7-f0e86d0f18b1', now(), now(), 'hr_specialist001@researcher.com', '$2a$10$fFJpivwyw5VtIjBTDVZeuu7GOIeNKPgEZvmZHMhaI5o5JZY6M5mXm', 'HR_SPECIALIST');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('242f2209-2424-401d-b60e-8a76390f0b81', now(), now(), 'hr_specialist002@researcher.com', '$2a$10$4Rm5jPc67meLopvu0hc2ge05dr8rMbkP4xbHaUeGYac714wj8nyhK', 'HR_SPECIALIST');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('2e137400-e174-4043-bf2c-809cfa88f52d', now(), now(), 'hr_specialist003@researcher.com', '$2a$10$xC3X8pWGKNGw8CNt1vPAEOmFFZhaatmF9eot.db1B4JxEgR6mjNLO', 'HR_SPECIALIST');
-- Researcher
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('4b51191c-e23a-43e6-84e3-effb7bbf0d63', now(), now(), 'researcher001@researcher.com', '$2a$10$PdafP3KJZT2.lDX2NszMkeMEpOYGT/BgnOVzBEe8myroisE3/QzbK', 'RESEARCHER');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('da4da21d-b7b8-40ef-82b4-7320a007e6d2', now(), now(), 'researcher002@researcher.com', '$2a$10$We12wLbEVeMTcixk/hr72e/rAQ1Ufu1fMG979vcYMLbudmPpu0wg2', 'RESEARCHER');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('4c706651-1f32-492c-a9ff-842be6343319', now(), now(), 'researcher003@researcher.com', '$2a$10$/QDweDZftyp6xCVpt87vG.Q02N1h3BHPpOOV/gVw/8djQEUERd4Oq', 'RESEARCHER');
-- Editor
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('b6df50f0-71c9-40b9-ba74-727524262c4d', now(), now(), 'editor001@researcher.com', '$2a$10$YqC/9EszngYVxSgds/Im/.pC6QDQqPNS8L9UC0uFIAP/tFz.s/xRe', 'EDITOR');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('fe6b317b-9c35-47ef-9a5c-789c2f9313a5', now(), now(), 'editor002@researcher.com', '$2a$10$2ni.CXCGNOZKP/kWjoHbauFuptNzv5ZkdgjaEf3nluONkDDRfa2i.', 'EDITOR');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('34361cf1-b517-487c-a3ef-61d9a8ec3117', now(), now(), 'editor003@researcher.com', '$2a$10$ANLi9XB9mqJg4QY9FNNcvOst4YSKkAsFv48dw/CK6SnPZlvglkaZm', 'EDITOR');
-- Admin
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('fb6a7ab8-9eb3-449c-94ec-31478beacab2', now(), now(), 'admin001@researcher.com', '$2a$10$amVqM6utuoMUslCo.mEpWORKzl9apfBl246Iwn9p0AT55o4WwfxWi', 'ADMIN');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('9fe91e41-cd6d-407b-ab8c-755bf8e8eece', now(), now(), 'admin002@researcher.com', '$2a$10$nvsIA4CGhjNmcLUknAl05OXzHLEplQpFtFqF8Qi5WaCDRVf/Nu0s6', 'ADMIN');
INSERT INTO users (id, created_date, modified_date, email, password_encoded, role) VALUES ('dfd044d3-07de-4a75-b689-6198ebd25bf3', now(), now(), 'admin003@researcher.com', '$2a$10$p1PzlIAIuc0fG5qj1QvInubkKbuYivKbZ2NQMIdhdfGtXeU8zt7y2', 'ADMIN');
-- File Info
INSERT INTO file_info (id, created_date, modified_date, name, title, path, size) VALUES ('e1237018-8c2b-4cf9-9cb4-77a264f76f0e', now(), now(), 'hr_specialist001_resume.txt', 'hr_specialist001_resume.txt', 'uploads/files/test/hr_specialist001_resume.txt', 3535);
INSERT INTO file_info (id, created_date, modified_date, name, title, path, size) VALUES ('4a33a85d-3a93-46e3-9c40-e095022921ec', now(), now(), 'job_applicant001_resume.txt', 'job_applicant001_resume.txt', 'uploads/files/test/job_applicant001_resume.txt', 3535);
-- File Association
INSERT INTO file_association (id, created_date, modified_date, file_id, type, owner_id) VALUES ('e1237018-8c2b-4cf9-9cb4-77a264f76fab', now(), now(), 'e1237018-8c2b-4cf9-9cb4-77a264f76f0e', 'CV', '3ea6f600-8178-4df8-a3d7-f0e86d0f18b1');
INSERT INTO file_association (id, created_date, modified_date, file_id, type, owner_id) VALUES ('4a33a85d-3a93-46e3-9c40-e095022921ec', now(), now(), 'e1237018-8c2b-4cf9-9cb4-77a264f76f0e', 'CV', '5eda4acb-6637-45c9-884e-789dbd6c7ee7');
-- Metadata Registries
INSERT INTO metadata_registry (id, created_date, modified_date, name, type) VALUES ('8af4a214-a5d1-495f-9136-c7608b44d3f7', now(), now(), 'name', 'STRING');
INSERT INTO metadata_registry (id, created_date, modified_date, name, type) VALUES ('4eaa3f10-76c7-4047-a592-4b53ff5b438f', now(), now(), 'citation_count', 'POSITIVE_INTEGER');
INSERT INTO metadata_registry (id, created_date, modified_date, name, type) VALUES ('b38640c9-87f6-4b18-811b-4ee5ae0dbc6c', now(), now(), 'education', 'EDUCATION_LEVEL');
-- Metadata Value
---- Researcher 1
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('7d0b5213-3919-49bd-80a3-b19d85dcf44e', now(), now(), 'erdem', '4b51191c-e23a-43e6-84e3-effb7bbf0d63', '8af4a214-a5d1-495f-9136-c7608b44d3f7');
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('1e65762e-ab8e-4164-b642-e5732abefbdb', now(), now(), '5', '4b51191c-e23a-43e6-84e3-effb7bbf0d63', '4eaa3f10-76c7-4047-a592-4b53ff5b438f');
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('570407a3-fdc2-480c-a785-f30032187a54', now(), now(), 'PhD', '4b51191c-e23a-43e6-84e3-effb7bbf0d63', 'b38640c9-87f6-4b18-811b-4ee5ae0dbc6c');
---- Researcher 2
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('38d7e737-dc1f-4a33-bb0c-a5889bf30d57', now(), now(), 'ergin', 'da4da21d-b7b8-40ef-82b4-7320a007e6d2', '8af4a214-a5d1-495f-9136-c7608b44d3f7');
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('a466b146-e2df-4cb3-9baf-e4997a9c5b5a', now(), now(), '10', 'da4da21d-b7b8-40ef-82b4-7320a007e6d2', '4eaa3f10-76c7-4047-a592-4b53ff5b438f');
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('943a19aa-5582-4f7e-9468-c49cf3b4a125', now(), now(), 'Bachelor', 'da4da21d-b7b8-40ef-82b4-7320a007e6d2', 'b38640c9-87f6-4b18-811b-4ee5ae0dbc6c');
---- Researcher 3
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('5ada2732-5fa3-4f31-82ce-48bb94a4dfaa', now(), now(), 'hakan', '4c706651-1f32-492c-a9ff-842be6343319', '8af4a214-a5d1-495f-9136-c7608b44d3f7');
INSERT INTO metadata_value (id, created_date, modified_date, value, owner_id, registry_id) VALUES ('1da740de-d6f0-4d64-82c2-b2e5cc759f59', now(), now(), 'Master', '4c706651-1f32-492c-a9ff-842be6343319', 'b38640c9-87f6-4b18-811b-4ee5ae0dbc6c');
-------- researcher003 does not have any citation count