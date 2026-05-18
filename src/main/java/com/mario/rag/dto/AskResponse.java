package com.mario.rag.dto;

import java.util.List;

public record AskResponse(String answer, List<String> citations) {}