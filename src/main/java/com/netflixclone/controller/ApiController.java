package com.netflixclone.controller;

import com.netflixclone.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.netflixclone.model.MyListItem;
import com.netflixclone.model.Title;
import com.netflixclone.repository.MyListRepository;
import com.netflixclone.repository.TitleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger log = LoggerFactory.getLogger(ApiController.class);
    private final MyListRepository myListRepo;
    private final TitleRepository titleRepo;

    public ApiController(MyListRepository myListRepo, TitleRepository titleRepo) {
        this.myListRepo = myListRepo;
        this.titleRepo = titleRepo;
    }

    @GetMapping("/my-list")
    public List<Map<String, Object>> getMyList() {
        return myListRepo.findAll().stream()
                .map(item -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", item.getId());
                    map.put("titleId", item.getTitle() != null ? item.getTitle().getId() : null);
                    map.put("titleName", item.getTitle() != null ? item.getTitle().getName() : "");
                    return map;
                })
                .collect(Collectors.toList());
    }

    @GetMapping("/titles/{id}")
    public ResponseEntity<?> getTitle(@PathVariable long id) {
        Title t = titleRepo.findById(id).orElseThrow(() -> new NotFoundException("Фильм не найден"));
        return ResponseEntity.ok(Map.of(
                "id", t.getId(), "name", t.getName(), "type", t.getType().name(),
                "year", t.getYear() != null ? t.getYear() : 0,
                "rating", t.getRating() != null ? t.getRating() : 0.0
        ));
    }

    @PostMapping("/my-list/{titleId}")
    public ResponseEntity<?> addToMyList(@PathVariable long titleId) {
        log.debug("Add to my-list: titleId={}", titleId);
        if (myListRepo.existsByTitleId(titleId)) {
            return ResponseEntity.ok(Map.of("status", "already_exists"));
        }
        Title title = titleRepo.findById(titleId).orElseThrow(() -> new NotFoundException("Фильм не найден"));
        myListRepo.save(new MyListItem(title));
        log.info("Added title {} to my-list", titleId);
        return ResponseEntity.ok(Map.of("status", "added"));
    }

    @DeleteMapping("/my-list/{titleId}")
    @Transactional
    public ResponseEntity<?> removeFromMyList(@PathVariable long titleId) {
        log.info("Removed title {} from my-list", titleId);
        myListRepo.deleteByTitleId(titleId);
        return ResponseEntity.ok(Map.of("status", "removed"));
    }

    @PutMapping("/titles/{id}")
    public ResponseEntity<?> updateTitle(@PathVariable long id, @RequestBody Map<String, Object> updates) {
        Title title = titleRepo.findById(id).orElseThrow(() -> new NotFoundException("Фильм не найден"));
        
        if (updates.containsKey("rating")) {
            Object rating = updates.get("rating");
            if (rating instanceof Number) {
                title.setRating(((Number) rating).doubleValue());
            }
        }
        if (updates.containsKey("popularityScore")) {
            Object score = updates.get("popularityScore");
            if (score instanceof Number) {
                title.setPopularityScore(((Number) score).intValue());
            }
        }
        if (updates.containsKey("viewCount")) {
            Object count = updates.get("viewCount");
            if (count instanceof Number) {
                title.setViewCount(((Number) count).longValue());
            }
        }
        
        titleRepo.save(title);
        log.info("Updated title via API: id={}", id);
        return ResponseEntity.ok(Map.of("status", "updated", "id", title.getId()));
    }
}
