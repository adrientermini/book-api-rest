package com.book.dto;

import jakarta.ws.rs.QueryParam;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthorFilter {
    @QueryParam("name")
    String name;

    @Override
    public String toString() {
        return "name='" + name + '\'';
    }
}
