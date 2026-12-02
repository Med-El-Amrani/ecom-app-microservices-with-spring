package ma.amrani.catalogservice.dtos;

public record CategoryResponse(Long id, String name, String slug, Long parentId) {}
