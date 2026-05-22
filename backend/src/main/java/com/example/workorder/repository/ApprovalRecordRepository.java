package com.example.workorder.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.ApprovalRecord;

public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecord, Long> {

    List<ApprovalRecord> findByWorkOrderIdOrderByCreatedAtAsc(Long workOrderId);
}
