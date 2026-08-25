package com.book.entity;

import com.book.utils.enums.GenreEnum;
import com.book.utils.enums.LanguageEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Entity
@Table(name = "book")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "title", nullable = false)
    String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "genre", nullable = false)
    GenreEnum genre;

    @Column(name = "release_date")
    LocalDate releaseDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_language")
    LanguageEnum originalLanguage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    AuthorEntity author;
}
