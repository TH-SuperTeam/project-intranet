package com.superteam.intranet.repository;

import com.superteam.intranet.repository.news.NewsRepository;
import com.superteam.intranet.model.news.News;
import com.superteam.intranet.model.news.TargetAudience;
import com.superteam.intranet.model.user.User;
import com.superteam.intranet.model.user.UserType;
import com.superteam.intranet.model.user.UserStatus;
import com.superteam.intranet.model.user.AccessRole;
import com.superteam.intranet.repository.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Set;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@DataJpaTest
@ActiveProfiles("ci")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@EnabledIfEnvironmentVariable(
        named = "RUN_DB_TESTS",
        matches = "true"
)
class NewsRepositoryTest {

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private UserRepository userRepository;

    private News studentNews;
    private News teacherNews;
    private News publicNews;
    private News unpublishedNews;

    @BeforeEach
    void setUp() {
        User author = new User();
        author.setFirstName("Test");
        author.setLastName("Author");
        author.setEmail("news-test@example.com");
        author.setPasswordHash("test-password-hash");
        author.setUserType(UserType.TEACHER);
        author.setAccessRole(AccessRole.ADMIN);
        author.setStatus(UserStatus.ACTIVE);

        userRepository.saveAndFlush(author);

        studentNews = createNews(
                "Schema för studenter",
                TargetAudience.STUDENT,
                true,
                author.getId()
        );

        teacherNews = createNews(
                "Schema för lärare",
                TargetAudience.TEACHER,
                true,
                author.getId()
        );

        publicNews = createNews(
                "Publikt schema",
                TargetAudience.PUBLIC_DASHBOARD,
                true,
                author.getId()
        );

        unpublishedNews = createNews(
                "Opublicerat schema",
                TargetAudience.PUBLIC_DASHBOARD,
                false,
                author.getId()
        );
    }

    @Test
    void repositoryShouldBeAvailable() {
        assertNotNull(newsRepository);
    }

    @Test
    void publicNewsShouldOnlyReturnPublishedPublicNews() {
        // Act
        Page<News> result = newsRepository.findPublishedNewsByAudience(
                TargetAudience.PUBLIC_DASHBOARD,
                PageRequest.of(0, 10)
        );

        // Assert
        assertTrue(result.getContent().contains(publicNews));

        assertFalse(result.getContent().contains(studentNews));
        assertFalse(result.getContent().contains(teacherNews));
        assertFalse(result.getContent().contains(unpublishedNews));
    }

    @ParameterizedTest
    @EnumSource(
            value = TargetAudience.class,
            names = {"STUDENT", "TEACHER"}
    )
    void internalNewsShouldOnlyReturnRequestedAudience(
            TargetAudience audience
    ) {
        // Act
        Page<News> result = newsRepository.findPublishedNewsByAudiences(
                List.of(audience),
                PageRequest.of(0, 10)
        );

        // Assert
        if (audience == TargetAudience.STUDENT) {
            assertTrue(result.getContent().contains(studentNews));
            assertFalse(result.getContent().contains(teacherNews));
        } else {
            assertTrue(result.getContent().contains(teacherNews));
            assertFalse(result.getContent().contains(studentNews));
        }

        assertFalse(result.getContent().contains(publicNews));
        assertFalse(result.getContent().contains(unpublishedNews));
    }

    @ParameterizedTest
    @EnumSource(
            value = TargetAudience.class,
            names = {"STUDENT", "TEACHER"}
    )
    void searchShouldOnlyReturnRequestedAudience(
            TargetAudience audience
    ) {
        // Act
        Page<News> result = newsRepository.searchPublishedNewsByAudiences(
                "schema",
                List.of(audience),
                PageRequest.of(0, 10)
        );

        // Assert
        if (audience == TargetAudience.STUDENT) {
            assertTrue(result.getContent().contains(studentNews));
            assertFalse(result.getContent().contains(teacherNews));
        } else {
            assertTrue(result.getContent().contains(teacherNews));
            assertFalse(result.getContent().contains(studentNews));
        }

        assertFalse(result.getContent().contains(publicNews));
        assertFalse(result.getContent().contains(unpublishedNews));
    }

    @ParameterizedTest
    @EnumSource(
            value = TargetAudience.class,
            names = {"STUDENT", "TEACHER"}
    )
    void directAccessShouldRespectAudience(TargetAudience audience) {
        // Arrange
        List<TargetAudience> audiences = List.of(audience);

        News allowedNews = audience == TargetAudience.STUDENT
                ? studentNews
                : teacherNews;

        News restrictedNews = audience == TargetAudience.STUDENT
                ? teacherNews
                : studentNews;

        // Assert
        assertTrue(newsRepository.findPublishedNewsByIdAndAudiences(
                allowedNews.getId(), audiences
        ).isPresent());

        assertTrue(newsRepository.findPublishedNewsByIdAndAudiences(
                restrictedNews.getId(), audiences
        ).isEmpty());

        assertTrue(newsRepository.findPublishedNewsByIdAndAudiences(
                publicNews.getId(), audiences
        ).isEmpty());
    }

    @Test
    void directAccessShouldNotReturnUnpublishedNews() {
        // Act & Assert
        assertTrue(newsRepository.findPublishedNewsByIdAndAudiences(
                unpublishedNews.getId(),
                List.of(TargetAudience.PUBLIC_DASHBOARD)
        ).isEmpty());
    }

    private News createNews(
            String title,
            TargetAudience audience,
            boolean published,
            Long userId
    ) {
        News news = new News();
        news.setTitle(title);
        news.setContent("Test content");
        news.setTargetAudience(Set.of(audience));
        news.setPublished(published);
        news.setUserId(userId);

        return newsRepository.saveAndFlush(news);
    }
}