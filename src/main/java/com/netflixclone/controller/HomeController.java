package com.netflixclone.controller;

import com.netflixclone.model.Title;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.netflixclone.model.Title.TitleType;
import com.netflixclone.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);
    private final TitleRepository titleRepo;
    private final GenreRepository genreRepo;
    private final MyListRepository myListRepo;

    public HomeController(TitleRepository titleRepo, GenreRepository genreRepo, MyListRepository myListRepo) {
        this.titleRepo = titleRepo;
        this.genreRepo = genreRepo;
        this.myListRepo = myListRepo;
    }

    @GetMapping("/")
    public String home(Model model) {
        log.debug("Home page requested");
        List<Title> featured = titleRepo.findByIsFeaturedTrue();
        Title hero = featured.isEmpty() ? titleRepo.findPopular().stream().findFirst().orElse(null) : featured.get(0);

        model.addAttribute("hero", hero);
        model.addAttribute("top10", titleRepo.findByIsTop10TrueOrderByPopularityScoreDesc());
        model.addAttribute("popular", titleRepo.findPopular());
        model.addAttribute("latest", titleRepo.findLatest());
        model.addAttribute("films", titleRepo.findByTypeOrderByPopularityScoreDesc(TitleType.FILM));
        model.addAttribute("series", titleRepo.findByTypeOrderByPopularityScoreDesc(TitleType.SERIES));
        model.addAttribute("genres", genreRepo.findAll());
        return "index";
    }

    @GetMapping("/title/{id}")
    public String titleDetail(@PathVariable long id, Model model) {
        Title title = titleRepo.findById(id).orElse(null);
        if (title == null)
            return "redirect:/";
        model.addAttribute("title", title);
        model.addAttribute("inMyList", myListRepo.existsByTitleId(id));
        return "detail";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q,
                         @RequestParam(required = false) Long genreId,
                         @RequestParam(required = false) TitleType type,
                         @RequestParam(required = false) String sort,
                         Model model) {
        String query = q != null ? q.trim() : null;
        log.info("Search: q={}, genreId={}, type={}, sort={}", query, genreId, type, sort);

        var results = (query != null && !query.isEmpty())
                ? titleRepo.search(query)
                : titleRepo.findAll();

        if (type != null) {
            results = results.stream()
                    .filter(t -> t.getType() == type)
                    .toList();
        }

        if (genreId != null) {
            final long gid = genreId;
            results = results.stream()
                    .filter(t -> t.getGenres().stream().anyMatch(g -> g.getId() == gid))
                    .toList();
        }

        if (sort != null) {
            switch (sort) {
                case "popularity" -> results = results.stream()
                        .sorted((a, b) -> Integer.compare(
                                b.getPopularityScore() != null ? b.getPopularityScore() : 0,
                                a.getPopularityScore() != null ? a.getPopularityScore() : 0
                        ))
                        .toList();
                case "rating" -> results = results.stream()
                        .sorted((a, b) -> Double.compare(
                                b.getRating() != null ? b.getRating() : 0.0,
                                a.getRating() != null ? a.getRating() : 0.0
                        ))
                        .toList();
                case "year_desc" -> results = results.stream()
                        .sorted((a, b) -> Integer.compare(
                                b.getYear() != null ? b.getYear() : 0,
                                a.getYear() != null ? a.getYear() : 0
                        ))
                        .toList();
                case "year_asc" -> results = results.stream()
                        .sorted((a, b) -> Integer.compare(
                                a.getYear() != null ? a.getYear() : 0,
                                b.getYear() != null ? b.getYear() : 0
                        ))
                        .toList();
                default -> {
                }
            }
        }

        model.addAttribute("results", results);
        model.addAttribute("query", query);
        model.addAttribute("genres", genreRepo.findAll());
        model.addAttribute("selectedGenreId", genreId);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedSort", sort);
        model.addAttribute("total", results.size());

        return "search";
    }

    @GetMapping("/films")
    public String films(Model model) {
        model.addAttribute("titles", titleRepo.findByTypeOrderByPopularityScoreDesc(TitleType.FILM));
        model.addAttribute("pageTitle", "Фильмы");
        model.addAttribute("genres", genreRepo.findAll());
        return "catalog";
    }

    @GetMapping("/series")
    public String series(Model model) {
        model.addAttribute("titles", titleRepo.findByTypeOrderByPopularityScoreDesc(TitleType.SERIES));
        model.addAttribute("pageTitle", "Сериалы");
        model.addAttribute("genres", genreRepo.findAll());
        return "catalog";
    }

    @GetMapping("/genre/{id}")
    public String byGenre(@PathVariable long id, Model model) {
        model.addAttribute("titles", titleRepo.findByGenreId(id));
        String genreName = genreRepo.findById(id).map(g -> g.getName()).orElse("Жанр");
        model.addAttribute("pageTitle", genreName);
        model.addAttribute("genres", genreRepo.findAll());
        return "catalog";
    }

    @GetMapping("/my-list")
    public String myList(Model model) {
        model.addAttribute("items", myListRepo.findAll());
        return "mylist";
    }
}
