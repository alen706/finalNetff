package com.netflixclone.repository;

import com.netflixclone.model.Title;
import com.netflixclone.model.Title.TitleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TitleRepository extends JpaRepository<Title, Long> {

    List<Title> findByType(TitleType type);

    List<Title> findByIsTop10TrueOrderByPopularityScoreDesc();

    List<Title> findByIsFeaturedTrue();

    @Query("SELECT t FROM Title t ORDER BY t.popularityScore DESC")
    List<Title> findPopular();

    @Query("SELECT t FROM Title t ORDER BY t.releaseDate DESC")
    List<Title> findLatest();

    @Query("SELECT t FROM Title t JOIN t.genres g WHERE g.id = :genreId")
    List<Title> findByGenreId(@Param("genreId") Long genreId);

    @Query("SELECT t FROM Title t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Title> search(@Param("query") String query);

    List<Title> findByTypeOrderByPopularityScoreDesc(TitleType type);
}
