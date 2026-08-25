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

    private static final Logger LOG = Logger.getLogger(BookService.class);

    public List<BookListDisplayDto> getAllBooks() {
        List<BookEntity> books = bookRepository.listAll();

        LOG.infov("|BookService | getAllBooks| {0} books found", books.size());
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public List<BookListDisplayDto> searchByFilters(BookFilter filter) {
        List<BookEntity> books = bookRepository.searchByFilters(filter);

        LOG.infov("|BookService | searchByFilters| Searching book(s) with filter(s): {0}", filter);
        return books.stream().map(bookMapper::toBookListDisplayDto).toList();
    }

    public Long createBook(BookDto bookDto) {
        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> {
                    LOG.warnv("|BookService | createBook| Author not found with id: {0}", bookDto.getAuthorId());
                    return new NotFoundException("Author not found with id: " + bookDto.getAuthorId());
                });

        BookEntity book = bookMapper.toBookEntity(bookDto);

        book.setAuthor(author);

        bookRepository.persist(book);
        LOG.infov("|BookService | createBook| New book created with id: {0}", book.getId());

        return book.getId();
    }

    public Long updateBook(Long id, BookDto bookDto) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|BookService | updateBook| Book not found with id: {0}", id);
                    return new NotFoundException("Book not found with id: " + id);
                });

        AuthorEntity author = authorRepository.findByIdOptional(bookDto.getAuthorId())
                .orElseThrow(() -> {
                    LOG.warnv("|BookService | updateBook| Author not found with id: {0}", bookDto.getAuthorId());
                    return new NotFoundException("Author not found with id: " + bookDto.getAuthorId());
                });

        bookMapper.updateBookFromDto(bookDto, book);
        book.setAuthor(author);

        bookRepository.persist(book);

        LOG.infov("|BookService | updateBook| Book with id: {0} updated", book.getId());
        return book.getId();
    }

    public void deleteBook(Long id) {
        BookEntity book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|BookService | deleteBook| Book not found with id: {0}", id);
                    return new NotFoundException("Book not found with id: " + id);
                });

        bookRepository.deleteById(book.getId());
        LOG.infov("|BookService | deleteBook| Book with id: {0} deleted", book.getId());
    }
}
