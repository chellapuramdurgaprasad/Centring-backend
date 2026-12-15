
CREATE DATABASE IF NOT EXISTS identity_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE identity_db;

-- 1. Main worker profile
CREATE TABLE workers (
    worker_id BINARY(16) PRIMARY KEY,
    worker_code VARCHAR(32) NOT NULL,

    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),

    date_of_birth DATE,
    preferred_language VARCHAR(10),

    state_code VARCHAR(10),
    district_code VARCHAR(20),

    profile_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT uk_workers_worker_code UNIQUE (worker_code),

    INDEX idx_worker_location (state_code, district_code),
    INDEX idx_worker_status (profile_status)
);

-- 2. Worker contact details
CREATE TABLE worker_contacts (
    contact_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,

    contact_type VARCHAR(20) NOT NULL DEFAULT 'MOBILE',
    country_code VARCHAR(5) NOT NULL,

    encrypted_value VARBINARY(512) NOT NULL,
    lookup_hmac BINARY(32) NOT NULL,
    last_four CHAR(4),

    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,

    valid_from DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    valid_to DATETIME(6),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_contact_worker
        FOREIGN KEY (worker_id) REFERENCES workers(worker_id),

    INDEX idx_contact_lookup (lookup_hmac),
    INDEX idx_contact_worker (worker_id)
);

-- 3. OTP challenge lifecycle
CREATE TABLE otp_challenges (
    challenge_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16),

    registration_ref BINARY(16),
    purpose VARCHAR(30) NOT NULL,
    channel VARCHAR(20) NOT NULL,

    destination_encrypted VARBINARY(512) NOT NULL,
    otp_hash BINARY(32) NOT NULL,

    expires_at DATETIME(6) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 5,

    challenge_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    consumed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_otp_worker
        FOREIGN KEY (worker_id) REFERENCES workers(worker_id),

    INDEX idx_otp_worker (worker_id),
    INDEX idx_otp_registration (registration_ref),
    INDEX idx_otp_expiry (expires_at)
);

-- 4. Verification history
CREATE TABLE worker_verifications (
    verification_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,
    contact_id BINARY(16),

    verification_channel VARCHAR(20) NOT NULL,
    verification_purpose VARCHAR(30) NOT NULL,

    verification_status VARCHAR(20) NOT NULL,
    verified_at DATETIME(6),

    provider_reference VARCHAR(100),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_verification_worker
        FOREIGN KEY (worker_id) REFERENCES workers(worker_id),

    CONSTRAINT fk_verification_contact
        FOREIGN KEY (contact_id) REFERENCES worker_contacts(contact_id),

    INDEX idx_verification_worker (worker_id)
);

-- 5. Duplicate identity review
CREATE TABLE identity_merge_cases (
    case_id BINARY(16) PRIMARY KEY,

    source_worker_id BINARY(16) NOT NULL,
    target_worker_id BINARY(16) NOT NULL,

    reason VARCHAR(500),
    case_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW',

    opened_by BINARY(16),
    reviewed_by BINARY(16),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6),

    CONSTRAINT fk_merge_source
        FOREIGN KEY (source_worker_id) REFERENCES workers(worker_id),

    CONSTRAINT fk_merge_target
        FOREIGN KEY (target_worker_id) REFERENCES workers(worker_id),

    INDEX idx_merge_status (case_status)
);


USE identity_db;

SHOW TABLES;

--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------


CREATE DATABASE IF NOT EXISTS master_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE master_db;

-- 1. Master organizations
CREATE TABLE master_organizations (
    organization_id BINARY(16) PRIMARY KEY,
    organization_code VARCHAR(32) NOT NULL,
    organization_name VARCHAR(150) NOT NULL,
    owner_name VARCHAR(150),
    mobile_number VARCHAR(20),
    email VARCHAR(150),
    state_code VARCHAR(10),
    district_code VARCHAR(20),
    address TEXT,
    organization_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT uk_org_code UNIQUE (organization_code),
    INDEX idx_org_location (state_code, district_code),
    INDEX idx_org_status (organization_status)
);

-- 2. Master users and staff
CREATE TABLE master_users (
    user_id BINARY(16) PRIMARY KEY,
    organization_id BINARY(16) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    mobile_number VARCHAR(20) NOT NULL,
    email VARCHAR(150),
    password_hash VARCHAR(255) NOT NULL,
    user_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_master_user_org
        FOREIGN KEY (organization_id)
        REFERENCES master_organizations(organization_id),

    INDEX idx_master_user_org (organization_id),
    INDEX idx_master_user_mobile (mobile_number)
);

-- 3. Roles
CREATE TABLE master_roles (
    role_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(30) NOT NULL,
    role_name VARCHAR(100) NOT NULL,

    CONSTRAINT uk_role_code UNIQUE (role_code)
);

-- 4. User role mapping
CREATE TABLE master_user_roles (
    user_id BINARY(16) NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_role_user
        FOREIGN KEY (user_id) REFERENCES master_users(user_id),

    CONSTRAINT fk_user_role_role
        FOREIGN KEY (role_id) REFERENCES master_roles(role_id)
);

-- Default roles
INSERT INTO master_roles (role_code, role_name)
VALUES
('OWNER', 'Organization Owner'),
('MANAGER', 'Organization Manager'),
('SUPERVISOR', 'Site Supervisor'),
('ATTENDANCE_OPERATOR', 'Attendance Operator'),
('ACCOUNTANT', 'Accountant');

ALTER TABLE master_organizations
ADD COLUMN union_name VARCHAR(150) NULL
AFTER organization_name;

INSERT INTO master_roles (role_code, role_name)
VALUES ('OWNER', 'Organization Owner');

ALTER TABLE master_users
ADD CONSTRAINT uk_master_users_mobile
UNIQUE (mobile_number);


CREATE TABLE organization_code_sequences (
    state_code VARCHAR(10) NOT NULL,
    last_sequence BIGINT NOT NULL DEFAULT 0,
    updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (state_code)
);


--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------


CREATE DATABASE IF NOT EXISTS employment_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE employment_db;

-- 1. Worker employment history
CREATE TABLE employment_records (
    employment_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,

    joining_date DATE NOT NULL,
    leaving_date DATE,

    employment_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    previous_employment_id BINARY(16),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    INDEX idx_employment_worker (worker_id),
    INDEX idx_employment_org (organization_id),
    INDEX idx_employment_status (employment_status),
    INDEX idx_employment_worker_status (worker_id, employment_status)
);

-- 2. Worker joining requests
CREATE TABLE employment_join_requests (
    request_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,

    requested_by BINARY(16) NOT NULL,
    request_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    worker_verified BOOLEAN NOT NULL DEFAULT FALSE,
    requested_joining_date DATE,

    reviewed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_join_worker (worker_id),
    INDEX idx_join_org (organization_id),
    INDEX idx_join_status (request_status)
);

-- 3. Worker leaving records
CREATE TABLE employment_exit_records (
    exit_id BINARY(16) PRIMARY KEY,
    employment_id BINARY(16) NOT NULL,

    exit_date DATE NOT NULL,
    exit_reason VARCHAR(255),
    recorded_by BINARY(16) NOT NULL,

    exit_status VARCHAR(30) NOT NULL DEFAULT 'RECORDED',

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_exit_employment
        FOREIGN KEY (employment_id)
        REFERENCES employment_records(employment_id),

    INDEX idx_exit_employment (employment_id),
    INDEX idx_exit_date (exit_date)
);

-- 4. Previous employment pending review
CREATE TABLE employment_transition_alerts (
    alert_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,

    previous_employment_id BINARY(16) NOT NULL,
    new_employment_id BINARY(16) NOT NULL,

    alert_type VARCHAR(40) NOT NULL,
    alert_status VARCHAR(30) NOT NULL DEFAULT 'OPEN',

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6),

    CONSTRAINT fk_alert_previous_employment
        FOREIGN KEY (previous_employment_id)
        REFERENCES employment_records(employment_id),

    CONSTRAINT fk_alert_new_employment
        FOREIGN KEY (new_employment_id)
        REFERENCES employment_records(employment_id),

    INDEX idx_alert_worker (worker_id),
    INDEX idx_alert_status (alert_status)
);

USE employment_db;
SHOW TABLES;
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS attendance_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE attendance_db;

-- 1. Work sites / project locations
CREATE TABLE work_sites (
    site_id BINARY(16) PRIMARY KEY,
    organization_id BINARY(16) NOT NULL,

    site_name VARCHAR(150) NOT NULL,
    site_code VARCHAR(40),
    address TEXT,

    state_code VARCHAR(10),
    district_code VARCHAR(20),

    site_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_org_site_code (organization_id, site_code),
    INDEX idx_site_org (organization_id),
    INDEX idx_site_location (state_code, district_code)
);

-- 2. Daily attendance
CREATE TABLE daily_attendance (
    attendance_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,
    employment_id BINARY(16) NOT NULL,
    site_id BINARY(16),

    attendance_date DATE NOT NULL,

    attendance_status VARCHAR(20) NOT NULL,
    work_units DECIMAL(5,2) NOT NULL DEFAULT 1.00,

    check_in_time DATETIME(6),
    check_out_time DATETIME(6),

    recorded_by BINARY(16) NOT NULL,
    remarks VARCHAR(500),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_work_units
        CHECK (work_units >= 0 AND work_units <= 1),

    UNIQUE KEY uk_worker_org_date
        (worker_id, organization_id, attendance_date),

    INDEX idx_attendance_worker_date (worker_id, attendance_date),
    INDEX idx_attendance_org_date (organization_id, attendance_date),
    INDEX idx_attendance_site_date (site_id, attendance_date)
);

-- 3. Attendance correction requests
CREATE TABLE attendance_corrections (
    correction_id BINARY(16) PRIMARY KEY,

    attendance_id BINARY(16) NOT NULL,

    requested_by BINARY(16) NOT NULL,
    old_status VARCHAR(20) NOT NULL,
    requested_status VARCHAR(20) NOT NULL,

    old_work_units DECIMAL(5,2),
    requested_work_units DECIMAL(5,2),

    correction_reason VARCHAR(500) NOT NULL,
    correction_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    reviewed_by BINARY(16),
    reviewed_at DATETIME(6),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_correction_attendance
        FOREIGN KEY (attendance_id)
        REFERENCES daily_attendance(attendance_id),

    INDEX idx_correction_attendance (attendance_id),
    INDEX idx_correction_status (correction_status)
);

-- 4. Attendance audit history
CREATE TABLE attendance_audit_history (
    audit_id BINARY(16) PRIMARY KEY,

    attendance_id BINARY(16) NOT NULL,

    action_type VARCHAR(30) NOT NULL,
    old_values JSON,
    new_values JSON,

    changed_by BINARY(16) NOT NULL,
    change_reason VARCHAR(500),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_audit_attendance
        FOREIGN KEY (attendance_id)
        REFERENCES daily_attendance(attendance_id),

    INDEX idx_audit_attendance (attendance_id),
    INDEX idx_audit_created (created_at)
);


USE attendance_db;
SHOW TABLES;

--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------


CREATE DATABASE IF NOT EXISTS finance_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE finance_db;

-- 1. Advances given to workers
CREATE TABLE worker_advances (
    advance_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,
    employment_id BINARY(16) NOT NULL,

    advance_amount DECIMAL(15,2) NOT NULL,
    currency_code CHAR(3) NOT NULL DEFAULT 'INR',

    advance_date DATE NOT NULL,
    purpose VARCHAR(255),

    advance_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    recorded_by BINARY(16) NOT NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_advance_amount CHECK (advance_amount > 0),

    INDEX idx_advance_worker (worker_id),
    INDEX idx_advance_org (organization_id),
    INDEX idx_advance_employment (employment_id),
    INDEX idx_advance_date (advance_date)
);

-- 2. Repayments received from workers
CREATE TABLE worker_repayments (
    repayment_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,
    employment_id BINARY(16),

    repayment_amount DECIMAL(15,2) NOT NULL,
    currency_code CHAR(3) NOT NULL DEFAULT 'INR',

    repayment_date DATE NOT NULL,
    payment_mode VARCHAR(30) NOT NULL,
    payment_reference VARCHAR(100),

    repayment_status VARCHAR(30) NOT NULL DEFAULT 'RECORDED',

    recorded_by BINARY(16) NOT NULL,
    remarks VARCHAR(500),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_repayment_amount CHECK (repayment_amount > 0),

    INDEX idx_repayment_worker (worker_id),
    INDEX idx_repayment_org (organization_id),
    INDEX idx_repayment_date (repayment_date)
);

-- 3. Allocation of repayments against advances
CREATE TABLE repayment_allocations (
    allocation_id BINARY(16) PRIMARY KEY,

    repayment_id BINARY(16) NOT NULL,
    advance_id BINARY(16) NOT NULL,

    allocated_amount DECIMAL(15,2) NOT NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_allocation_repayment
        FOREIGN KEY (repayment_id)
        REFERENCES worker_repayments(repayment_id),

    CONSTRAINT fk_allocation_advance
        FOREIGN KEY (advance_id)
        REFERENCES worker_advances(advance_id),

    CONSTRAINT chk_allocation_amount CHECK (allocated_amount > 0),

    INDEX idx_allocation_repayment (repayment_id),
    INDEX idx_allocation_advance (advance_id)
);

-- 4. Final worker settlements
CREATE TABLE worker_settlements (
    settlement_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,
    employment_id BINARY(16) NOT NULL,

    total_earnings DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_advances DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_repayments DECIMAL(15,2) NOT NULL DEFAULT 0.00,

    net_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    currency_code CHAR(3) NOT NULL DEFAULT 'INR',

    settlement_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    reported_by BINARY(16) NOT NULL,
    worker_acknowledged_at DATETIME(6),
    settled_at DATETIME(6),

    settlement_date DATE NOT NULL,
    remarks VARCHAR(500),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    INDEX idx_settlement_worker (worker_id),
    INDEX idx_settlement_org (organization_id),
    INDEX idx_settlement_employment (employment_id),
    INDEX idx_settlement_status (settlement_status)
);

-- 5. Individual settlement items
CREATE TABLE settlement_items (
    item_id BINARY(16) PRIMARY KEY,

    settlement_id BINARY(16) NOT NULL,

    item_type VARCHAR(30) NOT NULL,
    description VARCHAR(255),

    reference_id BINARY(16),
    amount DECIMAL(15,2) NOT NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_settlement_item
        FOREIGN KEY (settlement_id)
        REFERENCES worker_settlements(settlement_id),

    INDEX idx_settlement_item_parent (settlement_id)
);

-- 6. Financial claims and disputes
CREATE TABLE financial_disputes (
    dispute_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,
    organization_id BINARY(16) NOT NULL,

    reference_type VARCHAR(30) NOT NULL,
    reference_id BINARY(16) NOT NULL,

    claimed_amount DECIMAL(15,2),
    dispute_reason VARCHAR(1000),

    claim_status VARCHAR(30) NOT NULL DEFAULT 'REPORTED',

    raised_by BINARY(16) NOT NULL,
    reviewed_by BINARY(16),

    worker_response VARCHAR(1000),
    resolution_notes VARCHAR(1000),

    raised_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6),

    INDEX idx_dispute_worker (worker_id),
    INDEX idx_dispute_org (organization_id),
    INDEX idx_dispute_status (claim_status),
    INDEX idx_dispute_reference (reference_type, reference_id)
);

-- 7. Finance audit history
CREATE TABLE finance_audit_history (
    audit_id BINARY(16) PRIMARY KEY,

    entity_type VARCHAR(40) NOT NULL,
    entity_id BINARY(16) NOT NULL,

    action_type VARCHAR(40) NOT NULL,
    old_values JSON,
    new_values JSON,

    changed_by BINARY(16) NOT NULL,
    change_reason VARCHAR(500),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_finance_audit_entity (entity_type, entity_id),
    INDEX idx_finance_audit_date (created_at)
);

USE finance_db;
SHOW TABLES;

--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------


CREATE DATABASE IF NOT EXISTS consent_audit_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE consent_audit_db;

-- 1. Consent records
CREATE TABLE worker_consents (
    consent_id BINARY(16) PRIMARY KEY,
    worker_id BINARY(16) NOT NULL,

    consent_type VARCHAR(50) NOT NULL,
    consent_version VARCHAR(30) NOT NULL,

    consent_status VARCHAR(20) NOT NULL,
    consent_text_hash BINARY(32),

    accepted_at DATETIME(6),
    withdrawn_at DATETIME(6),

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_consent_worker (worker_id),
    INDEX idx_consent_type (consent_type),
    INDEX idx_consent_status (consent_status)
);

-- 2. Privacy notices
CREATE TABLE privacy_notices (
    notice_id BINARY(16) PRIMARY KEY,

    notice_version VARCHAR(30) NOT NULL,
    notice_title VARCHAR(200) NOT NULL,
    notice_content MEDIUMTEXT NOT NULL,

    language_code VARCHAR(10) NOT NULL DEFAULT 'en',
    published_at DATETIME(6),

    notice_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    UNIQUE KEY uk_notice_version_language
        (notice_version, language_code)
);

-- 3. Platform audit logs
CREATE TABLE platform_audit_logs (
    audit_id BINARY(16) PRIMARY KEY,

    actor_id BINARY(16),
    actor_type VARCHAR(30),

    organization_id BINARY(16),

    action_type VARCHAR(60) NOT NULL,
    resource_type VARCHAR(60) NOT NULL,
    resource_id BINARY(16),

    service_name VARCHAR(60) NOT NULL,

    ip_address VARCHAR(45),
    request_id VARCHAR(100),

    action_details JSON,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_audit_actor (actor_id, created_at),
    INDEX idx_audit_org (organization_id, created_at),
    INDEX idx_audit_resource (resource_type, resource_id),
    INDEX idx_audit_action (action_type, created_at),
    INDEX idx_audit_request (request_id)
);

-- 4. Worker privacy requests
CREATE TABLE worker_privacy_requests (
    request_id BINARY(16) PRIMARY KEY,

    worker_id BINARY(16) NOT NULL,

    request_type VARCHAR(40) NOT NULL,
    request_description VARCHAR(1000),

    request_status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',

    assigned_to BINARY(16),
    resolution_notes VARCHAR(1000),

    submitted_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    completed_at DATETIME(6),

    INDEX idx_privacy_worker (worker_id),
    INDEX idx_privacy_status (request_status),
    INDEX idx_privacy_type (request_type)
);

-- 5. Sensitive data access history
CREATE TABLE sensitive_data_access_logs (
    access_id BINARY(16) PRIMARY KEY,

    actor_id BINARY(16) NOT NULL,
    worker_id BINARY(16) NOT NULL,

    accessed_service VARCHAR(60) NOT NULL,
    access_purpose VARCHAR(255) NOT NULL,

    access_result VARCHAR(20) NOT NULL,

    request_id VARCHAR(100),

    accessed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    INDEX idx_access_worker (worker_id, accessed_at),
    INDEX idx_access_actor (actor_id, accessed_at)
);

USE consent_audit_db;

SHOW TABLES;


--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

USE master_db;

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_KEY,
    EXTRA
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'master_db'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

ALTER TABLE master_organizations
ADD COLUMN union_name VARCHAR(150) NULL;

USE master_db;

ALTER TABLE master_organizations
ADD COLUMN union_name VARCHAR(150) NULL
AFTER organization_name;

--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
