
package com.superteam.intranet.service;

import com.superteam.intranet.service.news.NewsService;

import com.superteam.intranet.mapper.news.NewsMapper;
import com.superteam.intranet.model.news.News;
import com.superteam.intranet.model.news.TargetAudience;
import com.superteam.intranet.repository.news.NewsRepository;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.dto.news.NewsResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class NewsServiceTest {

    @Mock
    private NewsRepository newsRepository;

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsService newsService;

    @Test
    void deleteNewsShouldDeleteExistingNews() {
        // Arrange
        News news = new News();

        when(newsRepository.findById(1L))
                .thenReturn(Optional.of(news));

        // Act
        newsService.deleteNews(1L);

        // Assert
        verify(newsRepository).delete(news);
    }

    @Test
    void deleteNewsShouldThrow404WhenNewsDoesNotExist() {
        // Arrange
        when(newsRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> newsService.deleteNews(999L)
        );

        // Assert
        assertEquals(404, exception.getStatusCode().value());
        assertEquals("News not found.", exception.getReason());

        verifyNoInteractions(newsMapper);
    }

    @Test
    void publicNewsShouldOnlyRequestPublicDashboardAudience() {
        // Arrange
        Pageable pageable = PageRequest.of(
                0,
                5,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(newsRepository.findPublishedNewsByAudience(
                TargetAudience.PUBLIC_DASHBOARD,
                pageable
        )).thenReturn(Page.empty());

        // Act
        assertNotNull(newsService.getPublicNews());

        // Assert
        verify(newsRepository).findPublishedNewsByAudience(
                TargetAudience.PUBLIC_DASHBOARD,
                pageable
        );

        verifyNoMoreInteractions(newsRepository);
    }

    @ParameterizedTest
    @EnumSource(UserType.class)
    void regularUserShouldOnlyRequestOwnAudience(UserType userType) {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.valueOf(userType.name())
        );

        Pageable pageable = PageRequest.of(
                0, 10, Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(newsRepository.findPublishedNewsByAudiences(
                audiences, pageable
        )).thenReturn(Page.empty());

        // Act
        newsService.getPublishedNews(
                userType, AccessRole.USER, 0, 10, null
        );

        // Assert
        verify(newsRepository).findPublishedNewsByAudiences(
                audiences, pageable
        );

        verifyNoMoreInteractions(newsRepository);
    }

    @Test
    void adminShouldRequestAllAudiences() {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.STUDENT,
                TargetAudience.TEACHER,
                TargetAudience.PUBLIC_DASHBOARD
        );

        Pageable pageable = PageRequest.of(
                0, 10, Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(newsRepository.findPublishedNewsByAudiences(
                audiences, pageable
        )).thenReturn(Page.empty());

        // Act
        newsService.getPublishedNews(
                UserType.TEACHER, AccessRole.ADMIN, 0, 10, null
        );

        // Assert
        verify(newsRepository).findPublishedNewsByAudiences(
                audiences, pageable
        );

        verifyNoMoreInteractions(newsRepository);
    }

    @ParameterizedTest
    @EnumSource(UserType.class)
    void regularUserShouldOnlySearchWithinOwnAudience(UserType userType) {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.valueOf(userType.name())
        );

        Pageable pageable = PageRequest.of(
                0, 10, Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(newsRepository.searchPublishedNewsByAudiences(
                "schema", audiences, pageable
        )).thenReturn(Page.empty());

        // Act
        newsService.getPublishedNews(
                userType, AccessRole.USER, 0, 10, "schema"
        );

        // Assert
        verify(newsRepository).searchPublishedNewsByAudiences(
                "schema", audiences, pageable
        );

        verifyNoMoreInteractions(newsRepository);
    }

    @ParameterizedTest
    @EnumSource(UserType.class)
    void regularUserShouldNotAccessNewsOutsideOwnAudience(UserType userType) {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.valueOf(userType.name())
        );

        when(newsRepository.findPublishedNewsByIdAndAudiences(
                42L, audiences
        )).thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> newsService.getPublishedNewsById(
                        42L, userType, AccessRole.USER
                )
        );

        // Assert
        assertEquals(404, exception.getStatusCode().value());
        assertEquals("News not found.", exception.getReason());

        verify(newsRepository).findPublishedNewsByIdAndAudiences(
                42L, audiences
        );

        verifyNoInteractions(newsMapper);
        verifyNoMoreInteractions(newsRepository);
    }

    @ParameterizedTest
    @EnumSource(UserType.class)
    void regularUserShouldAccessNewsWithinOwnAudience(UserType userType) {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.valueOf(userType.name())
        );

        News news = new News();
        NewsResponse response = mock(NewsResponse.class);

        when(newsRepository.findPublishedNewsByIdAndAudiences(
                42L, audiences
        )).thenReturn(Optional.of(news));

        when(newsMapper.toResponse(news)).thenReturn(response);

        // Act
        NewsResponse result = newsService.getPublishedNewsById(
                42L, userType, AccessRole.USER
        );

        // Assert
        assertEquals(response, result);

        verify(newsRepository).findPublishedNewsByIdAndAudiences(
                42L, audiences
        );

        verify(newsMapper).toResponse(news);
    }

    @Test
    void adminShouldAccessNewsFromAllAudiences() {
        // Arrange
        List<TargetAudience> audiences = List.of(
                TargetAudience.STUDENT,
                TargetAudience.TEACHER,
                TargetAudience.PUBLIC_DASHBOARD
        );

        News news = new News();
        NewsResponse response = mock(NewsResponse.class);

        when(newsRepository.findPublishedNewsByIdAndAudiences(
                42L, audiences
        )).thenReturn(Optional.of(news));

        when(newsMapper.toResponse(news)).thenReturn(response);

        // Act
        NewsResponse result = newsService.getPublishedNewsById(
                42L, UserType.TEACHER, AccessRole.ADMIN
        );

        // Assert
        assertEquals(response, result);

        verify(newsRepository).findPublishedNewsByIdAndAudiences(
                42L, audiences
        );

        verify(newsMapper).toResponse(news);
    }
}

