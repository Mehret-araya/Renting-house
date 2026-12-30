USE betoch_db;

-- Run this only after the app's first-admin setup has completed.
-- Demo-only account: landlord.demo@betoch.local / DemoLandlord#2026
-- The password is stored as a BCrypt hash; this is demonstration data, not a production credential.
INSERT INTO users (full_name, email, phone, password_hash, role, active)
VALUES ('Demo Landlord', 'landlord.demo@betoch.local', '+251911000001', '$2a$12$l371nboZe5AYm9BgiP5fNe2wMlB51gg7PFt.zE85EOUepY28F8XdW', 'LANDLORD', TRUE)
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

SET @demo_landlord_id = (SELECT user_id FROM users WHERE email = 'landlord.demo@betoch.local');
SET @bole_id = (SELECT neighborhood_id FROM neighborhoods WHERE name = 'Bole');
SET @kazanchis_id = (SELECT neighborhood_id FROM neighborhoods WHERE name = 'Kazanchis');

INSERT INTO properties
    (landlord_id, neighborhood_id, title, house_type, bedrooms, monthly_rent, latitude, longitude, unit_detail, status, description)
VALUES
    (@demo_landlord_id, @bole_id, 'Bright two-bedroom near Bole Airport', 'APARTMENT', 2, 28000.00,
     8.9950000, 38.7900000, 'Floor 3; balcony; water tank', 'AVAILABLE',
     'Sunny apartment with reliable water and nearby public transport.'),
    (@demo_landlord_id, @bole_id, 'Family villa with garden', 'VILLA', 4, 65000.00,
     8.9900000, 38.8000000, 'Garden 80 sqm; parking for two cars', 'AVAILABLE',
     'Detached family home in a quiet residential street.'),
    (@demo_landlord_id, @kazanchis_id, 'Central condominium unit', 'CONDOMINIUM', 2, 24000.00,
     9.0120000, 38.7660000, 'Block C; floor 5; elevator', 'AVAILABLE',
     'Well-maintained condominium close to offices and transit.'),
    (@demo_landlord_id, @kazanchis_id, 'Furnished studio in Kazanchis', 'STUDIO', 0, 16000.00,
     9.0140000, 38.7690000, 'Furnished; kitchenette; private bathroom', 'AVAILABLE',
     'Compact furnished studio suitable for one person.');
