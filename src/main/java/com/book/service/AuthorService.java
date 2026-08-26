package com.book.service;

import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorFilter;
import com.book.dto.AuthorListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.mapper.AuthorMapper;
import com.book.repository.AuthorRepository;
import com.book.security.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
@Transactional
public class AuthorService {

    @Inject
    AuthorRepository authorRepository;

    @Inject
    AuthorMapper authorMapper;

    @Inject
    UserService userService;

    private static final Logger LOG = Logger.getLogger(AuthorService.class);

    public List<AuthorListDisplayDto> getAllAuthors() {
        List<AuthorEntity> authors = authorRepository.listAll();

        LOG.infov("|{0} | getAllAuthors| {1} authors found", userService.getUsername(), authors.size());
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public List<AuthorListDisplayDto> searchByFilters(AuthorFilter filter) {
        List<AuthorEntity> authors = authorRepository.searchByFilters(filter);

        LOG.infov("|{0} | searchByFilters| Searching author(s) with filter(s): {1}", userService.getUsername(), filter);
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public AuthorDetailDto getAuthorById(Long id) {
        return authorRepository.findByIdOptional(id)
                .map(author -> {
                    LOG.infov("|{0} | getAuthorById| Author found with id: {1}", userService.getUsername(), id);
                    return authorMapper.toAuthorDetailDto(author);
                })
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | getAuthorById| Author not found with id: {1}", userService.getUsername(), id);
                    return new NotFoundException("Author not found with id: " + id);
                });
    }

    public Long createAuthor(AuthorDto createDto) {
        AuthorEntity author = authorMapper.toAuthorEntity(createDto);
        authorRepository.persist(author);

        LOG.infov("|{0} | createAuthor| New author created with id: {1}", userService.getUsername(), author.getId());
        return author.getId();
    }

    public Long updateAuthor(Long id, AuthorDto authorDto) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | updateAuthor| Author not found with id: {1}", userService.getUsername(), id);
                    return new NotFoundException("Author not found with id: " + id);
                });

        authorMapper.updateAuthorFromDto(authorDto, author);
        authorRepository.persist(author);

        LOG.infov("|{0} | updateAuthor| Author with id: {1} updated", userService.getUsername(), author.getId());
        return author.getId();
    }

    public void deleteAuthor(Long id) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|{0} | deleteAuthor| Author not found with id: {1}", userService.getUsername(), id);
                    return new NotFoundException("Author not found with id: " + id);
                });

        authorRepository.deleteById(author.getId());
        LOG.infov("|{0} | deleteAuthor| Author with id: {1} deleted", userService.getUsername(), author.getId());
    }
}
