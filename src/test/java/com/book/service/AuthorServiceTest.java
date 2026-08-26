package com.book.service;


import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorFilter;
import com.book.dto.AuthorListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.mapper.AuthorMapper;
import com.book.repository.AuthorRepository;
import com.book.security.UserService;
import jakarta.ws.rs.NotFoundException;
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
class AuthorServiceTest {

    static final EasyRandom random = new EasyRandom(new EasyRandomParameters().randomizationDepth(2));
    @InjectMocks
    AuthorService authorService;
    @Mock
    AuthorRepository authorRepository;
    @Mock
    AuthorMapper authorMapper;
    @Mock
    UserService userService;

    @Test
    @DisplayName("getAllAuthors - Should return the list of all authors")
    void getAllAuthors_shouldReturnAllAuthors() {
        // Given
        List<AuthorEntity> authors = random.objects(AuthorEntity.class, 5).toList();
        given(authorRepository.listAll()).willReturn(authors);
        given(userService.getUsername()).willReturn("test");

        // When
        List<AuthorListDisplayDto> result = authorService.getAllAuthors();

        //Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(result.size(), authors.size());
        verify(authorMapper, times(authors.size())).toAuthorListDisplayDto(any());
    }

    @Test
    @DisplayName("searchByFilters - Should return authors matching the filters")
    void searchByFilters_shouldReturnFilteredAuthors() {
        // Given
        List<AuthorEntity> authors = random.objects(AuthorEntity.class, 5).toList();
        AuthorFilter filters = random.nextObject(AuthorFilter.class);

        given(authorRepository.searchByFilters(filters)).willReturn(authors);
        given(userService.getUsername()).willReturn("test");

        // When
        List<AuthorListDisplayDto> result = authorService.searchByFilters(filters);

        //Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(result.size(), authors.size());
        verify(authorMapper, times(authors.size())).toAuthorListDisplayDto(any());
    }

    @Test
    @DisplayName("getAuthorById - Should return the author detail when found")
    void getAuthorById_shouldReturnAuthorDetailWhenFound() {
        // Given
        Long authorId = random.nextLong();
        AuthorEntity author = random.nextObject(AuthorEntity.class);
        AuthorDetailDto authorDetailDto = random.nextObject(AuthorDetailDto.class);

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.of(author));
        given(authorMapper.toAuthorDetailDto(author)).willReturn(authorDetailDto);
        given(userService.getUsername()).willReturn("test");

        // When
        AuthorDetailDto result = authorService.getAuthorById(authorId);

        // Then
        assertEquals(authorDetailDto, result);
    }

    @Test
    @DisplayName("getAuthorById - Should throw NotFoundException when author is not found")
    void getAuthorById_shouldThrowNotFoundExceptionWhenAuthorNotFound() {
        // Given
        Long authorId = random.nextLong();

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> authorService.getAuthorById(authorId));
        assertEquals("Author not found with id: " + authorId, ex.getMessage());
    }

    @Test
    @DisplayName("createAuthor - Should persist the author and return its id")
    void createAuthor_shouldPersistAuthorAndReturnId() {
        // Given
        AuthorDto authorDto = random.nextObject(AuthorDto.class);
        AuthorEntity mappedAuthor = new AuthorEntity();

        Long id = random.nextLong();
        mappedAuthor.setId(id);

        given(authorMapper.toAuthorEntity(authorDto)).willReturn(mappedAuthor);
        given(userService.getUsername()).willReturn("test");

        // When
        Long result = authorService.createAuthor(authorDto);

        // Then
        assertEquals(id, result);
        verify(authorRepository).persist(mappedAuthor);
    }

    @Test
    @DisplayName("updateAuthor - Should update the author and return its id")
    void updateAuthor_shouldUpdateAuthorAndReturnId() {
        // Given
        AuthorDto authorDto = random.nextObject(AuthorDto.class);
        Long authorId = random.nextLong();

        AuthorEntity author = new AuthorEntity();
        author.setId(authorId);

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.of(author));
        given(userService.getUsername()).willReturn("test");

        // When
        Long result = authorService.updateAuthor(authorId, authorDto);

        // Then
        assertEquals(authorId, result);
        verify(authorMapper).updateAuthorFromDto(authorDto, author);
        verify(authorRepository).persist(author);
    }

    @Test
    @DisplayName("updateAuthor - Should throw NotFoundException when author is not found")
    void updateAuthor_shouldThrowNotFoundExceptionWhenAuthorNotFound() {
        // Given
        AuthorDto authorDto = random.nextObject(AuthorDto.class);
        Long authorId = random.nextLong();

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> authorService.updateAuthor(authorId, authorDto));
        assertEquals("Author not found with id: " + authorId, ex.getMessage());
    }

    @Test
    @DisplayName("deleteAuthor - Should delete the author successfully")
    void deleteAuthor_shouldDeleteAuthorSuccessfully() {
        // Given
        Long authorId = random.nextLong();
        AuthorEntity author = new AuthorEntity();
        author.setId(authorId);

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.of(author));
        given(userService.getUsername()).willReturn("test");

        // When
        authorService.deleteAuthor(authorId);

        // Then
        verify(authorRepository).deleteById(authorId);
    }

    @Test
    @DisplayName("deleteAuthor - Should throw NotFoundException when author is not found")
    void deleteAuthor_shouldThrowNotFoundExceptionWhenAuthorNotFound() {
        // Given
        Long authorId = random.nextLong();

        given(authorRepository.findByIdOptional(authorId)).willReturn(Optional.empty());
        given(userService.getUsername()).willReturn("test");

        // When / Then
        NotFoundException ex = assertThrows(NotFoundException.class, () -> authorService.deleteAuthor(authorId));
        assertEquals("Author not found with id: " + authorId, ex.getMessage());
    }
}
