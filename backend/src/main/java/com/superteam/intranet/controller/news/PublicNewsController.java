package com.superteam.intranet.controller.news;

import com.superteam.intranet.dto.news.NewsResponse;
import com.superteam.intranet.service.news.NewsService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/news")
public class PublicNewsController {

    private final NewsService newsService;

    public PublicNewsController(NewsService newsService) {
        this.newsService = newsService;
    }
    // Hämtar nyheter som är tillgängliga publikt.
    @GetMapping
    public Page<NewsResponse> getPublicNews() {
        return newsService.getPublicNews();
    }
}