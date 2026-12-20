package com.example.johnny.task_tracker_api.tasks.service;

import com.example.johnny.task_tracker_api.tasks.repository.TaskRepository;

import com.example.johnny.task_tracker_api.tasks.repository.Task;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }   

    public List<Task> getAllTasks() {
        return taskRepository.findAll();   
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }   


}