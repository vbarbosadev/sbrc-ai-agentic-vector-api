package com.seap.vectorsearchapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

@Configuration
public class DataLoaderConfig {

    private static final Logger logger = LoggerFactory.getLogger(DataLoaderConfig.class);

    @Value("classpath:${app.document.filename}")
    private Resource resource;

    @Bean
    ApplicationRunner loadPdfData(VectorStore vectorStore) {
        return args -> {
            String filename = resource.getFilename();
            logger.info("Loading data from file {}", filename);

            List<Document> existing = vectorStore.similaritySearch(
                    SearchRequest.builder().query("verificacao")
                            .topK(1)
                            .filterExpression("file_name == '" + filename + "'").build()
            );

            if (!existing.isEmpty()) {
                logger.info("Document {} exists in database", filename);
                return;
            }

            logger.info("New document {} will be running", filename);

            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            TokenTextSplitter splitter = new TokenTextSplitter();

            List<Document> documents = splitter.apply(pdfReader.get());

            int total = documents.size();
            for (int i = 0; i < total; i++) {
                Document document = documents.get(i);
                document.getMetadata().put("file_name", filename);
                logger.info("Processing chunk {}/{}", i+1, total);

                try {
                    vectorStore.add(List.of(document));

                    if(i < total -1) {
                        Thread.sleep(2000);
                    }
                } catch (Exception e) {
                    logger.error("Error processing chunk {}: {}", i, e.getMessage());

                }
            }
            logger.info("Document {} finished", filename);
        };
    }

}
