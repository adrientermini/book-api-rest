package com.book.service;

import com.book.dto.BookDto;
import com.book.dto.BookFilter;
import com.book.dto.BookListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.entity.BookEntity;
import com.book.mapper.BookMapper;
import com.book.repository.AuthorRepository;
import com.book.repository.BookRepository;
import com.book.security.UserService;
import jakarta.ws.rs.NotFoundException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.wildfly.common.Assert.assertFalse;
import static org.wildfly.common.Assert.assertNotNull;

@ExtendWith(MockitoExtension.class)
@FieldDefaults(level = AccessLevel.PRIVATE)
class BookServiceTest {

    @InjectMocks
    BookService bookService;

    @Mock
    BookRepository bookRepository;

    @Mock
    AuthorRepository authorRepository;

    @Mock
    BookMapper bookMapper;

    @Mock
    UserService userService;

    static final EasyRandom random = new EasyRandom(new EasyRandomParameters().randomizationDepth(2));

    @Test
    @DisplayName("getAllBooks - Should return the list of all books")
    void getAllBooks_shouldReturnAllBooks() {
        // Given
        List<BookEntity> books = random.objects(BookEntity.class, 5).toList();
        given(bookRepository.listAll()).willReturn(books);
        given(userService.getUsername()).willReturn("test");

        // When
        List<BookListDisplayDto> result = bookService.getAllBooks();

        //Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(result.size(), books.size());
        verify(bookMapper, times(books.size())).toBookListDisplayDto(any());
    }

    @Test
    @DisplayName("searchByFilters - Should return books matching the filters")
    void searchByFilters_shouldReturnFilteredBooks() {
        // Given
        List<BookEntity> books = random.objects(BookEntity.class, 5).toList();
        BookFilter filters = random.nextObject(BookFilter.class);

        given(bookRepository.searchByFilters(filters)).willReturn(books);
        given(userService.getUsername()).willReturn("test");

        // When
        List<BookListDisplayDto> result = bookService.searchByFilters(filters);

        //Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(result.size(), books.size());
        verify(bookMapper, times(books.size())).toBookListDisplayDto(any());
    }

    @Test
    @DisplayName("createBook - Should persist the book with its author and return its id")
    void createBook_shouldPersistBookWithAuthorAndReturnId() {
        // Given
        BookDto bookDto = random.nextObject(BookDto.class);
        AuthorEntity author = random.nextObject(AuthorEntity.class);

        BookEntity mappedBook = new BookEntity();

        Long id = random.nextLong();
        mappedBook.setId(id);

        given(bookMapper.toBookEntity(bookDto)).willReturn(mappedBook);
        given(authorRepository.findByIdOptional(bookDto.getAuthorId())).willReturn(Optional.of(author));
        given(userService.getUsername()).willReturn("test");

        // When
        Long result = bookService.createBook(bookDto);

        // Then
        assertEquals(id, result);
        assertEquals(author, mappedBook.getAuthor());
        verify(bookRepository).persist(mappedBook);
    }

    @Test
    @DisplayName("createBook - Should throw NotFoundException when author is not found")
    void createBook_shouldThrowNotFoundExceptionWhenAuthorNotFound() {
        // Given
        BookDto bookDto = random.nextObject(BookDto.class);

        given(authorRepository.findByIdOptional(bookDto.getAuthorId())).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> bookService.createBook(bookDto));
        assertEquals("Author not found with id: " + bookDto.getAuthorId(), ex.getMessage());
    }

    @Test
    @DisplayName("updateBook - Should update the book with its author and return its id")
    void updateBook_shouldUpdateBookWithAuthorAndReturnId() {
        // Given
        BookDto bookDto = random.nextObject(BookDto.class);
        AuthorEntity author = random.nextObject(AuthorEntity.class);
        Long bookId = random.nextLong();

        BookEntity book = new BookEntity();
        book.setId(bookId);

        given(bookRepository.findByIdOptional(bookId)).willReturn(Optional.of(book));
        given(authorRepository.findByIdOptional(bookDto.getAuthorId())).willReturn(Optional.of(author));
        given(userService.getUsername()).willReturn("test");

        // When
        Long result = bookService.updateBook(bookId, bookDto);

        // Then
        assertEquals(bookId, result);
        assertEquals(author, book.getAuthor());
        verify(bookMapper).updateBookFromDto(bookDto, book);
        verify(bookRepository).persist(book);
    }

    @Test
    @DisplayName("updateBook - Should throw NotFoundException when book is not found")
    void updateBook_shouldThrowNotFoundExceptionWhenBookNotFound() {
        // Given
        BookDto bookDto = random.nextObject(BookDto.class);
        Long bookId = random.nextLong();

        given(bookRepository.findByIdOptional(bookId)).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> bookService.updateBook(bookId, bookDto));
        assertEquals("Book not found with id: " + bookId, ex.getMessage());
    }

    @Test
    @DisplayName("updateBook - Should throw NotFoundException when author is not found")
    void updateBook_shouldThrowNotFoundExceptionWhenAuthorNotFound() {
        // Given
        BookDto bookDto = random.nextObject(BookDto.class);
        Long bookId = random.nextLong();

        BookEntity book = new BookEntity();
        book.setId(bookId);

        given(bookRepository.findByIdOptional(bookId)).willReturn(Optional.of(book));
        given(authorRepository.findByIdOptional(bookDto.getAuthorId())).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> bookService.updateBook(bookId, bookDto));
        assertEquals("Author not found with id: " + bookDto.getAuthorId(), ex.getMessage());
    }

    @Test
    @DisplayName("deleteBook - Should delete the book successfully")
    void deleteBook_shouldDeleteBookSuccessfully() {
        // Given
        Long bookId = random.nextLong();
        BookEntity book = new BookEntity();
        book.setId(bookId);

        given(bookRepository.findByIdOptional(bookId)).willReturn(Optional.of(book));
        given(userService.getUsername()).willReturn("test");

        // When
        bookService.deleteBook(bookId);

        //Then
        verify(bookRepository).deleteById(bookId);
    }

    @Test
    @DisplayName("deleteBook - Should throw NotFoundException when book is not found")
    void deleteBook_shouldThrowNotFoundExceptionWhenBookNotFound() {
        // Given
        Long bookId = random.nextLong();

        given(bookRepository.findByIdOptional(bookId)).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> bookService.deleteBook(bookId));
        assertEquals("Book not found with id: " + bookId, ex.getMessage());
    }
}
