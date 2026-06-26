package com.vladi.aidocumentassistant.document.repository;

import com.vladi.aidocumentassistant.document.entity.DocumentContent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentContentRepository extends JpaRepository<DocumentContent, Long> {
}
