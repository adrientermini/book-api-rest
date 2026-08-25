package com.book.dto;

import com.book.utils.enums.GenreEnum;
import com.book.utils.enums.LanguageEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookDto {
    String title;
    GenreEnum genre;
    LocalDate releaseDate;
    LanguageEnum originalLanguage;
    Long authorId;
}
