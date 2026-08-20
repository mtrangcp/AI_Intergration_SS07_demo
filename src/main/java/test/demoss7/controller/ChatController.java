package test.demoss7.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import test.demoss7.service.IngestService;
import test.demoss7.service.RagChatService;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {
    private final IngestService  ingestService;
    private final RagChatService ragChatService;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingest(@RequestParam("file") MultipartFile file){
        Resource resource = file.getResource();

        return ResponseEntity.ok().body("Tài liệu: "+file.getOriginalFilename()+" "+ingestService.ingestDocument(resource));
    }

    @GetMapping
    public String chat(@RequestParam String userMessage,
                       @RequestParam String conversationId){
        return ragChatService.chatWithContext(userMessage,conversationId);
    }
}
