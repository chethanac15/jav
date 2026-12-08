package com.campus.reservation.entity;

import java.util.Set;

public enum FacilityType {
    CLASSROOM("Classroom", "🏫", Role.STUDENT, Role.FACULTY),
    LAB("Laboratory", "🔬", Role.FACULTY),
    SEMINAR_HALL("Seminar hall", "🎤", Role.STUDENT, Role.FACULTY),
    AUDITORIUM("Auditorium", "🎭", Role.STUDENT, Role.FACULTY),
    SPORTS("Indoor sports", "🏸", Role.STUDENT);

    private final String label;
    private final String icon;
    private final Set<Role> eligibleRoles;

    FacilityType(String label, String icon, Role... roles) {
        this.label = label;
        this.icon = icon;
        this.eligibleRoles = Set.of(roles);
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
    public Set<Role> getEligibleRoles() { return eligibleRoles; }
}
