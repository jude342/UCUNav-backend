package com.ucunav.backend.entity;

/**
 * What kind of location a pathway's endpoint refers to.
 * Matches the from_type/to_type ENUM on the pathways table.
 */
public enum LocationType {
    building,
    facility,
    waypoint
}
