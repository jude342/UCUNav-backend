-- Apply to ucunav_db after confirming the building IDs match the supplied list.
-- Coordinates were provided by the project team in decimal degrees (latitude, longitude).
-- ID 8 was not supplied and is intentionally left unchanged.

START TRANSACTION;

UPDATE buildings SET latitude = 15.979967, longitude = 120.560438 WHERE id = 1;
UPDATE buildings SET latitude = 15.980135, longitude = 120.560297 WHERE id = 2;
UPDATE buildings SET latitude = 15.978526, longitude = 120.560571 WHERE id = 3;
UPDATE buildings SET latitude = 15.978753, longitude = 120.560623 WHERE id = 4;
UPDATE buildings SET latitude = 15.979013, longitude = 120.560567 WHERE id = 5;
UPDATE buildings SET latitude = 15.979287, longitude = 120.560517 WHERE id = 6;
UPDATE buildings SET latitude = 15.979712, longitude = 120.560389 WHERE id = 7;
UPDATE buildings SET latitude = 15.979795, longitude = 120.560390 WHERE id = 8;
UPDATE buildings SET latitude = 15.980792, longitude = 120.560192 WHERE id = 9;
UPDATE buildings SET latitude = 15.980306, longitude = 120.560412 WHERE id = 10;
UPDATE buildings SET latitude = 15.978748, longitude = 120.560839 WHERE id = 11;
UPDATE buildings SET latitude = 15.978442, longitude = 120.560979 WHERE id = 12;
UPDATE buildings SET latitude = 15.979501, longitude = 120.560749 WHERE id = 13;
UPDATE buildings SET latitude = 15.979684, longitude = 120.560700 WHERE id = 14;
UPDATE buildings SET latitude = 15.980099, longitude = 120.560598 WHERE id = 15;
UPDATE buildings SET latitude = 15.980390, longitude = 120.560556 WHERE id = 16;
UPDATE buildings SET latitude = 15.980954, longitude = 120.560758 WHERE id = 17;
UPDATE buildings SET latitude = 15.981496, longitude = 120.560330 WHERE id = 18;
UPDATE buildings SET latitude = 15.979927, longitude = 120.560755 WHERE id = 19;
UPDATE buildings SET latitude = 15.980231, longitude = 120.560975 WHERE id = 20;
UPDATE buildings SET latitude = 15.980009, longitude = 120.560968 WHERE id = 21;
UPDATE buildings SET latitude = 15.979851, longitude = 120.561135 WHERE id = 22;
UPDATE buildings SET latitude = 15.980055, longitude = 120.561249 WHERE id = 23;
UPDATE buildings SET latitude = 15.979844, longitude = 120.561498 WHERE id = 24;
UPDATE buildings SET latitude = 15.980009, longitude = 120.561413 WHERE id = 25;
UPDATE buildings SET latitude = 15.980028, longitude = 120.561517 WHERE id = 26;
UPDATE buildings SET latitude = 15.980358, longitude = 120.561577 WHERE id = 27;
UPDATE buildings SET latitude = 15.980188, longitude = 120.561612 WHERE id = 28;

-- Affine calibration anchors span the north-west, north-east, and south-campus areas.
INSERT INTO map_calibration (
    id,
    ref1_lat, ref1_lon, ref1_map_x, ref1_map_y,
    ref2_lat, ref2_lon, ref2_map_x, ref2_map_y,
    ref3_lat, ref3_lon, ref3_map_x, ref3_map_y
) VALUES (
    1,
    15.978753, 120.560623, 17.05, 15.79,
    15.981496, 120.560330, 91.74, 31.79,
    15.980358, 120.561577, 52.99, 84.04
)
ON DUPLICATE KEY UPDATE
    ref1_lat = VALUES(ref1_lat), ref1_lon = VALUES(ref1_lon),
    ref1_map_x = VALUES(ref1_map_x), ref1_map_y = VALUES(ref1_map_y),
    ref2_lat = VALUES(ref2_lat), ref2_lon = VALUES(ref2_lon),
    ref2_map_x = VALUES(ref2_map_x), ref2_map_y = VALUES(ref2_map_y),
    ref3_lat = VALUES(ref3_lat), ref3_lon = VALUES(ref3_lon),v
    ref3_map_x = VALUES(ref3_map_x), ref3_map_y = VALUES(ref3_map_y);

COMMIT;
