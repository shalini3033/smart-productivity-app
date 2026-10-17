
package com.productivity.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productivity.backend.controller.TaskController;
import com.productivity.backend.model.Task;
import com.productivity.backend.security.JwtUtil;
import com.productivity.backend.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private TaskController taskController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final String email = "test@example.com";
    private final String token = "fake-token";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(taskController)
                .build();

        objectMapper = new ObjectMapper();
    }

    // 1. CREATE TASK
    @Test
    void addTask_shouldReturnCreatedTask() throws Exception {

        Task task = new Task();
        task.setTitle("Learn Spring Boot");
        task.setDescription("Practice controller testing");

        when(jwtUtil.extractUsername(token)).thenReturn(email);
        when(taskService.addTaskForUser(any(Task.class), eq(email)))
                .thenReturn(task);

        mockMvc.perform(post("/tasks/add")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Learn Spring Boot"));

        verify(taskService).addTaskForUser(
                any(Task.class), eq(email));
    }

    // 2. GET ALL TASKS FOR THE LOGGED-IN USER
    @Test
    void getTasks_shouldReturnUsersTasks() throws Exception {

        Task task = new Task();
        task.setTitle("Prepare for interviews");

        when(jwtUtil.extractUsername(token)).thenReturn(email);
        when(taskService.getTasksByUserEmail(email))
                .thenReturn(List.of(task));

        mockMvc.perform(get("/tasks/tasks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title")
                        .value("Prepare for interviews"));

        verify(taskService).getTasksByUserEmail(email);
    }


@Test
void getTaskById_shouldReturnTask() throws Exception {

    Task task = new Task();
    task.setTitle("Complete project");

    when(jwtUtil.extractUsername(token)).thenReturn(email);
    when(taskService.getTaskByIdForUser(10L, email))
            .thenReturn(task);

    mockMvc.perform(get("/tasks/10")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title")
                    .value("Complete project"));

    verify(taskService).getTaskByIdForUser(10L, email);
}

    // 3. DELETE TASK
    @Test
    void deleteTask_shouldReturnSuccessStatus() throws Exception {

        when(jwtUtil.extractUsername(token)).thenReturn(email);

        mockMvc.perform(delete("/tasks/delete/10")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(taskService).deleteTaskForUser(10L, email);
    }

    // 4. UPDATE TASK
    @Test
    void updateTask_shouldReturnUpdatedTask() throws Exception {

        Task updatedTask = new Task();
        updatedTask.setTitle("Updated title");
        updatedTask.setDescription("Updated description");

        when(jwtUtil.extractUsername(token)).thenReturn(email);
        when(taskService.updateTaskForUser(
                eq(10L), any(Task.class), eq(email)))
                .thenReturn(updatedTask);

        mockMvc.perform(put("/tasks/update/10")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"));

        verify(taskService).updateTaskForUser(
                eq(10L), any(Task.class), eq(email));
    }

}
