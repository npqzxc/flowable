package com.example.workorder.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findByApplicantUsernameOrderByCreatedAtDesc(String username);

    Optional<WorkOrder> findByProcessInstanceId(String processInstanceId);
}
