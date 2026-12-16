package com.josamtechie.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RagPdfDataFeeder
{
    private final VectorStore vectorStore;

    @Value("classpath:josamtechie-technologies-employee-handbook-rag.pdf")
    private Resource pdfResource;

    public RagPdfDataFeeder(VectorStore vectorStore)
    {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void feedDataToVectorStore()
    {
        // Read the PDF document using TikaDocumentReader
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(pdfResource);

        // Split the document into chunks using TokenTextSplitter
        List<Document> documents = tikaDocumentReader.get();
        TextSplitter textSplitter = TokenTextSplitter.builder()
                .withChunkSize(20)
                .withMaxNumChunks(200)
                .build();
        List<Document> documentChunk = textSplitter.split(documents);

        // Add the document chunks to the vector store
        vectorStore.add(documentChunk);
    }

}
