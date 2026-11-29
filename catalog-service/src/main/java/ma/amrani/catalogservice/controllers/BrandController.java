package ma.amrani.catalogservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.catalogservice.dtos.BrandRequest;
import ma.amrani.catalogservice.entities.Brand;
import ma.amrani.catalogservice.services.BrandService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {
    private final BrandService brandService;

    @GetMapping
    public Page<Brand> getBrands(
            @RequestParam(required = false) String search,
            @PageableDefault(size=10) Pageable pageable){
        return brandService.getBrands(search, pageable);
    }

    @PostMapping
    public ResponseEntity<Brand> createBrand(@Valid @RequestBody BrandRequest request){
        Brand brand = brandService.addBrand(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(brand);
    }


}
