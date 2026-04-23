package com.productivity.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.productivity.backend.model.Task;

public interface TaskRepository extends JpaRepository<Task,Long>{

	List <Task> findByUserId(long userId);
}
