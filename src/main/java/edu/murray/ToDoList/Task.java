package edu.murray.ToDoList;

public class Task {
    private String description;
    private boolean completed;

    //establishes the Task with description funciton
    public Task(String description) {
        this.description = description;
        this.completed = false;
    }

    //getter for description
    public String getDescription() {
        return description;
    }

    //setter for description
    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}