package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll() {
        return repository.findAll();
    }

    public Book save(Book book) {
        return repository.save(book);
    }

    public Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Книга с id=" + id + " не найдена"));
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
