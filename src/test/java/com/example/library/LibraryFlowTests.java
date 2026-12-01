package com.example.library;

import com.example.library.repository.BookRepository;
import com.example.library.security.AppUserRepository;
import com.example.library.security.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LibraryFlowTests {
    @Autowired MockMvc mvc;
    @Autowired BookRepository books;
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void registrationLoginAndLogout() throws Exception {
        mvc.perform(post("/register").param("email", "reader@example.com")
                        .param("password", "reader123"))
                .andExpect(redirectedUrl("/login?registered"));
        var account = users.findByEmail("reader@example.com").orElseThrow();
        assertEquals(Role.USER, account.getRole());
        assertNotEquals("reader123", account.getPassword());
        assertTrue(encoder.matches("reader123", account.getPassword()));
        mvc.perform(post("/register").param("email", "reader@example.com")
                        .param("password", "reader123"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registrationError"));

        var login = mvc.perform(formLogin().user("reader@example.com").password("reader123"))
                .andExpect(authenticated()).andExpect(redirectedUrl("/items")).andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/items").session(session)).andExpect(status().isOk());
        long count = books.count();
        mvc.perform(get("/items/delete/1").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/items/save").session(session).param("title", "Forbidden")
                        .param("author", "Reader").param("year", "2000"))
                .andExpect(status().isForbidden());
        assertEquals(count, books.count());
        mvc.perform(post("/logout").session(session))
                .andExpect(redirectedUrl("/login?logout")).andExpect(unauthenticated());
        mvc.perform(get("/items")).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void adminCanCreateEditAndDeleteBook() throws Exception {
        var login = mvc.perform(formLogin().user("admin@test.com").password("admin123"))
                .andExpect(authenticated()).andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        long count = books.count();
        mvc.perform(post("/items/save").session(session).param("title", "Flow test")
                        .param("author", "Author").param("year", "2008"))
                .andExpect(redirectedUrl("/items"));
        assertEquals(count + 1, books.count());
        var book = books.findAll().stream().filter(b -> "Flow test".equals(b.getTitle()))
                .findFirst().orElseThrow();
        mvc.perform(get("/items/edit/" + book.getId()).session(session))
                .andExpect(status().isOk()).andExpect(model().attributeExists("item"));
        mvc.perform(post("/items/save").session(session).param("id", book.getId().toString())
                        .param("title", "Updated book").param("author", "Author").param("year", "2009"))
                .andExpect(redirectedUrl("/items"));
        assertEquals("Updated book", books.findById(book.getId()).orElseThrow().getTitle());
        mvc.perform(get("/items/delete/" + book.getId()).session(session))
                .andExpect(redirectedUrl("/items"));
        assertFalse(books.existsById(book.getId()));
        assertEquals(count, books.count());
    }
}
