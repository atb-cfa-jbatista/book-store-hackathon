package com.bookstore.service;

import com.bookstore.model.Book;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookRepository {
    private static final String MONGO_URI = "mongodb://mongodb:27017";
    private static final String DATABASE_NAME = "bookstore";
    private static final String COLLECTION_NAME = "books";

    private static final MongoClient CLIENT = MongoClients.create(MONGO_URI);

    public List<Book> findAll() {
        return findByFilter(new Document());
    }

    public List<Book> findByCategoryId(int categoryId) {
        return findByFilter(Filters.eq("categoryId", categoryId));
    }

    public Optional<Book> findById(String id) {
        try {
            return findOne(Filters.eq("_id", new ObjectId(id)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public Optional<Book> findByTitle(String title) {
        return findOne(Filters.eq("title", title));
    }

    public Optional<Book> findFirstByAuthor(String author) {
        return findOne(Filters.eq("author", author));
    }

    public void insert(Book book) {
        getCollection().insertOne(toDocument(book));
    }

    public boolean updateFields(String id, Document updates) {
        try {
            UpdateResult result = getCollection().updateOne(Filters.eq("_id", new ObjectId(id)), new Document("$set", updates));
            return result.getMatchedCount() > 0;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private List<Book> findByFilter(Bson filter) {
        List<Book> books = new ArrayList<>();
        try (MongoCursor<Document> cursor = getCollection().find(filter).iterator()) {
            while (cursor.hasNext()) {
                books.add(map(cursor.next()));
            }
        }
        return books;
    }

    private Optional<Book> findOne(Bson filter) {
        try (MongoCursor<Document> cursor = getCollection().find(filter).iterator()) {
            return cursor.hasNext() ? Optional.of(map(cursor.next())) : Optional.empty();
        }
    }

    private MongoCollection<Document> getCollection() {
        return CLIENT.getDatabase(DATABASE_NAME).getCollection(COLLECTION_NAME);
    }

    private Book map(Document doc) {
        Book book = new Book();
        book.setId(doc.getObjectId("_id").toHexString());
        book.setTitle(doc.getString("title"));
        book.setAuthor(doc.getString("author"));
        book.setCategoryId(doc.getInteger("categoryId", 0));
        book.setQuantity(doc.getInteger("quantity", 0));
        book.setDescription(doc.getString("description"));
        book.setLanguage(doc.getString("language"));
        book.setActive(doc.getBoolean("active", false));
        book.setInactiveDate(doc.getDate("inactiveDate"));
        book.setPublisher(doc.getString("publisher"));
        book.setPublisherDate(doc.getDate("publisherDate"));
        return book;
    }

    private Document toDocument(Book book) {
        Document document = new Document("_id", new ObjectId(book.getId()));
        document.append("title", book.getTitle());
        document.append("author", book.getAuthor());
        document.append("categoryId", book.getCategoryId());
        document.append("quantity", book.getQuantity());
        document.append("description", book.getDescription());
        document.append("language", book.getLanguage());
        document.append("active", book.isActive());
        document.append("inactiveDate", book.getInactiveDate());
        document.append("publisher", book.getPublisher());
        document.append("publisherDate", book.getPublisherDate());
        return document;
    }
}
