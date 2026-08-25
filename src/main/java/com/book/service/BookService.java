package com.book.service;

import com.book.dto.BookDto;
import com.book.dto.BookFilter;
import com.book.dto.BookListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.entity.BookEntity;
import com.book.mapper.BookMapper;
import com.book.repository.AuthorRepository;
import com.book.repository.BookRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
@Transactional
public class BookService {

    @Inject
    BookRepository bookRepository;

    @Inject
    AuthorRepository authorRepository;

    @Inject
    BookMapper bookMapper;

    public List<BookListDisplayDto> getAllBooks() {
        List<BookEntity> books = bookRepository.listAll();
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public List<BookListDisplayDto> searchByFilters(BookFilter filter) {
        List<BookEntity> books = bookRepository.searchByFilters(filter);
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public Long createBook(BookDto bookDto) {
        BookEntity book = bookMapper.toBookEntity(bookDto);

        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + bookDto.getAuthorId()));

        book.setAuthor(author);

        bookRepository.persist(book);
        return book.getId();
    }

    public Long updateBook(Long id, BookDto bookDto) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + id));

        bookMapper.updateBookFromDto(bookDto, book);

        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + bookDto.getAuthorId()));

        book.setAuthor(author);
        bookRepository.persist(book);

        return book.getId();
    }

    public void deleteBook(Long id) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Book not found with id: " + id));

        bookRepository.deleteById(book.getId());
    }
}
