package com.codewithmosh.store.controllers;

import com.codewithmosh.store.Dtos.ProductDto;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/products")
class ProductController {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public List<ProductDto> fetchProducts(@RequestParam(name = "categoryId",required = false,defaultValue = "0" ) Byte categoryId){
       List<Product>  products = categoryId ==0 ?  productRepository.findAllWithCategory() :
               productRepository.findProductByCategoryId(categoryId);
       return products.stream().map(productMapper::toDto).toList();

    }
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id){
        var product = productRepository.findById(id).orElse(null);
        if (product==null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok(productMapper.toDto(product));

    }
    @PostMapping()
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto, UriComponentsBuilder uriBuilder){
        var category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);
        if(category==null) {
            return ResponseEntity.badRequest().build();
        }
        var product = productMapper.toEntity(productDto);
        product.setCategory(category);
        productRepository.save(product);
        productDto.setId(product.getId());
        var uri= uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(uri).body(productDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@RequestBody ProductDto productDto, @PathVariable Long id){
        var category = categoryRepository.findById(productDto.getCategoryId()).orElse(null);
        if(category==null){
            return ResponseEntity.badRequest().build();
        }
        var prdouct = productRepository.findById(id).orElse(null);
        if(prdouct==null){
            return ResponseEntity.notFound().build();
        }
        prdouct.setCategory(category);
        productMapper.update(productDto,prdouct);
        productRepository.save(prdouct);
        productDto.setId(prdouct.getId());
        return ResponseEntity.ok(productMapper.toDto(prdouct));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){
        var product = productRepository.findById(id).orElse(null);
        if(product==null){
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


}
