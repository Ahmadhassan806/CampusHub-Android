package com.campushub.app.model;

/**
 * Represents an academic task/assignment stored in SQLite and rendered in RecyclerView.
 */
public class TaskItem {
    private long id;
    private String title;
    private String courseCode;
    private String dueDate;
    private String priority;
    private boolean completed;

    public TaskItem(long id, String title, String courseCode, String dueDate, String priority, boolean completed) {
        this.id = id;
        this.title = title;
        this.courseCode = courseCode;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = completed;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
