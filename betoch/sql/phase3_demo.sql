-- Stand-alone demo database for Phase 3 ONLY. The team's Phase 1 script replaces it.
CREATE DATABASE IF NOT EXISTS betoch_phase3_demo;
USE betoch_phase3_demo;
DROP TABLE IF EXISTS properties, landmarks, neighborhoods;

CREATE TABLE neighborhoods (
  neighborhood_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL UNIQUE,
  sub_city VARCHAR(60)
);
CREATE TABLE landmarks (
  landmark_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  latitude DOUBLE NOT NULL CHECK (latitude BETWEEN -90 AND 90),
  longitude DOUBLE NOT NULL CHECK (longitude BETWEEN -180 AND 180)
);
-- landlord_id has no foreign key here because the users table belongs to Phase 1.
CREATE TABLE properties (
  property_id INT AUTO_INCREMENT PRIMARY KEY,
  landlord_id INT NOT NULL DEFAULT 1,
  neighborhood_id INT NOT NULL,
  title VARCHAR(100) NOT NULL,
  house_type VARCHAR(20) NOT NULL CHECK (house_type IN ('APARTMENT','VILLA','CONDOMINIUM','STUDIO')),
  bedrooms INT NOT NULL CHECK (bedrooms >= 0),
  monthly_rent DECIMAL(10,2) NOT NULL CHECK (monthly_rent > 0),
  latitude DOUBLE NOT NULL,
  longitude DOUBLE NOT NULL,
  unit_detail VARCHAR(60),
  status VARCHAR(10) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE','RENTED','REMOVED')),
  FOREIGN KEY (neighborhood_id) REFERENCES neighborhoods(neighborhood_id),
  INDEX idx_rent (monthly_rent),
  INDEX idx_area_type (neighborhood_id, house_type),
  INDEX idx_status (status)
);

INSERT INTO neighborhoods (neighborhood_id, name, sub_city) VALUES
 (1,'Bole','Bole'), (2,'CMC','Yeka'), (3,'Piassa','Arada'), (4,'Kazanchis','Kirkos');
-- Coordinates are approximate, for demo use.
INSERT INTO landmarks (name, latitude, longitude) VALUES
 ('Bole International Airport', 8.9779, 38.7993),
 ('Meskel Square', 9.0105, 38.7612),
 ('AAU Sidist Kilo', 9.0470, 38.7620);
INSERT INTO properties (neighborhood_id, title, house_type, bedrooms, monthly_rent, latitude, longitude, unit_detail, status) VALUES
 (1,'Bright flat near Edna Mall','APARTMENT',2,18000,8.9975,38.7868,'3','AVAILABLE'),
 (1,'Bole Atlas apartment','APARTMENT',2,24000,9.0010,38.7820,'2','AVAILABLE'),
 (1,'Modern Bole apartment','APARTMENT',3,33000,8.9900,38.7890,'5','AVAILABLE'),
 (1,'Rented Bole apartment','APARTMENT',2,25000,8.9950,38.7880,'1','RENTED'),
 (1,'Removed listing','APARTMENT',2,90000,8.9950,38.7880,NULL,'REMOVED'),
 (2,'CMC condo, block 12','CONDOMINIUM',1,9000,9.0200,38.8450,'12','AVAILABLE'),
 (2,'CMC condo, block 4','CONDOMINIUM',2,11000,9.0215,38.8470,'4','AVAILABLE'),
 (2,'CMC corner condo','CONDOMINIUM',2,13000,9.0190,38.8430,'7','AVAILABLE'),
 (3,'Piassa studio','STUDIO',0,6000,9.0350,38.7520,'yes','AVAILABLE'),
 (3,'Studio by Arada','STUDIO',0,7000,9.0365,38.7535,'no','AVAILABLE'),
 (3,'Studio near Churchill','STUDIO',0,8000,9.0330,38.7515,'yes','AVAILABLE'),
 (4,'Kazanchis apartment','APARTMENT',2,22000,9.0170,38.7690,'4','AVAILABLE');
