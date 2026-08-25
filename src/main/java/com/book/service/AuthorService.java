package com.book.service;

import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorFilter;
import com.book.dto.AuthorListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.mapper.AuthorMapper;
import com.book.repository.AuthorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import com.book.utils.enums.CountryEnum;

import java.util.List;

@ApplicationScoped
@Transactional
public class AuthorService {

    @Inject
    AuthorRepository authorRepository;

    @Inject
    AuthorMapper authorMapper;

    public List<AuthorListDisplayDto> getAllAuthors() {
        List<AuthorEntity> authors = authorRepository.listAll();
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public List<AuthorListDisplayDto> searchByFilters(AuthorFilter filter) {
        List<AuthorEntity> authors = authorRepository.searchByFilters(filter);
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public AuthorDetailDto getAuthorById(Long id) {
        return authorRepository.findByIdOptional(id)
                .map(authorMapper::toAuthorDetailDto)
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + id));
    }

    public Long createAuthor(AuthorDto createDto) {
        AuthorEntity author = authorMapper.toAuthorEntity(createDto);
        authorRepository.persist(author);

        return author.getId();
    }

    public Long updateAuthor(Long id, AuthorDto authorDto) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + id));

        authorMapper.updateAuthorFromDto(authorDto, author);
        authorRepository.persist(author);

        return author.getId();
    }

    public void deleteAuthor(Long id) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Author not found with id: " + id));

        authorRepository.deleteById(author.getId());
    }
}
