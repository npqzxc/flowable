package com.example.workorder.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.ProcessModel;

public interface ProcessModelRepository extends JpaRepository<ProcessModel, Long> {

    Optional<ProcessModel> findByModelKey(String modelKey);

    boolean existsByModelKey(String modelKey);
}
