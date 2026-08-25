package com.book.dto;

import com.book.utils.enums.CountryEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthorListDisplayDto {
    Long id;
    String firstName;
    String lastName;
    LocalDate birthDate;
    CountryEnum nationality;
}
