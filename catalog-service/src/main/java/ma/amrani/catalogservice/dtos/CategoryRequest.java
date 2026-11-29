package ma.amrani.catalogservice.dtos;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest (
        @NotBlank String name,
        @NotBlank String slug,
        Long parentId
){
}
