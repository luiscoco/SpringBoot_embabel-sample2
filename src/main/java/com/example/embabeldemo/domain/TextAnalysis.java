package com.example.embabeldemo.domain;

import java.util.List;

public record TextAnalysis(String originalText, int wordCount, List<String> keyPhrases) {}
