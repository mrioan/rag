package com.mario.rag.dto;

import java.util.List;

public record IngestResponse(List<String> chunkIds) {}