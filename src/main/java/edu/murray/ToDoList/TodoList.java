package edu.murray.ToDoList;

import java.util.ArrayList;
import java.util.List;

public class TodoList {
    //establishes the tasks list
    private final List<Task> tasks;

    public TodoList() {
        tasks = new ArrayList<>();
    }

    //gives the functionality for adding a task
    public void addTask(Task task) {
        if (task != null && !task.getDescription().trim().isEmpty()) {
            tasks.add(task);
        }
    }

    public void removeTask(Task task) {
        tasks.remove(task);
    }


//getters for the task functions
    public List<Task> getTasks() {
        return tasks;
    }

    public int getTotalTasks() {
        return tasks.size();
    }

    public int getCompletedTasks() {
        int count = 0;
        for (Task t : tasks) {
            if (t.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public int getRemainingTasks() {
        return getTotalTasks() - getCompletedTasks();
    }
}
