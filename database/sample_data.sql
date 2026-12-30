USE betoch_db;

INSERT INTO neighborhoods (name, sub_city) VALUES
    ('Bole', 'Bole'),
    ('Piassa', 'Lideta'),
    ('CMC', 'Yeka'),
    ('Sar Bet', 'Nifas Silk-Lafto'),
    ('Kazanchis', 'Kirkos')
ON DUPLICATE KEY UPDATE sub_city = VALUES(sub_city);

INSERT INTO landmarks (name, latitude, longitude) VALUES
    ('Bole International Airport', 8.9779000, 38.7993000),
    ('Meskel Square', 9.0106000, 38.7613000),
    ('Ethiopian National Museum', 9.0380000, 38.7616000),
    ('CMC Michael Church', 9.0280000, 38.8580000),
    ('Mexico Square', 9.0072000, 38.7398000)
ON DUPLICATE KEY UPDATE latitude = VALUES(latitude), longitude = VALUES(longitude);
