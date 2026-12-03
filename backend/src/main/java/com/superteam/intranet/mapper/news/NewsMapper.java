package com.superteam.intranet.mapper.news;

import com.superteam.intranet.dto.news.CreateNewsRequest;
import com.superteam.intranet.dto.news.NewsResponse;
import com.superteam.intranet.model.news.News;
import org.springframework.stereotype.Component;

@Component
public class NewsMapper {

    public News toEntity(CreateNewsRequest request) {
        News news = new News();

        news.setTitle(request.title().trim());
        news.setContent(request.content().trim());
        news.setTargetAudience(request.targetAudience());

        if (request.newsImageUrl() != null) {
            news.setNewsImageUrl(request.newsImageUrl().trim());
        } else {
            news.setNewsImageUrl(null);
        }

        return news;
    }

    public NewsResponse toResponse(News news) {
        return new NewsResponse(
                news.getId(),
                news.getTitle(),
                news.getContent(),
                news.getUserId(),
                news.isPublished(),
                news.getTargetAudience(),
                news.getCreatedAt(),
                news.getNewsImageUrl()
        );
    }
}
