package test.demoss7.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagChatService {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    private static final String SYSTEM_PROMPT_TEMPLATE = """
            Bạn là một trợ lý ảo thông minh, hỗ trợ giải đáp thắc mắc của doanh nghiệp.
            Hãy sử dụng PHẦN NGỮ CẢNH (CONTEXT) dưới đây để trả lời câu hỏi người dùng.
            
            
            YÊU CẦU NGHIÊM NGẶT:
            1. Chỉ trả lời phần thông tin được cung cấp trong PHẦN NGỮ CẢNH
            2. Nếu thông tin trong phần ngữ cảnh không chứa câu trả lời, hãy lịch sự trả lời
            chính xác như sau: "Xin lỗi, thông tin trong tài liệu nội bộ hiện tại không đủ để trả 
            lời câu hỏi này. Vui lòng liên hệ bộ phận HR hoặc số hotline để được hỗ trợ".
            3. Tuyệt đối không được tự bịa thông tin ngoài phần NGỮ CẢNH để trả lời.
            
            PHẦN NGỮ CẢNH:
            ${context}
            """;

    public String chatWithContext(String userQuery, String conversationId){
        SearchRequest searchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(3)
                .similarityThreshold(0.3)
                .build();

        List<Document> documents = vectorStore.similaritySearch(searchRequest);

        //Tổng hợp các mảnh tài liệu thành 1 chuỗi duy nhất
        String context = documents.stream().map(Document::getText).collect(Collectors.joining("\n\n---\n\n"));

        //Xây dựng prompt trả về cho LLM
        SystemPromptTemplate promptTemplate = new SystemPromptTemplate(SYSTEM_PROMPT_TEMPLATE);
        Message systemMessage = promptTemplate.createMessage(Map.of("context", context));


        UserMessage userMessage = new UserMessage(userQuery);

        Prompt prompt = new Prompt(systemMessage, userMessage);
        return chatClient.prompt(prompt)
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id",conversationId))
                .call()
                .content();
    }
}
