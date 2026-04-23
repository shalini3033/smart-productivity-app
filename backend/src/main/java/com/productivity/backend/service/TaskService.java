package com.productivity.backend.service;

import com.productivity.backend.exception.UserNotFoundException;
import com.productivity.backend.model.Task;
import com.productivity.backend.model.User;
import com.productivity.backend.repository.TaskRepository;
import com.productivity.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

   @Autowired
   private TaskRepository taskRepository;
   
   @Autowired
   private UserRepository userRepository;
   
   //create task
   public Task saveTask(Task task) {
	   return taskRepository.save(task);
   } 
   
   //get task by user
   
   public List<Task> getTasksByUserEmail(String email) {

	    User user =userRepository
	                    .findByEmail(email)
	                    .orElseThrow(() ->
	                            new RuntimeException("User not found"));

	    return taskRepository.findByUserId(user.getId());
	}
   
   //common method
   public User getUserFromEmail(String email) {

	    return userRepository
	            .findByEmail(email)
	            .orElseThrow(() ->
	                    new RuntimeException("User not found"));

	}
   
   //post 
   
   public Task addTaskForUser(
	        Task task,
	        String email) {

	    User user =
	            getUserFromEmail(email);

	    task.setUser(user);

	    return taskRepository.save(task);
	}
   
   //put 
   public Task updateTaskForUser(
	        Long taskId,
	        Task updatedTask,
	        String email) {

	    User user =
	            getUserFromEmail(email);

	    Task task =
	            taskRepository
	                    .findById(taskId)
	                    .orElseThrow(() ->
	                            new RuntimeException("Task not found"));

	    // Safety check
	    if (task.getUser().getId() != user.getId()) {

	        throw new RuntimeException(
	                "Not authorized to update this task");
	    }

	    task.setTitle(updatedTask.getTitle());
	    task.setDescription(updatedTask.getDescription());

	    return taskRepository.save(task);
	}
   
   //delete 
   
   public void deleteTaskForUser(
	        Long taskId,
	        String email) {

	    User user =
	            getUserFromEmail(email);

	    Task task =
	            taskRepository
	                    .findById(taskId)
	                    .orElseThrow(() ->
	                            new RuntimeException("Task not found"));

	    if (task.getUser().getId() != user.getId()) {

	        throw new RuntimeException(
	                "Not authorized to delete this task");
	    }

	    taskRepository.delete(task);
	}
   
   //delete task
   
   public String deleteTask(Long taskId) {
	   
	   if (!taskRepository.existsById(taskId)) {
	        return "Task not found";
	    }else {
	    	taskRepository.deleteById(taskId);
	    	return "Task deleted successfully";
	    }
	   
   }
   
   public Task updateTask(Long taskId, Task updatedTask) {

	    Task existingTask = taskRepository.findById(taskId)
	            .orElseThrow(() ->
	                    new UserNotFoundException("Task not found"));

	    existingTask.setTitle(updatedTask.getTitle());
	    existingTask.setDescription(updatedTask.getDescription());
	    existingTask.setCompleted(updatedTask.isCompleted());

	    return taskRepository.save(existingTask);
	}

	public Task getTaskById(Long taskId) {
		return taskRepository.findById(taskId).orElseThrow(() ->
        new UserNotFoundException("Task not found"));
	}
   
}
