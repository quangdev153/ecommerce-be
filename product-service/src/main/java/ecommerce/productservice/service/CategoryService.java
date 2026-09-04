package ecommerce.productservice.service;

import ecommerce.common.dto.PageDTO;
import ecommerce.productservice.dto.CategoryDTO;
import ecommerce.productservice.entity.Category;
import ecommerce.productservice.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Transactional
    public PageDTO<CategoryDTO> getAllCategories(int page, int size){
        Pageable pageable = PageRequest.of(page-1, size);
        Page<Category> categoryPage = categoryRepository.findAllByIsDeletedFalse(pageable);
        List<CategoryDTO> categoryDTOS = categoryPage.getContent().stream().map(category -> mapToResponse(category)).toList();
        PageDTO<CategoryDTO> pageDTO = new PageDTO<>();
        pageDTO.setPage(categoryPage.getNumber());
        pageDTO.setData(categoryDTOS);
        pageDTO.setTotal(categoryDTOS.size());
        pageDTO.setHasMore(categoryPage.hasNext());
        return pageDTO;
    }


    public CategoryDTO mapToResponse(Category category){
        CategoryDTO categoryDTO = CategoryDTO.builder()
                .categoryName(category.getCategoryName())
                .categoryDescription(category.getCategoryDescription())
                .isActive(category.getIsActive())
                .isDeleted(category.getIsDeleted())
                .parentId(category.getParentId())
                .build();
        return categoryDTO;
    }

}
