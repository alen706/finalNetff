package com.netflixclone.repository;

import com.netflixclone.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    List<Episode> findByTitleIdOrderBySeasonNumberAscEpisodeNumberAsc(Long titleId);

    List<Episode> findByTitleIdAndSeasonNumberOrderByEpisodeNumberAsc(Long titleId, Integer seasonNumber);
}
