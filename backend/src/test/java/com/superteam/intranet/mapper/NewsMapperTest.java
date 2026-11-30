
package com.superteam.intranet.mapper;

import com.superteam.intranet.mapper.news.NewsMapper;

import com.superteam.intranet.dto.news.CreateNewsRequest;
import com.superteam.intranet.dto.news.NewsResponse;
import com.superteam.intranet.model.news.News;
import com.superteam.intranet.model.news.TargetAudience;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NewsMapperTest {

    private final NewsMapper newsMapper = new NewsMapper();

    @Test
    void toEntityShouldMapCreateNewsRequestCorrectly() {
        // Arrange
        CreateNewsRequest request = new CreateNewsRequest(
                "Viktig information",
                "Skolan håller stängt på fredag.",
                Set.of(TargetAudience.STUDENT),
                null
        );

        // Act
        News news = newsMapper.toEntity(request);

        // Assert
        assertEquals("Viktig information", news.getTitle());
        assertEquals(
                "Skolan håller stängt på fredag.",
                news.getContent()
        );
        assertEquals(
                Set.of(TargetAudience.STUDENT),
                news.getTargetAudience()
        );
        assertFalse(news.isPublished());
    }

    @Test
    void toResponseShouldMapNewsCorrectly() {
        // Arrange
        News news = new News();
        news.setTitle("Viktig information");
        news.setContent("Skolan håller stängt på fredag.");
        news.setUserId(5L);
        news.setPublished(true);
        news.setTargetAudience(Set.of(TargetAudience.TEACHER));

        // Act
        NewsResponse response = newsMapper.toResponse(news);

        // Assert
        assertEquals("Viktig information", response.title());
        assertEquals(
                "Skolan håller stängt på fredag.",
                response.content()
        );
        assertEquals(5L, response.userId());
        assertTrue(response.isPublished());
        assertEquals(
                Set.of(TargetAudience.TEACHER),
                response.targetAudience()
        );
        assertEquals(news.getCreatedAt(), response.createdAt());
    }
}
