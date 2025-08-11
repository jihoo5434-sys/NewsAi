package dev.newsai.news;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;

@Component
public class NewsApiClient {

    @Value("${keys.newsapi}")
    private String key;

    @Value("${news.domains:}")
    private String domains;           // 콤마 구분 리스트

    @Value("${news.excludeDomains:}")
    private String excludeDomains;    // 콤마 구분 리스트

    private final RestTemplate rest = new RestTemplate();
    private static final String BASE = "https://newsapi.org/v2/everything";

    public String search(String q, int size) {
        UriComponentsBuilder b = UriComponentsBuilder.fromHttpUrl(BASE)
                .queryParam("q", q)
                // 제목/설명에 가중 → 잡다한 본문 매칭 줄이기
                .queryParam("searchIn", "title,description")
                // 최근 7일만
                .queryParam("from", LocalDate.now().minusDays(7))
                .queryParam("sortBy", "publishedAt")
                .queryParam("pageSize", size);

        if (domains != null && !domains.isBlank()) {
            b.queryParam("domains", domains.replace(" ", ""));
        }
        if (excludeDomains != null && !excludeDomains.isBlank()) {
            b.queryParam("excludeDomains", excludeDomains.replace(" ", ""));
        }

        String url = b.toUriString();

        HttpHeaders h = new HttpHeaders();
        h.set("X-Api-Key", key);
        return rest.exchange(url, HttpMethod.GET, new HttpEntity<>(h), String.class).getBody();
    }
}
