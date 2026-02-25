package com.netflixclone.controller;

import com.netflixclone.model.MyListItem;
import com.netflixclone.model.Title;
import com.netflixclone.model.Title.TitleType;
import com.netflixclone.repository.MyListRepository;
import com.netflixclone.repository.TitleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ApiController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
class ApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MyListRepository myListRepository;

    @MockBean
    private TitleRepository titleRepository;

    private Title mockTitle;

    @BeforeEach
    void setUp() {
        mockTitle = new Title();
        mockTitle.setId(1L);
        mockTitle.setName("Test Title");
        mockTitle.setType(TitleType.FILM);
        mockTitle.setYear(2020);
        mockTitle.setRating(8.5);
    }

    @Test
    void testGetMyList() throws Exception {
        mockTitle.setName("Test Title");
        List<MyListItem> items = new ArrayList<>();
        MyListItem item = new MyListItem(mockTitle);
        items.add(item);
        when(myListRepository.findAll()).thenReturn(items);

        mockMvc.perform(get("/api/my-list"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].titleId").value(1L))
                .andExpect(jsonPath("$[0].titleName").value("Test Title"));
    }

    @Test
    void testGetTitle() throws Exception {
        when(titleRepository.findById(1L)).thenReturn(Optional.of(mockTitle));

        mockMvc.perform(get("/api/titles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Title"));
    }

    @Test
    void testGetTitleNotFound() throws Exception {
        when(titleRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/titles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testAddToMyList() throws Exception {
        when(myListRepository.existsByTitleId(1L)).thenReturn(false);
        when(titleRepository.findById(1L)).thenReturn(Optional.of(mockTitle));
        when(myListRepository.save(any(MyListItem.class))).thenReturn(new MyListItem(mockTitle));

        mockMvc.perform(post("/api/my-list/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("added"));

        verify(myListRepository, times(1)).save(any(MyListItem.class));
    }

    @Test
    void testAddToMyListAlreadyExists() throws Exception {
        when(myListRepository.existsByTitleId(1L)).thenReturn(true);

        mockMvc.perform(post("/api/my-list/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("already_exists"));

        verify(myListRepository, never()).save(any());
    }

    @Test
    void testRemoveFromMyList() throws Exception {
        doNothing().when(myListRepository).deleteByTitleId(1L);

        mockMvc.perform(delete("/api/my-list/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("removed"));

        verify(myListRepository, times(1)).deleteByTitleId(1L);
    }

    @Test
    void testUpdateTitle() throws Exception {
        when(titleRepository.findById(1L)).thenReturn(Optional.of(mockTitle));
        when(titleRepository.save(any(Title.class))).thenReturn(mockTitle);

        String jsonBody = "{\"rating\": 9.5, \"popularityScore\": 100}";

        mockMvc.perform(put("/api/titles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("updated"));

        verify(titleRepository, times(1)).save(any(Title.class));
    }
}
