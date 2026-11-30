
package com.superteam.intranet.service.news;

import com.superteam.intranet.dto.news.CreateNewsRequest;
import com.superteam.intranet.dto.news.NewsResponse;
import com.superteam.intranet.dto.news.UpdateNewsRequest;
import com.superteam.intranet.mapper.news.NewsMapper;
import com.superteam.intranet.model.news.News;

import com.superteam.intranet.model.news.TargetAudience;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.repository.news.NewsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.superteam.intranet.model.user.AccessRole;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

@Service
public class NewsService {

    private final NewsRepository newsRepository;
    private final NewsMapper newsMapper;

    public NewsService(
            NewsRepository newsRepository,
            NewsMapper newsMapper) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
    }

    // Publicera en nyhet.
  @Transactional
public NewsResponse publishNews(
        CreateNewsRequest request,
        Long userId) {

    validatePublicNewsContent(
            request.content(),
            request.targetAudience()
    );

    News news = newsMapper.toEntity(request);

    news.setUserId(userId);
    news.setPublished(true);

    News savedNews = newsRepository.save(news);

    return newsMapper.toResponse(savedNews);
}


    // Hämta publicerade nyheter utifrån användarens roll med paginering och eventuell sökning.
    @Transactional(readOnly = true)
    public Page<NewsResponse> getPublishedNews(
            UserType userType,
            AccessRole accessRole,
            int page,
            int size,
            String search) {

        List<TargetAudience> audiences;

        // Administratörer ser alla målgrupper; övriga ser sin egen användartyp.
        if (accessRole == AccessRole.ADMIN) {
            audiences = List.of(
                    TargetAudience.STUDENT,
                    TargetAudience.TEACHER,
                    TargetAudience.PUBLIC_DASHBOARD
            );
        } else {
            audiences = List.of(
                    TargetAudience.valueOf(userType.name())
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<News> newsPage;

        if (search != null && !search.isBlank()) {
            newsPage = newsRepository.searchPublishedNewsByAudiences(
                    search.trim(),
                    audiences,
                    pageable
            );
        } else {
            newsPage = newsRepository.findPublishedNewsByAudiences(
                    audiences,
                    pageable
            );
        }

        return newsPage.map(newsMapper::toResponse);
    }



    @Transactional(readOnly = true)
    public Page<NewsResponse> getPublicNews() {

        // Dashboarden visar de fem senaste publika nyheterna.
        Pageable pageable = PageRequest.of(
                0,
                5,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return newsRepository
                .findPublishedNewsByAudience(
                        TargetAudience.PUBLIC_DASHBOARD,
                        pageable
                )
                .map(newsMapper::toResponse);
    }

    // Hämta en specifik publicerad nyhet utifrån användarens användartyp.
    public NewsResponse getPublishedNewsById(
            Long id,
            UserType userType,
            AccessRole accessRole) {

        List<TargetAudience> audiences;

        if (accessRole == AccessRole.ADMIN) {
            audiences = List.of(
                    TargetAudience.STUDENT,
                    TargetAudience.TEACHER,
                    TargetAudience.PUBLIC_DASHBOARD
            );
        } else {
            audiences = List.of(
                    TargetAudience.valueOf(userType.name())
            );
        }

        News news = newsRepository
                .findPublishedNewsByIdAndAudiences(id, audiences)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "News not found."
                ));

        return newsMapper.toResponse(news);
    }

    // Ändra en publicerad nyhet.
    @Transactional
    public NewsResponse updatePublishedNews(
            Long id,
            UpdateNewsRequest request) {

        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "News not found."
                ));

        if (!news.isPublished()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only published news can be edited."
            );
        }

        validatePublicNewsContent(
        request.content(),
        request.targetAudience()
);

        news.setTitle(request.title().trim());
        news.setContent(request.content().trim());
        news.setTargetAudience(request.targetAudience());

        if (request.newsImageUrl() != null) {
            news.setNewsImageUrl(request.newsImageUrl().trim());
        } else {
            news.setNewsImageUrl(null);
        }

        News updatedNews = newsRepository.save(news);

        return newsMapper.toResponse(updatedNews);
    }

    // Ta bort en nyhet.
    @Transactional
    public void deleteNews(Long id) {

        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "News not found."
                ));

        newsRepository.delete(news);
    }

    private void validatePublicNewsContent(
        String content,
        Set<TargetAudience> targetAudience) {

    // Informationsskärmen har en gräns på 300 tecken per nyhet.
    if (targetAudience.contains(TargetAudience.PUBLIC_DASHBOARD)
            && content.trim().length() > 300) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nyheter för informationsskärmen får innehålla max 300 tecken."
        );
    }
}
}
