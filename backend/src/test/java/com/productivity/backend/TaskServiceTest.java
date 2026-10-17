package com.productivity.backend;

import com.productivity.backend.service.TaskService;
import com.productivity.backend.exception.UserNotFoundException;
import com.productivity.backend.model.Task;
import com.productivity.backend.model.User;
import com.productivity.backend.repository.TaskRepository;
import com.productivity.backend.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void contextLoads() {
        assertNotNull(taskService);
    }
    

@Test
void saveTask_shouldReturnSavedTask() {

    // Arrange: create a task
    Task task = new Task();
    task.setTitle("Learn JUnit");
    task.setDescription("Practice unit testing");

    // Tell Mockito what the mock repository should return
    when(taskRepository.save(task)).thenReturn(task);

    // Act: call the real service method
    Task result = taskService.saveTask(task);

    // Assert: check the result
    assertNotNull(result);
    assertEquals("Learn JUnit", result.getTitle());

    // Verify: check repository interaction, check whether this was called or not
    verify(taskRepository).save(task);
}


@Test
void getTasksByUserEmail_shouldReturnUsersTasks() {

    // Arrange
    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    Task task = new Task();
    task.setTitle("Learn Mockito");

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));

    when(taskRepository.findByUserId(1L))
            .thenReturn(List.of(task));

    // Act
    List<Task> result =
            taskService.getTasksByUserEmail("test@example.com");

    // Assert
    assertEquals(1, result.size());
    assertEquals("Learn Mockito", result.get(0).getTitle());

    verify(userRepository).findByEmail("test@example.com");
    verify(taskRepository).findByUserId(1L);
}


@Test
void getTasksByUserEmail_shouldThrowExceptionWhenUserNotFound() {
// we didnt arrange any dummy user because we want to return empty to test this case
    // Arrange
    when(userRepository.findByEmail("unknown@example.com"))
            .thenReturn(Optional.empty());

    // Act + Assert
    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.getTasksByUserEmail("unknown@example.com")
    );

    assertEquals("User not found", exception.getMessage());

    // The task repository should never be called
    verifyNoInteractions(taskRepository);
}


@Test
void addTaskForUser_shouldAssignUserAndSaveTask() {

    // Arrange
    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    Task task = new Task();
    task.setTitle("Learn Spring Boot");
    task.setDescription("Practice unit testing");

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));

    when(taskRepository.save(task))
            .thenReturn(task);

    // Act
    Task result = taskService.addTaskForUser(
            task, "test@example.com");

    // Assert
    assertNotNull(result);
    assertSame(user, result.getUser());
    assertEquals("Learn Spring Boot", result.getTitle());

    verify(userRepository).findByEmail("test@example.com");
    verify(taskRepository).save(task);
}

@Test
void getUserFromEmail_shouldReturnUserWhenFound() {

    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));

    User result = taskService.getUserFromEmail("test@example.com");

    assertSame(user, result);
    verify(userRepository).findByEmail("test@example.com");
}

@Test
void getUserFromEmail_shouldThrowExceptionWhenNotFound() {

    when(userRepository.findByEmail("unknown@example.com"))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.getUserFromEmail("unknown@example.com")
    );

    assertEquals("User not found", exception.getMessage());
}

@Test
void updateTaskForUser_shouldUpdateTaskWhenOwnedByUser() {

    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    Task existingTask = new Task();
    existingTask.setUser(user);
    existingTask.setTitle("Old title");
    existingTask.setDescription("Old description");

    Task updatedTask = new Task();
    updatedTask.setTitle("New title");
    updatedTask.setDescription("New description");

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(existingTask));
    when(taskRepository.save(existingTask))
            .thenReturn(existingTask);

    Task result = taskService.updateTaskForUser(
            10L, updatedTask, "test@example.com");

    assertEquals("New title", result.getTitle());
    assertEquals("New description", result.getDescription());
    verify(taskRepository).save(existingTask);
}

@Test
void updateTaskForUser_shouldThrowExceptionWhenTaskNotFound() {

    User user = new User();
    user.setId(1L);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.updateTaskForUser(
                    10L, new Task(), "test@example.com")
    );

    assertEquals("Task not found", exception.getMessage());
    verify(taskRepository, never()).save(any(Task.class));
}

@Test
void updateTaskForUser_shouldRejectTaskOwnedByAnotherUser() {

    User requestingUser = new User();
    requestingUser.setId(1L);
    requestingUser.setEmail("test@example.com");

    User taskOwner = new User();
    taskOwner.setId(2L);

    Task existingTask = new Task();
    existingTask.setUser(taskOwner);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(requestingUser));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(existingTask));

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.updateTaskForUser(
                    10L, new Task(), "test@example.com")
    );

    assertEquals(
            "Not authorized to update this task",
            exception.getMessage()
    );
    verify(taskRepository, never()).save(any(Task.class));
}

//Update when user is not found
@Test
void updateTaskForUser_shouldThrowExceptionWhenUserNotFound() {

    when(userRepository.findByEmail("unknown@example.com"))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.updateTaskForUser(
                    10L, new Task(), "unknown@example.com")
    );

    assertEquals("User not found", exception.getMessage());

    // Task repository should not be accessed
    verifyNoInteractions(taskRepository);
}

//Successful deletion
@Test
void deleteTaskForUser_shouldDeleteTaskWhenOwnedByUser() {

    User user = new User();
    user.setId(1L);

    Task task = new Task();
    task.setUser(user);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(task));

    taskService.deleteTaskForUser(10L, "test@example.com");

    verify(taskRepository).delete(task);
}

//Task doesn't exist
@Test
void deleteTaskForUser_shouldThrowExceptionWhenTaskNotFound() {

    User user = new User();
    user.setId(1L);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.deleteTaskForUser(
                    10L, "test@example.com")
    );

    assertEquals("Task not found", exception.getMessage());
    verify(taskRepository, never()).delete(any(Task.class));
}

//User tries to delete someone else's task
@Test
void deleteTaskForUser_shouldRejectTaskOwnedByAnotherUser() {

    User requestingUser = new User();
    requestingUser.setId(1L);

    User taskOwner = new User();
    taskOwner.setId(2L);

    Task task = new Task();
    task.setUser(taskOwner);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(requestingUser));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(task));

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.deleteTaskForUser(
                    10L, "test@example.com")
    );

    assertEquals(
            "Not authorized to delete this task",
            exception.getMessage()
    );
    verify(taskRepository, never()).delete(any(Task.class));
}
//Task exist
@Test
void deleteTask_shouldDeleteTaskWhenItExists() {

    when(taskRepository.existsById(10L)).thenReturn(true);

    String result = taskService.deleteTask(10L);

    assertEquals("Task deleted successfully", result);
    verify(taskRepository).deleteById(10L);
}

//Task doesn't exist
@Test
void deleteTask_shouldReturnNotFoundWhenTaskDoesNotExist() {

    when(taskRepository.existsById(10L)).thenReturn(false);

    String result = taskService.deleteTask(10L);

    assertEquals("Task not found", result);
    verify(taskRepository, never()).deleteById(anyLong());
}

//Delete when user is not found
@Test
void deleteTaskForUser_shouldThrowExceptionWhenUserNotFound() {

    when(userRepository.findByEmail("unknown@example.com"))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.deleteTaskForUser(
                    10L, "unknown@example.com")
    );

    assertEquals("User not found", exception.getMessage());

    // No task should be deleted or even fetched
    verifyNoInteractions(taskRepository);
}

//successful update
@Test
void updateTask_shouldUpdateExistingTask() {

    Task existingTask = new Task();
    existingTask.setTitle("Old title");
    existingTask.setDescription("Old description");
    existingTask.setCompleted(false);

    Task updatedTask = new Task();
    updatedTask.setTitle("New title");
    updatedTask.setDescription("New description");
    updatedTask.setCompleted(true);

    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(existingTask));
    when(taskRepository.save(existingTask))
            .thenReturn(existingTask);

    Task result = taskService.updateTask(10L, updatedTask);

    assertEquals("New title", result.getTitle());
    assertEquals("New description", result.getDescription());
    assertTrue(result.isCompleted());

    verify(taskRepository).save(existingTask);
}

//Task doesn't exist
@Test
void updateTask_shouldThrowExceptionWhenTaskNotFound() {

    when(taskRepository.findById(10L))
            .thenReturn(Optional.empty());

    UserNotFoundException exception = assertThrows(
            UserNotFoundException.class,
            () -> taskService.updateTask(10L, new Task())
    );

    assertEquals("Task not found", exception.getMessage());
    verify(taskRepository, never()).save(any(Task.class));
}

//Owner can retrieve their task
@Test
void getTaskByIdForUser_shouldReturnTaskWhenOwnedByUser() {

    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    Task task = new Task();
    task.setTitle("My task");
    task.setUser(user);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(task));

    Task result = taskService.getTaskByIdForUser(
            10L, "test@example.com");

    assertSame(task, result);
    assertEquals("My task", result.getTitle());
}

//Reject access to another user's task
@Test
void getTaskByIdForUser_shouldRejectTaskOwnedByAnotherUser() {

    User requestingUser = new User();
    requestingUser.setId(1L);
    requestingUser.setEmail("test@example.com");

    User taskOwner = new User();
    taskOwner.setId(2L);

    Task task = new Task();
    task.setUser(taskOwner);

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(requestingUser));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.of(task));

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.getTaskByIdForUser(
                    10L, "test@example.com"));

    assertEquals(
            "Not authorized to view this task",
            exception.getMessage());
}

//Task doesn't exist
@Test
void getTaskByIdForUser_shouldThrowExceptionWhenTaskNotFound() {

    User user = new User();
    user.setId(1L);
    user.setEmail("test@example.com");

    when(userRepository.findByEmail("test@example.com"))
            .thenReturn(Optional.of(user));
    when(taskRepository.findById(10L))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> taskService.getTaskByIdForUser(
                    10L, "test@example.com"));

    assertEquals("Task not found", exception.getMessage());
}


}
