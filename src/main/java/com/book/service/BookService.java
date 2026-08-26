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
import com.book.security.UserService;
import org.jboss.logging.Logger;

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

    @Inject
    UserService userService;

    private static final Logger LOG = Logger.getLogger(BookService.class);

    public List<BookListDisplayDto> getAllBooks() {
        List<BookEntity> books = bookRepository.listAll();

        LOG.infov("|{0} | getAllBooks| {1} books found", userService.getUsername(), books.size());
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public List<BookListDisplayDto> searchByFilters(BookFilter filter) {
        List<BookEntity> books = bookRepository.searchByFilters(filter);

        LOG.infov("|{0} | searchByFilters| Searching book(s) with filter(s): {1}", userService.getUsername(), filter);
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public Long createBook(BookDto bookDto) {
        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | createBook| Author not found with id: {1}", userService.getUsername(), bookDto.getAuthorId());
                    return new NotFoundException("Author not found with id: " + bookDto.getAuthorId());
                });

        BookEntity book = bookMapper.toBookEntity(bookDto);

        book.setAuthor(author);

        bookRepository.persist(book);
        LOG.infov("|{0} | createBook| New book created with id: {1}", userService.getUsername(), book.getId());

        return book.getId();
    }

    public Long updateBook(Long id, BookDto bookDto) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | updateBook| Book not found with id: {1}", userService.getUsername(), id);
                    return new NotFoundException("Book not found with id: " + id);
                });

        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | updateBook| Author not found with id: {1}", userService.getUsername(), bookDto.getAuthorId());
                    return new NotFoundException("Author not found with id: " + bookDto.getAuthorId());
                });

        bookMapper.updateBookFromDto(bookDto, book);
        book.setAuthor(author);

        bookRepository.persist(book);

        LOG.infov("|{0} | updateBook| Book with id: {1} updated", userService.getUsername(), book.getId());
        return book.getId();
    }

    public void deleteBook(Long id) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | deleteBook| Book not found with id: {1}", userService.getUsername(),  id);
                    return new NotFoundException("Book not found with id: " + id);
                });

        bookRepository.deleteById(book.getId());
        LOG.infov("|{0} | deleteBook| Book with id: {1} deleted", userService.getUsername(), book.getId());
    }
}
