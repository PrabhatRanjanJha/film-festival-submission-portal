package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Festival;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FestivalRepository extends JpaRepository<Festival, Long> {
}