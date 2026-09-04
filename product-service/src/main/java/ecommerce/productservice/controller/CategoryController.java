package ecommerce.productservice.controller;


import ecommerce.common.dto.ApiResponse;
import ecommerce.common.dto.PageDTO;
import ecommerce.productservice.dto.CategoryDTO;
import ecommerce.productservice.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<PageDTO<CategoryDTO>> getAllCategories(@RequestParam(defaultValue = "1") int page,
                                                              @RequestParam(defaultValue = "10")int size){
        return ApiResponse.success(categoryService.getAllCategories(page,size),"get-categoríes-success");

    }

}
