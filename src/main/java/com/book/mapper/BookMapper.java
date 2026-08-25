package com.book.mapper;

import com.book.dto.BookAuthorDetailDto;
import com.book.dto.BookDto;
import com.book.dto.BookListDisplayDto;
import com.book.entity.AuthorEntity;
import com.book.entity.BookEntity;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface BookMapper {
    @Mapping(target = "author", source = "author", qualifiedByName = "getAuthor")
    @Mapping(target = "authorId", source = "author.id")
    BookListDisplayDto toBookListDisplayDto(BookEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    BookEntity toBookEntity(BookDto dto);

    BookAuthorDetailDto toBookAuthorDetailDto(BookEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    void updateBookFromDto(BookDto dto, @MappingTarget BookEntity entity);

    @Named("getAuthor")
    default String getAuthor(AuthorEntity author) {
        return author.getFirstName() + " " + author.getLastName();
    }
}
