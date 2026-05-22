package com.example.workorder.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.CarbonCopyRecord;

public interface CarbonCopyRecordRepository extends JpaRepository<CarbonCopyRecord, Long> {

    List<CarbonCopyRecord> findByUsernameOrderByCreatedAtDesc(String username);

    List<CarbonCopyRecord> findByWorkOrderId(Long workOrderId);
}
