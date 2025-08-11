package dev.newsai.web;

import dev.newsai.news.NewsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class NewsController {
    private final NewsService svc;

    public NewsController(NewsService svc) {
        this.svc = svc;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/news/search")
    public String search(@RequestParam("q") String q, Model model) {
        System.out.println("[CTRL] /news/search q=" + q);
        model.addAttribute("q", q);
        model.addAttribute("items", svc.searchAndSummarize(q));
        return "index";
    }
}
