package com.netflixclone.repository;

import com.netflixclone.model.MyListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MyListRepository extends JpaRepository<MyListItem, Long> {
    Optional<MyListItem> findByTitleId(Long titleId);

    boolean existsByTitleId(Long titleId);

    void deleteByTitleId(Long titleId);
}
