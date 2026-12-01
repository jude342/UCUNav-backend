package com.ucunav.backend.entity;

/**
 * Matches the `role` ENUM column on the `users` table
 * (see ucunav_schema.sql). Keep the values identical to the
 * database ENUM, including casing.
 */
public enum Role {
    student,
    visitor,
    admin
}
