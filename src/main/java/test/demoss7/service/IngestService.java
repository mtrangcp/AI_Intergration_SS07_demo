package test.demoss7.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import org.springframework.ai.document.Document;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IngestService {
    private final PgVectorStore pgVectorStore;

    public String ingestDocument(Resource resource) {
        if(resource == null || !resource.exists()){
            throw new IllegalArgumentException("Tài liệu không tồn tại");
        }
        //Đọc tài liệu từ các file pdf hoặc markdown
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> documents = reader.get();

        //Chia thành các khối nhỏ
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(5)
                .withKeepSeparator(true)
                .withMaxNumChunks(10000)
                .build();

        List<Document> chunkedDocuments = splitter.apply(documents);

        //Sử dụng pgvector để vector hóa và lưu vào bảng vector_store trên PostgreSql
        pgVectorStore.accept(chunkedDocuments);
        return "Đã được vector hóa và lưu vào CSDL";
    }


}
