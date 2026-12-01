-- Run once on ucunav_db before deploying the expanded activity log target types.
ALTER TABLE activity_logs
    MODIFY COLUMN target_type ENUM(
        'building',
        'facility',
        'pathway',
        'waypoint',
        'announcement',
        'faq',
        'setting',
        'map_calibration',
        'none'
    ) NULL;
