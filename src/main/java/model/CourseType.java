package model;

public enum CourseType {
    VIDEO,
    LIVE;

    public static CourseType fromDb(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Course type is required");
        }
        String v = value.trim().toUpperCase();
        if (v.equals("VIDEO") || v.equals("VIDEOCOURSE")) {
            return VIDEO;
        }
        if (v.equals("LIVE") || v.equals("LIVECOURSE")) {
            return LIVE;
        }
        throw new IllegalArgumentException("Unknown course type: " + value);
    }

    public String toDb() {
        return name();
    }
}
