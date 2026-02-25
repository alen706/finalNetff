package com.netflixclone.controller;

import com.netflixclone.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.netflixclone.model.Genre;
import com.netflixclone.model.Title;
import com.netflixclone.model.Title.TitleType;
import com.netflixclone.repository.GenreRepository;
import com.netflixclone.repository.TitleRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final TitleRepository titleRepository;
    private final GenreRepository genreRepository;

    public AdminController(TitleRepository titleRepository, GenreRepository genreRepository) {
        this.titleRepository = titleRepository;
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public String adminHome() {
        return "redirect:/admin/titles";
    }

    @GetMapping("/titles")
    public String listTitles(Model model) {
        List<Title> titles = titleRepository.findAll();
        model.addAttribute("titles", titles);
        return "admin-titles";
    }

    @GetMapping("/titles/new")
    public String newTitleForm(Model model) {
        model.addAttribute("form", new TitleForm());
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("types", TitleType.values());
        model.addAttribute("mode", "create");
        return "admin-title-form";
    }

    @GetMapping("/titles/{id}/edit")
    public String editTitleForm(@PathVariable Long id, Model model) {
        Title title = titleRepository.findById(id).orElseThrow(() -> new NotFoundException("Фильм не найден"));
        TitleForm form = TitleForm.fromEntity(title);
        model.addAttribute("form", form);
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("types", TitleType.values());
        model.addAttribute("mode", "edit");
        return "admin-title-form";
    }

    @PostMapping("/titles")
    public String createTitle(@ModelAttribute("form") TitleForm form, RedirectAttributes ra) {
        Title title = form.toEntity(new Title(), genreRepository);
        titleRepository.save(title);
        log.info("Created title: id={}, name={}", title.getId(), title.getName());
        ra.addFlashAttribute("message", "Фильм успешно добавлен");
        return "redirect:/admin/titles";
    }

    @PostMapping("/titles/{id}")
    public String updateTitle(@PathVariable Long id, @ModelAttribute("form") TitleForm form, RedirectAttributes ra) {
        Title existing = titleRepository.findById(id).orElseThrow(() -> new NotFoundException("Фильм не найден"));
        Title updated = form.toEntity(existing, genreRepository);
        titleRepository.save(updated);
        log.info("Updated title: id={}", id);
        ra.addFlashAttribute("message", "Фильм успешно обновлён");
        return "redirect:/admin/titles";
    }

    @PostMapping("/titles/{id}/delete")
    public String deleteTitle(@PathVariable Long id, RedirectAttributes ra) {
        titleRepository.deleteById(id);
        log.info("Deleted title: id={}", id);
        ra.addFlashAttribute("message", "Фильм удалён");
        return "redirect:/admin/titles";
    }

    public static class TitleForm {

        private Long id;

        @NotBlank
        @Size(min = 1, max = 255)
        private String name;

        @NotNull
        private TitleType type;

        private String description;
        private String shortDescription;
        private Integer year;
        private String posterUrl;
        private String backdropUrl;
        private Double rating;
        private Integer popularityScore;
        private String ageRating;
        private String country;
        private Integer durationMinutes;
        private Integer numberOfSeasons;
        private Boolean isTop10 = false;
        private Boolean isFeatured = false;
        private Set<Long> genreIds = new HashSet<>();

        public static TitleForm fromEntity(Title title) {
            TitleForm f = new TitleForm();
            f.id = title.getId();
            f.name = title.getName();
            f.type = title.getType();
            f.description = title.getDescription();
            f.shortDescription = title.getShortDescription();
            f.year = title.getYear();
            f.posterUrl = title.getPosterUrl();
            f.backdropUrl = title.getBackdropUrl();
            f.rating = title.getRating();
            f.popularityScore = title.getPopularityScore();
            f.ageRating = title.getAgeRating();
            f.country = title.getCountry();
            f.durationMinutes = title.getDurationMinutes();
            f.numberOfSeasons = title.getNumberOfSeasons();
            f.isTop10 = title.getIsTop10();
            f.isFeatured = title.getIsFeatured();
            if (title.getGenres() != null) {
                title.getGenres().forEach(g -> f.genreIds.add(g.getId()));
            }
            return f;
        }

        public Title toEntity(Title title, GenreRepository genreRepository) {
            title.setName(this.name);
            title.setType(this.type);
            title.setDescription(this.description);
            title.setShortDescription(this.shortDescription);
            title.setYear(this.year);
            title.setPosterUrl(this.posterUrl);
            title.setBackdropUrl(this.backdropUrl);
            title.setRating(this.rating);
            title.setPopularityScore(this.popularityScore != null ? this.popularityScore : 0);
            title.setAgeRating(this.ageRating);
            title.setCountry(this.country);
            title.setDurationMinutes(this.durationMinutes);
            title.setNumberOfSeasons(this.numberOfSeasons);
            title.setIsTop10(this.isTop10 != null && this.isTop10);
            title.setIsFeatured(this.isFeatured != null && this.isFeatured);

            if (genreIds != null && !genreIds.isEmpty()) {
                Set<Genre> genres = new HashSet<>();
                for (Long gid : genreIds) {
                    genreRepository.findById(gid).ifPresent(genres::add);
                }
                title.setGenres(genres);
            } else {
                title.setGenres(new HashSet<>());
            }

            return title;
        }

        // getters and setters

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public TitleType getType() {
            return type;
        }

        public void setType(TitleType type) {
            this.type = type;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getShortDescription() {
            return shortDescription;
        }

        public void setShortDescription(String shortDescription) {
            this.shortDescription = shortDescription;
        }

        public Integer getYear() {
            return year;
        }

        public void setYear(Integer year) {
            this.year = year;
        }

        public String getPosterUrl() {
            return posterUrl;
        }

        public void setPosterUrl(String posterUrl) {
            this.posterUrl = posterUrl;
        }

        public String getBackdropUrl() {
            return backdropUrl;
        }

        public void setBackdropUrl(String backdropUrl) {
            this.backdropUrl = backdropUrl;
        }

        public Double getRating() {
            return rating;
        }

        public void setRating(Double rating) {
            this.rating = rating;
        }

        public Integer getPopularityScore() {
            return popularityScore;
        }

        public void setPopularityScore(Integer popularityScore) {
            this.popularityScore = popularityScore;
        }

        public String getAgeRating() {
            return ageRating;
        }

        public void setAgeRating(String ageRating) {
            this.ageRating = ageRating;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public Integer getDurationMinutes() {
            return durationMinutes;
        }

        public void setDurationMinutes(Integer durationMinutes) {
            this.durationMinutes = durationMinutes;
        }

        public Integer getNumberOfSeasons() {
            return numberOfSeasons;
        }

        public void setNumberOfSeasons(Integer numberOfSeasons) {
            this.numberOfSeasons = numberOfSeasons;
        }

        public Boolean getIsTop10() {
            return isTop10;
        }

        public void setIsTop10(Boolean isTop10) {
            this.isTop10 = isTop10;
        }

        public Boolean getIsFeatured() {
            return isFeatured;
        }

        public void setIsFeatured(Boolean isFeatured) {
            this.isFeatured = isFeatured;
        }

        public Set<Long> getGenreIds() {
            return genreIds;
        }

        public void setGenreIds(Set<Long> genreIds) {
            this.genreIds = genreIds;
        }
    }
}

