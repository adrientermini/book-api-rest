package com.book.dto;

import com.book.utils.enums.GenreEnum;
import jakarta.ws.rs.QueryParam;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString
public class BookFilter {
    @QueryParam("title")
    String title;

    @QueryParam("genre")
    GenreEnum genre;

    @QueryParam("releaseDate")
    LocalDate releaseDate;

    @QueryParam("author")
    String author;
}
