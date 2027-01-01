package devPilot.backend.services.indexing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import devPilot.backend.services.ai.RagSettings;

@Component
public class CodeChunker {
    private final int chunkSize;
    private final CodeFileFilter fileFilter;

    public CodeChunker(
            @Value("${app.indexing.chunk-size:800}") int chunkSize,
            CodeFileFilter fileFilter) {
        this.chunkSize = Math.max(200, chunkSize);
        this.fileFilter = fileFilter;
    }

    public List<Document> chunkFile(String repoId, String filePath, String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }

        String language = fileFilter.detectLanguage(filePath);
        String[] lines = content.split("\\R", -1);
        List<Document> chunks = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        int startLine = 1;
        int chunkIndex = 0;

        for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
            String line = lines[lineIndex];
            int lineNumber = lineIndex + 1;
            if (text.length() > 0 && text.length() + line.length() + 1 > chunkSize) {
                chunks.add(createChunk(
                        text, repoId, filePath, language, startLine, lineNumber - 1, chunkIndex++));
                text.setLength(0);
                startLine = lineNumber;
            }

            if (line.length() <= chunkSize) {
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(line);
                continue;
            }

            // Keep very long/minified lines bounded while preserving their source line number.
            if (text.length() > 0) {
                chunks.add(createChunk(
                        text, repoId, filePath, language, startLine, lineNumber - 1, chunkIndex++));
                text.setLength(0);
            }
            for (int offset = 0; offset < line.length(); offset += chunkSize) {
                String part = line.substring(offset, Math.min(offset + chunkSize, line.length()));
                chunks.add(createChunk(new StringBuilder(part), repoId, filePath, language,
                        lineNumber, lineNumber, chunkIndex++));
            }
            startLine = lineNumber + 1;
        }

        if (text.length() > 0) {
            chunks.add(createChunk(text, repoId, filePath, language, startLine, lines.length, chunkIndex));
        }
        return chunks;
    }

    private static Map<String, Object> baseMetadata(
            String repoId, String filePath, String language, int startLine, int endLine, int chunkIndex) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put(RagSettings.METADATA_REPO_ID, repoId);
        metadata.put("filePath", filePath);
        metadata.put("language", language);
        metadata.put("startLine", startLine);
        metadata.put("endLine", endLine);
        metadata.put("chunkIndex", chunkIndex);
        return metadata;
    }

    private static Document createChunk(
            StringBuilder text,
            String repoId,
            String filePath,
            String language,
            int startLine,
            int endLine,
            int chunkIndex) {
        return new Document(text.toString(),
                baseMetadata(repoId, filePath, language, startLine, endLine, chunkIndex));
    }
}
