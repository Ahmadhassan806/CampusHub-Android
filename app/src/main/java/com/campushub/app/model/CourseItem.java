package com.campushub.app.model;

/**
 * Represents a university course stored in SQLite and rendered in ListView.
 */
public class CourseItem {
    private final long id;
    private final String code;
    private final String title;
    private final String instructor;
    private final String schedule;

    public CourseItem(long id, String code, String title, String instructor, String schedule) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.schedule = schedule;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getInstructor() {
        return instructor;
    }

    public String getSchedule() {
        return schedule;
    }

    @Override
    public String toString() {
        return code + " - " + title + " (" + schedule + ")";
    }
}
