package com.campus.smartcampus.repository;

import com.campus.smartcampus.model.CampusResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<CampusResource, Long> {
}