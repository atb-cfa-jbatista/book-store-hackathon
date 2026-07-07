package com.bookstore.service;

import com.bookstore.controller.CreateBookDTO;
import com.bookstore.controller.UpdateBookDTO;
import com.bookstore.model.Book;
import com.bookstore.model.Category;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public class BookService {
    private final BookRepository repository;

    public BookService() {
        this(new BookRepository());
    }

    BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> getBookList(String category) {
        if (category == null || category.isBlank()) {
            return repository.findAll();
        }

        Optional<Category> optionalCategory = Category.findByName(category);
        return optionalCategory
                .map(value -> repository.findByCategoryId(value.getId()))
                .orElseGet(repository::findAll);
    }

    public List<Book> listBooks() {
        return repository.findAll();
    }

    public Book createBook(CreateBookDTO request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BadRequestException("Title is required");
        }

        int categoryId = 0;
        if (request.getCategoryId() != null && !request.getCategoryId().isBlank()) {
            categoryId = Category.findByName(request.getCategoryId())
                    .orElseThrow(() -> new BadRequestException("Unknown category"))
                    .getId();
        }

        Book book = new Book();
        book.setId(new ObjectId().toHexString());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategoryId(categoryId);
        book.setQuantity(request.getQuantity());
        book.setDescription(request.getDescription());
        book.setLanguage(request.getLanguage());
        book.setActive(request.isActive());
        book.setInactiveDate(request.getInactiveDate());
        book.setPublisher(request.getPublisher());
        book.setPublisherDate(request.getPublisherDate());

        repository.insert(book);
        return book;
    }

    public Book updateBook(UpdateBookDTO request) {
        if (request == null || request.getId() == null || request.getId().isBlank()) {
            throw new BadRequestException("Book id is required");
        }

        Book existing = repository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Book not found"));

        Document updates = new Document()
                .append("quantity", request.getQuantity())
                .append("active", request.isActive());

        if (!request.isActive()) {
            Date inactiveDate = existing.getInactiveDate() != null ? existing.getInactiveDate() : new Date();
            updates.append("inactiveDate", inactiveDate);
            existing.setInactiveDate(inactiveDate);
        } else {
            updates.append("inactiveDate", null);
            existing.setInactiveDate(null);
        }

        boolean updated = repository.updateFields(existing.getId(), updates);
        if (!updated) {
            throw new NotFoundException("Book not found");
        }

        existing.setQuantity(request.getQuantity());
        existing.setActive(request.isActive());
        return existing;
    }

    public Book getBook(String id, String name, String author) {
        if (id != null && !id.isBlank()) {
            return repository.findById(id).orElse(null);
        }

        if (name != null && !name.isBlank()) {
            return repository.findByTitle(name).orElse(null);
        }

        if (author != null && !author.isBlank()) {
            return repository.findFirstByAuthor(author).orElse(null);
        }

        return null;
    }
}
