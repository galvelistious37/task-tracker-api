package com.example.johnny.task_tracker_api.tasks.service;

import com.example.johnny.task_tracker_api.tasks.repository.TaskRepository;

import com.example.johnny.task_tracker_api.tasks.repository.Task;
import java.util.Optional;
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

    public Optional<Task> getTaskById(Long id){
        return taskRepository.findById(id);
    }

    public Optional<Task> updateTask(Long id, Task updatedTask){
        return taskRepository.findById(id)
            .map(existingTask -> {
                existingTask.setTitle(updatedTask.getTitle());
                existingTask.setDescription(updatedTask.getDescription());
                existingTask.setCompleted(updatedTask.isCompleted());
                return taskRepository.save(existingTask);
            });
    }

    public boolean deleteTask(Long id){
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }   

}