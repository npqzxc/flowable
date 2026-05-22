package com.example.workorder.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.DynamicForm;

public interface DynamicFormRepository extends JpaRepository<DynamicForm, Long> {

    Optional<DynamicForm> findByFormCode(String formCode);

    boolean existsByFormCode(String formCode);
}
