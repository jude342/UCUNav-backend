package com.ucunav.backend.entity;

/** Matches the `target_type` ENUM on the activity_logs table. */
public enum TargetType {
    building,
    facility,
    pathway,
    waypoint,
    announcement,
    faq,
    setting,
    map_calibration,
    none
}
