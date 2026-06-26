package com.vladi.aidocumentassistant.document.service;

import com.vladi.aidocumentassistant.document.entity.Document;
import com.vladi.aidocumentassistant.document.entity.DocumentContent;
import com.vladi.aidocumentassistant.document.entity.DocumentStatus;
import com.vladi.aidocumentassistant.document.processing.PdfExtractor;
import com.vladi.aidocumentassistant.document.repository.DocumentContentRepository;
import com.vladi.aidocumentassistant.document.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.print.Doc;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentContentRepository documentContentRepository;
    private final PdfExtractor pdfExtractor;
    private final Path uploadDir = Paths.get("uploads");

    public DocumentService(DocumentRepository documentRepository, DocumentContentRepository documentContentRepository, PdfExtractor pdfExtractor) {
        this.documentRepository = documentRepository;
        this.documentContentRepository = documentContentRepository;
        this.pdfExtractor = pdfExtractor;
    }

    public List<Document> findAllDocuments() {
        return documentRepository.findAll();
    }

    public Document uploadDocument(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            String originalFileName = file.getOriginalFilename();

            if (originalFileName == null || !originalFileName.toLowerCase().endsWith(".pdf")) {
                throw new RuntimeException("Only PDF files are supported");
            }

            Files.createDirectories(uploadDir);

            String storedFileName = UUID.randomUUID() + ".pdf";
            Path targetPath = uploadDir.resolve(storedFileName);

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            Document document = new Document();
            document.setOriginalFileName(originalFileName);
            document.setStoredFileName(storedFileName);
            document.setStatus(DocumentStatus.READY);
            document.setUploadedAt(LocalDateTime.now());

            String output = pdfExtractor.extractText(file);
            System.out.println("Extracted text: " + output);

            Document savedDocument = documentRepository.save(document);

            DocumentContent documentContent = new DocumentContent();
            documentContent.setDocument(document);
            documentContent.setContent(output);

            documentContentRepository.save(documentContent);

            return savedDocument;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

}
