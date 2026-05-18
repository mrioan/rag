package com.mario.rag.service;

import com.mario.rag.dto.AskResponse;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    // ~375 words ≈ 500 tokens (1 token ≈ 0.75 words); 75-word overlap ≈ 100 tokens
    private static final int CHUNK_WORDS = 375;
    private static final int OVERLAP_WORDS = 75;

    private final VectorStore vectorStore;
    private final ChatModel chatModel;

    public RagService(VectorStore vectorStore, @Qualifier("openAiChatModel") ChatModel chatModel) {
        this.vectorStore = vectorStore;
        this.chatModel = chatModel;
    }

    public List<String> ingest(String text) {
        List<Document> docs = splitIntoChunks(text).stream()
                .map(Document::new)
                .toList();
        vectorStore.add(docs);
        return docs.stream().map(Document::getId).toList();
    }

    public AskResponse ask(String question) {
        List<Document> relevant = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(5).build()
        );

        String context = relevant.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        String promptText = """
                Answer the question using only the context below. \
                If the answer cannot be found in the context, say so.

                Context:
                %s

                Question: %s
                """.formatted(context, question);

        String answer = chatModel.call(new Prompt(promptText))
                .getResult()
                .getOutput()
                .getText();

        List<String> citations = relevant.stream().map(Document::getId).toList();
        return new AskResponse(answer, citations);
    }

    private List<String> splitIntoChunks(String text) {
        String[] words = text.split("\\s+");
        List<String> chunks = new ArrayList<>();
        int i = 0;
        while (i < words.length) {
            int end = Math.min(i + CHUNK_WORDS, words.length);
            chunks.add(String.join(" ", Arrays.copyOfRange(words, i, end)));
            if (end == words.length) break;
            i += CHUNK_WORDS - OVERLAP_WORDS;
        }
        return chunks;
    }
}