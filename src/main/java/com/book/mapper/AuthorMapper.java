package com.book.mapper;

import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorListDisplayDto;
import com.book.entity.AuthorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA, uses = { BookMapper.class })
public interface AuthorMapper {
    AuthorListDisplayDto toAuthorListDisplayDto(AuthorEntity entity);

    AuthorDetailDto toAuthorDetailDto(AuthorEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books", ignore = true)
    void updateAuthorFromDto(AuthorDto dto, @MappingTarget AuthorEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books", ignore = true)
    AuthorEntity toAuthorEntity(AuthorDto dto);
}
