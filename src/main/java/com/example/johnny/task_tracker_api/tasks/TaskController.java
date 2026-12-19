package com.example.johnny.task_tracker_api.tasks;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class TaskController {

    @GetMapping("/tasks")
    public String getTasks(){
        return "List of tasks";
    }

}
