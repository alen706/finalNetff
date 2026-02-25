package com.netflixclone.controller;

import com.netflixclone.model.Title;
import com.netflixclone.model.Title.TitleType;
import com.netflixclone.repository.GenreRepository;
import com.netflixclone.repository.MyListRepository;
import com.netflixclone.repository.TitleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = HomeController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TitleRepository titleRepository;

    @MockBean
    private GenreRepository genreRepository;

    @MockBean
    private MyListRepository myListRepository;

    private List<Title> mockTitles;

    @BeforeEach
    void setUp() {
        mockTitles = new ArrayList<>();
        Title title = new Title();
        title.setId(1L);
        title.setName("Test Title");
        title.setType(TitleType.FILM);
        mockTitles.add(title);
    }

    @Test
    void testHomePage() throws Exception {
        when(titleRepository.findByIsFeaturedTrue()).thenReturn(new ArrayList<>());
        when(titleRepository.findPopular()).thenReturn(mockTitles);
        when(titleRepository.findByIsTop10TrueOrderByPopularityScoreDesc()).thenReturn(new ArrayList<>());
        when(titleRepository.findLatest()).thenReturn(new ArrayList<>());
        when(titleRepository.findByTypeOrderByPopularityScoreDesc(TitleType.FILM)).thenReturn(new ArrayList<>());
        when(titleRepository.findByTypeOrderByPopularityScoreDesc(TitleType.SERIES)).thenReturn(new ArrayList<>());
        when(genreRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void testSearchWithQuery() throws Exception {
        when(titleRepository.search("test")).thenReturn(mockTitles);
        when(genreRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/search").param("q", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("search"))
                .andExpect(model().attributeExists("results", "query", "genres"));
    }

    @Test
    void testSearchWithFilters() throws Exception {
        when(titleRepository.findAll()).thenReturn(mockTitles);
        when(genreRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/search")
                        .param("type", "FILM")
                        .param("sort", "popularity"))
                .andExpect(status().isOk())
                .andExpect(view().name("search"));
    }

    @Test
    void testTitleDetail() throws Exception {
        Title title = mockTitles.get(0);
        when(titleRepository.findById(1L)).thenReturn(java.util.Optional.of(title));
        when(myListRepository.existsByTitleId(1L)).thenReturn(false);

        mockMvc.perform(get("/title/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail"))
                .andExpect(model().attributeExists("title"));
    }

    @Test
    void testTitleDetailNotFound() throws Exception {
        when(titleRepository.findById(999L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/title/999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void testFilmsPage() throws Exception {
        when(titleRepository.findByTypeOrderByPopularityScoreDesc(TitleType.FILM)).thenReturn(mockTitles);
        when(genreRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/films"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog"))
                .andExpect(model().attribute("pageTitle", "Фильмы"));
    }

    @Test
    void testSeriesPage() throws Exception {
        when(titleRepository.findByTypeOrderByPopularityScoreDesc(TitleType.SERIES)).thenReturn(mockTitles);
        when(genreRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/series"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog"))
                .andExpect(model().attribute("pageTitle", "Сериалы"));
    }
}
