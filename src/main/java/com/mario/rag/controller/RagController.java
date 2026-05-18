package com.mario.rag.controller;

import com.mario.rag.dto.AskRequest;
import com.mario.rag.dto.AskResponse;
import com.mario.rag.dto.IngestRequest;
import com.mario.rag.dto.IngestResponse;
import com.mario.rag.service.RagService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ingest")
    public IngestResponse ingest(@RequestBody IngestRequest request) {
        return new IngestResponse(ragService.ingest(request.document()));
    }

    @PostMapping("/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        return ragService.ask(request.question());
    }
}