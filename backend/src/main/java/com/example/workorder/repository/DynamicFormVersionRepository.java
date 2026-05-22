package com.example.workorder.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.workorder.entity.DynamicForm;
import com.example.workorder.entity.DynamicFormVersion;

public interface DynamicFormVersionRepository extends JpaRepository<DynamicFormVersion, Long> {

    List<DynamicFormVersion> findByFormOrderByVersionNoDesc(DynamicForm form);

    Optional<DynamicFormVersion> findByFormAndVersionNo(DynamicForm form, Integer versionNo);

    Optional<DynamicFormVersion> findFirstByFormOrderByVersionNoDesc(DynamicForm form);
}
