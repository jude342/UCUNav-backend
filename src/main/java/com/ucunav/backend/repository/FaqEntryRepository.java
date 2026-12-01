package com.ucunav.backend.repository;

import com.ucunav.backend.entity.FaqEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqEntryRepository extends JpaRepository<FaqEntry, Long> {
}
