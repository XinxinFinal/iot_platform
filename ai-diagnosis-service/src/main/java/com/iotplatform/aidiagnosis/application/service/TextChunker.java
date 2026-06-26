package com.iotplatform.aidiagnosis.application.service;

import lombok.Builder;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 简单文本切分器。
 *
 * @author IoT Platform
 */
@Component
public class TextChunker {

    @Value("${ai-diagnosis.chunk.max-length:800}")
    private int maxLength;

    @Value("${ai-diagnosis.chunk.overlap:120}")
    private int overlap;

    public List<ChunkText> split(String content) {
        if (!StringUtils.hasText(content)) {
            return List.of();
        }
        String normalized = content.replace("\r\n", "\n").trim();
        List<ChunkText> chunks = new ArrayList<>();
        int start = 0;
        int index = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + maxLength);
            int splitAt = findSplitPosition(normalized, start, end);
            String text = normalized.substring(start, splitAt).trim();
            if (StringUtils.hasText(text)) {
                chunks.add(ChunkText.builder()
                        .chunkNo(index++)
                        .title(extractTitle(text, index))
                        .content(text)
                        .build());
            }
            if (splitAt >= normalized.length()) {
                break;
            }
            start = Math.max(splitAt - Math.max(0, overlap), start + 1);
        }
        return chunks;
    }

    private int findSplitPosition(String text, int start, int end) {
        if (end >= text.length()) {
            return text.length();
        }
        int newline = text.lastIndexOf('\n', end);
        if (newline > start + maxLength / 2) {
            return newline;
        }
        int sentence = Math.max(text.lastIndexOf('。', end), text.lastIndexOf('.', end));
        if (sentence > start + maxLength / 2) {
            return sentence + 1;
        }
        return end;
    }

    private String extractTitle(String text, int fallbackNo) {
        String firstLine = text.lines()
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse("知识片段 " + fallbackNo)
                .trim();
        if (firstLine.startsWith("#")) {
            firstLine = firstLine.replaceFirst("^#+", "").trim();
        }
        return firstLine.length() > 80 ? firstLine.substring(0, 80) : firstLine;
    }

    @Data
    @Builder
    public static class ChunkText {
        private int chunkNo;
        private String title;
        private String content;
    }
}
