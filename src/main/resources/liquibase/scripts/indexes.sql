-- liquibase formatted sql

-- changeset bshakiev:1
CREATE INDEX students_name_index ON student (name);

-- changeset bshakiev:2
CREATE INDEX faculty_by_name_and_color_index ON faculty (name, color);

