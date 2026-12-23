package com.evan.chess;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// Sends requests to the whole app, database included. @Transactional undoes
// each test's changes, so test games don't stay in the games table.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GameApiTest {
    @Autowired
    MockMvc browser;

    @Autowired
    GameService service;

    ResultActions move(int id, String from, String to) throws Exception {
        return browser.perform(post("/games/" + id + "/moves")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"from\":\"" + from + "\",\"to\":\"" + to + "\"}"));
    }

    @Test
    void newGameStartsWithNoMoves() throws Exception {
        browser.perform(post("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fen").value("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w"))
                .andExpect(jsonPath("$.moves").isEmpty());
    }

    @Test
    void moveIsSaved() throws Exception {
        int id = service.create();
        move(id, "e2", "e4").andExpect(status().isOk());
        browser.perform(get("/games/" + id))
                .andExpect(jsonPath("$.fen").value("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b"))
                .andExpect(jsonPath("$.moves[0]").value("e2 e4"));
    }

    @Test
    void illegalMoveGetsYourMessage() throws Exception {
        int id = service.create();
        move(id, "e2", "e5")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("the piece on e2 can't move to e5"));
    }

    @Test
    void missingGameIsNotFound() throws Exception {
        browser.perform(get("/games/-1")).andExpect(status().isNotFound());
    }

    @Test
    void boardIsAPicture() throws Exception {
        int id = service.create();
        browser.perform(get("/games/" + id + "/board.png").param("square", "b1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }
}
