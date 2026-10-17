package com.productivity.backend.controller;

import com.productivity.backend.model.Task;
import com.productivity.backend.security.JwtUtil;
import com.productivity.backend.service.TaskService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "http://localhost:3000")

public class TaskController {

    @Autowired
    private TaskService taskService;
    
    @Autowired
    private JwtUtil jwtUtil;

    // CREATE TASK
    @PostMapping("/add")
    public Task addTask(
            @RequestBody Task task,
            HttpServletRequest request) {

        String email =
                getEmailFromToken(request);

        return taskService
                .addTaskForUser(task, email);
    }

    // GET TASKS FOR USER
    // @GetMapping("/user/{userId}")
    @GetMapping("/tasks")
    public List<Task> getTasks(
            HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        String token =authHeader.substring(7);

        String email = jwtUtil.extractUsername(token);

        return taskService.getTasksByUserEmail(email);
    }

    // DELETE TASK
    @DeleteMapping("/delete/{taskId}")
    public void deleteTask(
            @PathVariable Long taskId,
            HttpServletRequest request) {

        String email =
                getEmailFromToken(request);

        taskService
                .deleteTaskForUser(
                        taskId,
                        email);
    }
    
    @PutMapping("/update/{taskId}")
    public Task updateTask(
            @PathVariable Long taskId,
            @RequestBody Task task,
            HttpServletRequest request) {

        String email =
                getEmailFromToken(request);

        return taskService
                .updateTaskForUser(
                        taskId,
                        task,
                        email);
    }
    
    @GetMapping("/{taskId}")
    public Task getTaskById(
            @PathVariable Long taskId,
            HttpServletRequest request) {
    	 String email = getEmailFromToken(request);

    	    return taskService.getTaskByIdForUser(taskId, email);
    }
    
    //common 
    private String getEmailFromToken(
            HttpServletRequest request) {

        String authHeader =
                request.getHeader("Authorization");

        String token =
                authHeader.substring(7);

        return jwtUtil.extractUsername(token);
    }
    
    
}