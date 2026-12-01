package com.example.library.config;

import jakarta.annotation.PostConstruct;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final BookRepository repository;

    public DataInitializer(BookRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            repository.save(new Book("Мастер и Маргарита", "Михаил Булгаков", 1967));
            repository.save(new Book("Солярис", "Станислав Лем", 1961));
            repository.save(new Book("Дюна", "Фрэнк Герберт", 1965));
            repository.save(new Book("Три товарища", "Эрих Мария Ремарк", 1936));
            System.out.println("Созданы тестовые записи книг: 4");
        }
    }
}
