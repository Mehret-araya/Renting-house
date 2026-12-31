CREATE DATABASE IF NOT EXISTS betoch_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE betoch_db;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    password_hash CHAR(60) NOT NULL,
    role VARCHAR(16) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('LANDLORD', 'TENANT', 'ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS neighborhoods (
    neighborhood_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    sub_city VARCHAR(100) NOT NULL,
    CONSTRAINT pk_neighborhoods PRIMARY KEY (neighborhood_id),
    CONSTRAINT uq_neighborhoods_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS landmarks (
    landmark_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    CONSTRAINT pk_landmarks PRIMARY KEY (landmark_id),
    CONSTRAINT uq_landmarks_name UNIQUE (name),
    CONSTRAINT chk_landmarks_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT chk_landmarks_longitude CHECK (longitude BETWEEN -180 AND 180)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS properties (
    property_id BIGINT NOT NULL AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    neighborhood_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    house_type VARCHAR(20) NOT NULL,
    bedrooms INT NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    unit_detail VARCHAR(500) NOT NULL DEFAULT '',
    status VARCHAR(16) NOT NULL DEFAULT 'AVAILABLE',
    description TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_properties PRIMARY KEY (property_id),
    CONSTRAINT fk_properties_landlord FOREIGN KEY (landlord_id)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_properties_neighborhood FOREIGN KEY (neighborhood_id)
        REFERENCES neighborhoods(neighborhood_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_properties_type CHECK (house_type IN ('APARTMENT', 'VILLA', 'CONDOMINIUM', 'STUDIO')),
    CONSTRAINT chk_properties_bedrooms CHECK (bedrooms >= 0),
    CONSTRAINT chk_properties_rent CHECK (monthly_rent > 0),
    CONSTRAINT chk_properties_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT chk_properties_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT chk_properties_status CHECK (status IN ('AVAILABLE', 'RENTED', 'REMOVED')),
    INDEX idx_properties_rent (monthly_rent),
    INDEX idx_properties_neighborhood_type (neighborhood_id, house_type),
    INDEX idx_properties_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS visit_requests (
    request_id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    preferred_date DATE NOT NULL,
    message VARCHAR(1000) NOT NULL DEFAULT '',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT pk_visit_requests PRIMARY KEY (request_id),
    CONSTRAINT fk_visit_requests_property FOREIGN KEY (property_id)
        REFERENCES properties(property_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_visit_requests_tenant FOREIGN KEY (tenant_id)
        REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_visit_requests_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_visit_requests_reviewed CHECK (
        (status = 'PENDING' AND reviewed_at IS NULL) OR
        (status IN ('APPROVED', 'REJECTED') AND reviewed_at IS NOT NULL)
    ),
    INDEX idx_visit_requests_property_status (property_id, status),
    INDEX idx_visit_requests_tenant (tenant_id)
) ENGINE=InnoDB;
-- Apartment-specific information
CREATE TABLE IF NOT EXISTS apartment_details (
    property_id BIGINT NOT NULL,
    floor_number INT NOT NULL,
    has_elevator BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_apartment_details
        PRIMARY KEY (property_id),

    CONSTRAINT fk_apartment_details_property
        FOREIGN KEY (property_id)
        REFERENCES properties(property_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;


-- Villa-specific information
CREATE TABLE IF NOT EXISTS villa_details (
    property_id BIGINT NOT NULL,
    garden_size DECIMAL(10,2) NOT NULL,
    has_parking BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_villa_details
        PRIMARY KEY (property_id),

    CONSTRAINT fk_villa_details_property
        FOREIGN KEY (property_id)
        REFERENCES properties(property_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,

    CONSTRAINT chk_villa_garden_size
        CHECK (garden_size > 0)
) ENGINE=InnoDB;


-- Condominium-specific information
CREATE TABLE IF NOT EXISTS condominium_details (
    property_id BIGINT NOT NULL,
    block VARCHAR(100) NOT NULL,

    CONSTRAINT pk_condominium_details
        PRIMARY KEY (property_id),

    CONSTRAINT fk_condominium_details_property
        FOREIGN KEY (property_id)
        REFERENCES properties(property_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;


-- Studio-specific information
CREATE TABLE IF NOT EXISTS studio_details (
    property_id BIGINT NOT NULL,
    furnished BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_studio_details
        PRIMARY KEY (property_id),

    CONSTRAINT fk_studio_details_property
        FOREIGN KEY (property_id)
        REFERENCES properties(property_id)
        ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;
