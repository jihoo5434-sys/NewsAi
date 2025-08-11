package dev.newsai.news;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GNewsClient {
    @Value("${keys.gnews}") private String key;
    private final RestTemplate rest = new RestTemplate();
    private static final String BASE = "https://gnews.io/api/v4/search";

    public String search(String q, int size) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE)
                .queryParam("q", q)
                .queryParam("lang", "ko")
                .queryParam("country", "kr")
                .queryParam("max", size)
                .queryParam("apikey", key)
                .toUriString();
        return rest.exchange(url, HttpMethod.GET, new HttpEntity<>(new HttpHeaders()), String.class).getBody();
    }
}
