package ecommerce.productservice.controller;

import ecommerce.common.controller.BaseController;
import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.common.service.BaseService;
import ecommerce.productservice.dto.HomeResponseDTO;
import ecommerce.productservice.dto.ProductDTO;
import ecommerce.productservice.dto.ReviewDTO;
import ecommerce.productservice.service.ProductService;
//import ecommerce.productservice.service.ReviewService;
import ecommerce.productservice.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;

    @GetMapping
    public ApiResponse<PageDTO<ProductDTO>> getAllProduct(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ApiResponse.success(productService.getAllProduct(page, size, keyword, minPrice, maxPrice, sortBy, sortDir), "get-all-product-success");
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDTO> getProductDetail(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductDetail(id), "get-product-detail-success");
    }


    @GetMapping("/{categoryId}")
    public ApiResponse<PageDTO<ProductDTO>> getAllProductByCategoryId(@PathVariable Long categoryId,
                                                                      @RequestParam(defaultValue = "1") int page,
                                                                      @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(productService.getProductByCategory(categoryId, page, size), "get-product-category-success");
    }

    @GetMapping("/{id}/reviews")
    public ApiResponse<PageDTO<ReviewDTO>> getReviewByProduct(@PathVariable(name = "id") Long productId,
                                                              @RequestParam(defaultValue = "1") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(reviewService.getProductReviews(productId, page, size), "get-review-product-success");
    }

//
//    @PostMapping("/{id}/reviews")
//    public ApiResponse<ReviewDTO> addReview(@PathVariable Long id, @RequestBody ReviewDTO request) {
//        return ApiResponse.success(reviewService.addReview(id,request),"add-review-success");
//    }

    @GetMapping("/search-suggest")
    public ApiResponse<List<ProductDTO>> searchSuggest(@RequestParam String keyword) {
        return ApiResponse.success(productService.getProductBySuggest(keyword),"get-suggest-success");
    }

//    @GetMapping("/home")
//    public ApiResponse<HomeResponseDTO> getHomepage() {
//        return ApiResponse.success(productService.getHomePage(),"get-home-data-success");
//    }

}

