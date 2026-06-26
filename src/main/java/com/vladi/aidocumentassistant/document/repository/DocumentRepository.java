package com.vladi.aidocumentassistant.document.repository;

import com.vladi.aidocumentassistant.document.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
}
