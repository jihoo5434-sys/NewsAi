package dev.newsai.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {
    @Value("${keys.gemini}")
    private String geminiKey;
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper om = new ObjectMapper();
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1/models/gemini-1.5-flash:generateContent?key=%s";

    public String summarize(String text) {
        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("role","user","parts", List.of(Map.of("text",
                                    "다음 한국어 뉴스를 세 줄로 요약하고 핵심은 굵게:\n\n"+text)))
                    ),
                    "generationConfig", Map.of("maxOutputTokens", 380, "temperature", 0.3)
            );
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(om.writeValueAsString(body), headers);
            var res = rest.exchange(String.format(URL, geminiKey), HttpMethod.POST, entity, String.class);
            Map<?,?> root = om.readValue(res.getBody(), Map.class);
            var candidates = (List<Map<String,Object>>) root.get("candidates");
            if (candidates==null || candidates.isEmpty()) return "(요약 없음)";
            var parts = (List<Map<String,Object>>) ((Map<String,Object>)candidates.get(0).get("content")).get("parts");
            StringBuilder sb = new StringBuilder();
            for (var p: parts) if (p.get("text")!=null) sb.append(p.get("text"));
            return sb.toString().trim();
        } catch (Exception e) { return "(요약 실패) "+e.getMessage(); }
    }
}
