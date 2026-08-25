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
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
@Transactional
public class AuthorService {

    @Inject
    AuthorRepository authorRepository;

    @Inject
    AuthorMapper authorMapper;

    private static final Logger LOG = Logger.getLogger(AuthorService.class);

    public List<AuthorListDisplayDto> getAllAuthors() {
        List<AuthorEntity> authors = authorRepository.listAll();

        LOG.infov("|AuthorService | getAllAuthors| {0} authors found", authors.size());
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public List<AuthorListDisplayDto> searchByFilters(AuthorFilter filter) {
        List<AuthorEntity> authors = authorRepository.searchByFilters(filter);

        LOG.infov("|AuthorService | searchByFilters| Searching author(s) with filter(s): {0}", filter);
        return authors.stream().map(authorMapper::toAuthorListDisplayDto).toList();
    }

    public AuthorDetailDto getAuthorById(Long id) {
        return authorRepository.findByIdOptional(id)
                .map(authorMapper::toAuthorDetailDto)
                .orElseThrow(() -> {
                    LOG.warnv("|AuthorService | getAuthorById| Author not found with id: {0}", id);
                    return new NotFoundException("Author not found with id: " + id);
                });
    }

    public Long createAuthor(AuthorDto createDto) {
        AuthorEntity author = authorMapper.toAuthorEntity(createDto);
        authorRepository.persist(author);

        LOG.infov("|AuthorService | createAuthor| New author created with id: {0}", author.getId());
        return author.getId();
    }

    public Long updateAuthor(Long id, AuthorDto authorDto) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|AuthorService | updateAuthor| Author not found with id: {0}", id);
                    return new NotFoundException("Author not found with id: " + id);
                });

        authorMapper.updateAuthorFromDto(authorDto, author);
        authorRepository.persist(author);

        LOG.infov("|AuthorService | updateAuthor| Author with id: {0} updated", author.getId());
        return author.getId();
    }

    public void deleteAuthor(Long id) {
        AuthorEntity author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> {
                    LOG.warnv("|AuthorService | deleteAuthor| Author not found with id: {0}", id);
                    return new NotFoundException("Author not found with id: " + id);
                });

        authorRepository.deleteById(author.getId());
        LOG.infov("|AuthorService | deleteAuthor| Author with id: {0} deleted", author.getId());
    }
}
