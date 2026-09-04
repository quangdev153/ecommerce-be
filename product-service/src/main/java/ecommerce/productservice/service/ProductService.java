package ecommerce.productservice.service;


import ecommerce.common.dto.PageDTO;

import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.productservice.dto.HomeResponseDTO;
import ecommerce.productservice.dto.ProductDTO;
import ecommerce.productservice.dto.ProductImageDTO;
import ecommerce.productservice.dto.ProductVariantDTO;
import ecommerce.productservice.entity.Product;
import ecommerce.productservice.entity.ProductImage;
import ecommerce.productservice.entity.ProductVariants;
import ecommerce.productservice.entity.Shop;
import ecommerce.productservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final ShopRepository shopRepository;

    @Transactional
    public PageDTO<ProductDTO> getAllProduct(int page, int size, String keyword, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, String sortBy, String sortDir){
        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.isEmpty() && !"price".equalsIgnoreCase(sortBy)) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, sortBy);
        }

        Pageable pageable = PageRequest.of(page-1, size, sort);
        Specification<Product> spec = ProductSpecification.filterProducts(keyword, minPrice, maxPrice, sortBy, sortDir);
        
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        List<Long> productIds = productPage.getContent().stream().map(Product::getId).toList();
        
        List<ProductVariants> allVariants = productVariantRepository.findByProductIdIn(productIds);
        List<ProductImage> images = productImageRepository.findByProductIdIn(productIds);
        
        List<ProductDTO> productDTOList = productPage.getContent().stream().map(product -> {
            List<ProductVariants> variants = allVariants.stream()
                    .filter(v -> v.getProductId().equals(product.getId()))
                    .toList();

            List<ProductImage> image = images.stream().filter(i -> i.getProductId().equals(product.getId())).toList();
            return maptoResponse(product, variants,image);
        }).toList();

        PageDTO<ProductDTO> pageDTO = new PageDTO<>();
        pageDTO.setPage(page);
        pageDTO.setData(productDTOList);
        pageDTO.setTotal((int) productPage.getTotalElements());
        pageDTO.setHasMore(productPage.hasNext());

        return pageDTO;
    }

    @Transactional
    public ProductDTO getProductDetail(Long productId){
        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy product"));
        List<ProductVariants> variants = productVariantRepository.findByProductId(productId);
        List<ProductImage> images = productImageRepository.findByProductId(productId);
        return  maptoResponse(product, variants,images);
    }

    @Transactional
    public PageDTO<ProductDTO> getProductByCategory(Long categoryId, int page, int size){
        Pageable pageable = PageRequest.of(page-1, size);
        Page<Product> productPage = productRepository.findByCategoryId(categoryId,pageable);
        List<Long> productIds = productPage.getContent().stream().map(Product::getId).toList();
        List<ProductVariants> allVariants = productVariantRepository.findByProductIdIn(productIds);
        List<ProductImage> allImages = productImageRepository.findByProductIdIn(productIds);
        List<ProductDTO> productDTOList = productPage.getContent().stream().map(product -> {
            List<ProductVariants> variants = allVariants.stream()
                    .filter(v -> v.getProductId().equals(product.getId()))
                    .toList();
            List<ProductImage> images = allImages.stream().filter(i -> i.getProductId().equals(product.getId())).toList();
            return maptoResponse(product, variants,images);
    }).toList();
        PageDTO<ProductDTO> pageDTO = new PageDTO<>();
        pageDTO.setPage(page);
        pageDTO.setData(productDTOList);
        pageDTO.setTotal((int) productPage.getTotalElements());
        pageDTO.setHasMore(productPage.hasNext());

        return pageDTO;
    }


    @Transactional
    public List<ProductDTO> getProductBySuggest(String keyword){
        List<Product> products = productRepository.findTop5ByNameContainingIgnoreCase(keyword);
        List<Long> productIds = products.stream().map(Product::getId).toList();
        List<ProductVariants> allVariants = productVariantRepository.findByProductIdIn(productIds);
        List<ProductImage> allImages = productImageRepository.findByProductIdIn(productIds);
        return products.stream().map(product -> {
            List<ProductVariants> variants = allVariants.stream()
                    .filter(v -> v.getProductId().equals(product.getId()))
                    .toList();
            List<ProductImage> images = allImages.stream().filter(i -> i.getProductId().equals(product.getId())).toList();
            return maptoResponse(product, variants,images);
        }).toList();
    }

    @Transactional
    public PageDTO<ProductDTO> getProducts(Long userId,int page, int size){
        Pageable pageable = PageRequest.of(page-1, size);
        Shop shop =  shopRepository.findByOwnerId(userId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy Shop"));
        Page<Product> products = productRepository.findByShopId(shop.getId(),pageable);
        List<Long> productIds = products.stream().map(Product::getId).toList();
        List<ProductVariants> allVariants = productVariantRepository.findByProductIdIn(productIds);
        List<ProductImage> allImages = productImageRepository.findByProductIdIn(productIds);
        List<ProductDTO> productDTOList = products.stream().map(product -> {
            List<ProductVariants> variants = allVariants.stream()
                    .filter(v -> v.getProductId().equals(product.getId()))
                    .toList();
            List<ProductImage> images = allImages.stream().filter(i -> i.getProductId().equals(product.getId())).toList();
            return maptoResponse(product, variants,images);
        }).toList();
        PageDTO<ProductDTO> pageDTO = new PageDTO<>();
        pageDTO.setPage(products.getNumber());
        pageDTO.setData(productDTOList);
        pageDTO.setTotal((int) products.getTotalElements());
        pageDTO.setHasMore(products.hasNext());
        return pageDTO;
    }

    @Transactional
    public void addProduct(Long userId, ProductDTO request){
        Shop shop =  shopRepository.findByOwnerId(userId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy Shop"));
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .shopId(shop.getId())
                .active(true)
                .slug(request.getSlug())
                .avgRating(0.0)
                .categoryId(request.getCategoryIds())
                .soldCount(0)
                .build();
        productRepository.save(product);
    for(ProductVariantDTO variants : request.getVariants()){
        ProductVariants productVariants = ProductVariants.builder()
                .sku(variants.getSku())
                .productId(product.getId())
                .variantName(variants.getVariantName())
                .price(variants.getPrice())
                .image(variants.getImage())
                .stock(variants.getStock())
                .build();
        productVariantRepository.save(productVariants);
    }

    for(ProductImageDTO images : request.getImages()){
        ProductImage image1 = ProductImage.builder()
                .productId(product.getId())
                .image(images.getImage())
                .isThumbnail(images.getIsThumbnail())
                .build();
        productImageRepository.save(image1);
    }
    log.info("Tạo sản phảm thành công");
    }

    @Transactional
    public void updateStock(Long variantId,int stock){
        ProductVariants productVariants = productVariantRepository.findById(variantId).orElseThrow(()-> new ResourceNotFoundException("Không tìm thấy Shop"));
        productVariants.setStock(stock);
        productVariantRepository.save(productVariants);
        log.info("Sửa số lượng sản phẩm thành công");
    }

    @Transactional
    public void updateProduct(Long productId, ProductDTO request){
        Product product = productRepository.findById(productId).orElseThrow(()-> new ResourceNotFoundException("product-not-found"));
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setActive(request.getActive());
        product.setSlug(request.getSlug());
        product.setCategoryId(request.getCategoryIds());
        productRepository.save(product);

        for(ProductVariantDTO variants : request.getVariants()){
            if(variants.getId() != null){
                ProductVariants productVariants = productVariantRepository.findById(variants.getId()).orElseThrow(()-> new ResourceNotFoundException("product-variant-not-found"));
                productVariants.setSku(variants.getSku());
                productVariants.setVariantName(variants.getVariantName());
                productVariants.setPrice(variants.getPrice());
                productVariants.setImage(variants.getImage());
                productVariants.setStock(variants.getStock());
                productVariantRepository.save(productVariants);
            }
            else{
                ProductVariants productVariants = ProductVariants.builder()
                        .sku(variants.getSku())
                        .productId(product.getId())
                        .variantName(variants.getVariantName())
                        .price(variants.getPrice())
                        .image(variants.getImage())
                        .stock(variants.getStock())
                        .build();
                productVariantRepository.save(productVariants);
            }
        }
        for(ProductImageDTO images : request.getImages()){
            if(images.getId() != null){
                ProductImage productImage = productImageRepository.findById(images.getId()).orElseThrow(()-> new ResourceNotFoundException("product-image-not-found"));
                productImage.setImage(images.getImage());
                productImage.setIsThumbnail(images.getIsThumbnail());
                productImageRepository.save(productImage);
            }
            else{
                ProductImage image1 = ProductImage.builder()
                        .productId(product.getId())
                        .image(images.getImage())
                        .isThumbnail(images.getIsThumbnail())
                        .build();
                productImageRepository.save(image1);
            }
        }
        log.info("Update sản phẩm thành công");
    }

    @Transactional
    public void deleteProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("product-not-found"));
        product.setIsDeleted(true);
        product.setActive(false);
        productRepository.save(product);
        log.info("Xóa sản phẩm thành công");
    }


    private ProductDTO maptoResponse(Product product, List<ProductVariants> variants,List<ProductImage> images){
        List<ProductVariantDTO> variantRequests = variants.stream()
                .map(v -> ProductVariantDTO.builder()
                        .variantName(v.getVariantName())
                        .price(v.getPrice())
                        .image(v.getImage())
                        .build())
                .toList();

        List<ProductImageDTO> imageDTOS = images.stream().map(i -> ProductImageDTO.builder()
                .isThumbnail(i.getIsThumbnail())
                .image(i.getImage())
                .productId(product.getId())
                .build()).toList();

        return ProductDTO.builder()
                .name(product.getName())
                .description(product.getDescription())
                .isDeleted(product.getIsDeleted())
                .variants(variantRequests)
                .active(product.getActive())
                .images(imageDTOS)
                .slug(product.getSlug())
                .build();
    }

}
