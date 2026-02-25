package com.netflixclone.repository;

import com.netflixclone.model.Title;
import com.netflixclone.model.Title.TitleType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TitleRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TitleRepository titleRepository;

    @Test
    void testFindByType() {
        Title film = new Title();
        film.setName("Test Film");
        film.setType(TitleType.FILM);
        film.setYear(2020);
        entityManager.persistAndFlush(film);

        Title series = new Title();
        series.setName("Test Series");
        series.setType(TitleType.SERIES);
        series.setYear(2021);
        entityManager.persistAndFlush(series);

        List<Title> films = titleRepository.findByType(TitleType.FILM);
        assertThat(films).hasSize(1);
        assertThat(films.get(0).getType()).isEqualTo(TitleType.FILM);
    }

    @Test
    void testFindByIsFeaturedTrue() {
        Title featured = new Title();
        featured.setName("Featured Title");
        featured.setType(TitleType.FILM);
        featured.setIsFeatured(true);
        entityManager.persistAndFlush(featured);

        Title notFeatured = new Title();
        notFeatured.setName("Regular Title");
        notFeatured.setType(TitleType.FILM);
        notFeatured.setIsFeatured(false);
        entityManager.persistAndFlush(notFeatured);

        List<Title> featuredTitles = titleRepository.findByIsFeaturedTrue();
        assertThat(featuredTitles).hasSize(1);
        assertThat(featuredTitles.get(0).getIsFeatured()).isTrue();
    }

    @Test
    void testSearch() {
        Title title1 = new Title();
        title1.setName("Inception");
        title1.setDescription("A dream within a dream");
        title1.setType(TitleType.FILM);
        entityManager.persistAndFlush(title1);

        Title title2 = new Title();
        title2.setName("Matrix");
        title2.setDescription("Reality simulation");
        title2.setType(TitleType.FILM);
        entityManager.persistAndFlush(title2);

        List<Title> results = titleRepository.search("dream");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Inception");
    }

    @Test
    void testFindPopular() {
        Title popular1 = new Title();
        popular1.setName("Popular 1");
        popular1.setType(TitleType.FILM);
        popular1.setPopularityScore(100);
        entityManager.persistAndFlush(popular1);

        Title popular2 = new Title();
        popular2.setName("Popular 2");
        popular2.setType(TitleType.FILM);
        popular2.setPopularityScore(50);
        entityManager.persistAndFlush(popular2);

        List<Title> popular = titleRepository.findPopular();
        assertThat(popular).hasSize(2);
        assertThat(popular.get(0).getPopularityScore()).isGreaterThanOrEqualTo(popular.get(1).getPopularityScore());
    }
}
