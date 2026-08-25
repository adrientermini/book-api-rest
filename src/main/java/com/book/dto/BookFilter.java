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
public class BookFilter {
    @QueryParam("title")
    String title;

    @QueryParam("genre")
    GenreEnum genre;

    @QueryParam("releaseDate")
    LocalDate releaseDate;

    @QueryParam("author")
    String author;

    @Override
    public String toString() {
        return "title='" + title + '\'' +
                ", genre=" + genre +
                ", releaseDate=" + releaseDate +
                ", author='" + author + '\'';
    }
}
