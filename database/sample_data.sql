-- ============================================================================
-- PlacementPrep - Sample Reference Data (SQL)
-- Note: When you start the Spring Boot application, DataInitializer.java
-- automatically seeds users (with live BCrypt-hashed passwords), companies,
-- interview experiences, 21 question bank items, bookmarks, and feedback
-- whenever the database is empty.
--
-- You can use this file if you wish to inspect or add extra company/question
-- rows manually in MySQL Workbench or the MySQL CLI.
-- ============================================================================

USE placementprep_db;

INSERT IGNORE INTO companies (name, industry, website, headquarters, description, logo_color)
VALUES
('Google', 'Internet & AI Technology', 'https://careers.google.com', 'Bengaluru / Hyderabad', 'Focuses on algorithmic problem-solving, scalability, and clean code.', '#1d4ed8'),
('Deloitte', 'Consulting & Advisory', 'https://www2.deloitte.com', 'Hyderabad / Mumbai', 'Evaluates analytical reasoning, DBMS, OOP, and communication skills.', '#0f4c81');
