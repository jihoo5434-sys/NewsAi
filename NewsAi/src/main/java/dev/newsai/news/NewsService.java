package dev.newsai.news;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.newsai.ai.GeminiClient;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class NewsService {
    private final NewsApiClient newsApi;
    private final GNewsClient gNewsApi;
    private final GeminiClient gemini;
    private final ObjectMapper om = new ObjectMapper();

    public NewsService(NewsApiClient newsApi, GNewsClient gNewsApi, GeminiClient gemini) {
        this.newsApi = newsApi;
        this.gNewsApi = gNewsApi;
        this.gemini = gemini;
    }

    public List<Map<String,String>> searchAndSummarize(String q) {
        try {
            String json = gNewsApi.search(q, 10);
            System.out.println("[NewsAPI raw] " + json);

            JsonNode root = om.readTree(json);
            if (!"ok".equalsIgnoreCase(root.path("status").asText())) {
                String code = root.path("code").asText("");
                String message = root.path("message").asText("");
                return List.of(Map.of("error", "NewsAPI 오류: " + code + " - " + message));
            }

            List<Map<String,String>> out = new ArrayList<>();
            for (JsonNode a : root.path("articles")) {
                String title = a.path("title").asText("");
                String url = a.path("url").asText("");
                String desc = a.path("description").asText("");
                String content = a.path("content").asText("");

                // 🔎 한글 포함 여부 체크(제목/설명)
                String baseText = (title + " " + desc);
                if (!baseText.matches(".*[가-힣].*")) continue;

                String merged = (title + "\n" + desc + "\n" + content).trim();
                String summary = merged.isBlank() ? "" : gemini.summarize(merged);

                out.add(Map.of("title", title, "url", url, "summary", summary));
            }

            if (out.isEmpty()) return List.of(Map.of("error", "한국어로 된 최신 기사를 찾지 못했습니다."));
            return out;
        } catch (Exception e) {
            return List.of(Map.of("error", e.getMessage()));
        }
    }



}
