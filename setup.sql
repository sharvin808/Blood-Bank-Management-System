-- =============================================================
-- Blood Bank Management System - Database Setup Script
-- Run this in SQL*Plus connected as SYSTEM:
--   sqlplus system/sharvin123@localhost:1521:xe
-- =============================================================

-- Drop existing objects if re-running (ignore errors if not found)
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE donor_seq';   EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE patient_seq'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE patient';        EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE donor';          EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE blood_stock';    EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE admin';          EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- -------------------------------------------------------
-- Sequences
-- -------------------------------------------------------
CREATE SEQUENCE donor_seq   START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE patient_seq START WITH 1 INCREMENT BY 1 NOCACHE;

-- -------------------------------------------------------
-- Tables
-- -------------------------------------------------------
CREATE TABLE admin (
    username VARCHAR2(50),
    password VARCHAR2(50)
);

CREATE TABLE donor (
    donor_id    NUMBER          PRIMARY KEY,
    name        VARCHAR2(100)   NOT NULL,
    age         NUMBER          NOT NULL,
    gender      VARCHAR2(10)    NOT NULL,
    phone       VARCHAR2(15)    NOT NULL,
    blood_group VARCHAR2(5)     NOT NULL,
    address     VARCHAR2(200)
);

CREATE TABLE blood_stock (
    blood_group VARCHAR2(5)  PRIMARY KEY,
    units       NUMBER       DEFAULT 0 NOT NULL
);

CREATE TABLE patient (
    patient_id  NUMBER          PRIMARY KEY,
    name        VARCHAR2(100)   NOT NULL,
    phone       VARCHAR2(15)    NOT NULL,
    blood_group VARCHAR2(5)     NOT NULL,
    units       NUMBER          NOT NULL,
    issue_date  DATE            DEFAULT SYSDATE
);

-- -------------------------------------------------------
-- Seed Data
-- -------------------------------------------------------

-- Admin credentials  (username: admin  |  password: admin123)
INSERT INTO admin (username, password) VALUES ('admin', 'admin123');

-- Initial blood stock for all 8 blood groups
INSERT INTO blood_stock (blood_group, units) VALUES ('A+',  10);
INSERT INTO blood_stock (blood_group, units) VALUES ('A-',   5);
INSERT INTO blood_stock (blood_group, units) VALUES ('B+',   8);
INSERT INTO blood_stock (blood_group, units) VALUES ('B-',   3);
INSERT INTO blood_stock (blood_group, units) VALUES ('O+',  15);
INSERT INTO blood_stock (blood_group, units) VALUES ('O-',   7);
INSERT INTO blood_stock (blood_group, units) VALUES ('AB+',  4);
INSERT INTO blood_stock (blood_group, units) VALUES ('AB-',  2);

COMMIT;

-- -------------------------------------------------------
-- Verify
-- -------------------------------------------------------
SELECT 'admin table'       AS tbl, COUNT(*) AS rows FROM admin;
SELECT 'blood_stock table' AS tbl, COUNT(*) AS rows FROM blood_stock;
SELECT 'donor table'       AS tbl, COUNT(*) AS rows FROM donor;
SELECT 'patient table'     AS tbl, COUNT(*) AS rows FROM patient;
