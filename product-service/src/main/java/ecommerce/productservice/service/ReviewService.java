package ecommerce.productservice.service;

import ecommerce.common.dto.PageDTO;
import ecommerce.grpc.user.GetUserIdsRequest;
import ecommerce.grpc.user.GetUsersIdsResponse;
import ecommerce.grpc.user.UserGrpcServiceGrpc;
import ecommerce.grpc.user.UserResponse;
import ecommerce.productservice.dto.ReviewDTO;
import ecommerce.productservice.entity.ProductVariants;
import ecommerce.productservice.entity.Review;
import ecommerce.productservice.repository.ProductRepository;
import ecommerce.productservice.repository.ProductVariantRepository;
import ecommerce.productservice.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @GrpcClient("auth-service")
    private UserGrpcServiceGrpc.UserGrpcServiceBlockingStub userGrpcServiceBlockingStub;
 //   private UserGrpcServiceGrpc.UserGrpcServiceStub userGrpcServiceStub;  bất đồng bộ


    @Transactional
    public PageDTO<ReviewDTO> getProductReviews(Long productId ,int page, int size) {
        Pageable pageable = PageRequest.of(page-1, size);
        Page<Review> reviews = reviewRepository.findByProductId(productId,pageable);
        List<Review> reviewList = reviews.getContent();
        if (reviewList.isEmpty()) {
            return null;
        }
        List<Long> userIds = reviewList.stream()
                .map(Review::getUserId)
                .distinct()
                .toList();
        GetUserIdsRequest grpcRequest = GetUserIdsRequest.newBuilder()
                .addAllId(userIds)
                .build();
        GetUsersIdsResponse grpcResponse = userGrpcServiceBlockingStub.getUserByIds(grpcRequest);
        Map<Long, UserResponse> userMap = grpcResponse.getUsersList().stream()
                .collect(Collectors.toMap(UserResponse::getId, user -> user));
        List<ReviewDTO> reviewDTOS= reviewList.stream().map(review -> {

            ProductVariants variant = productVariantRepository.findById(review.getProductVariantId()).orElse(null);

            UserResponse userGrpc = userMap.get(review.getUserId());
            return ReviewDTO.builder()
                    .id(review.getId())
                    .rating(review.getRating())
                    .reviewContent(review.getComment())
                    .productVariantId(review.getProductVariantId())
                    .productVariantName(variant != null ? variant.getVariantName() : "Phân loại ẩn")

                    .userId(review.getUserId())
                    .userFullname(userGrpc != null ? userGrpc.getFullname() : "Người dùng ẩn danh")
                    .avatar(userGrpc != null ? userGrpc.getAvatar() : "default-avatar.png")
                    .build();
        }).collect(Collectors.toList());

        PageDTO<ReviewDTO> pageDTO = new PageDTO<>();
        pageDTO.setTotal(reviewList.size());
        pageDTO.setPage(reviews.getNumber());
        pageDTO.setData(reviewDTOS);
        pageDTO.setHasMore(reviews.hasNext());
        return pageDTO;
    }


    @Transactional
    public ReviewDTO addReview(Long id, ReviewDTO request) {
        Review review = reviewRepository.findByIdAndUserId(id,request.getUserId());
        if(review==null){
            review  = Review.builder()
                    .images(request.getImages())
                    .comment(request.getReviewContent())
                    .userId(request.getUserId())
                    .rating(request.getRating())
                    .productVariantId(request.getProductVariantId())
                    .build();
        }
        return mapToResponse(review);
    }

    private ReviewDTO mapToResponse(Review review) {
        return ReviewDTO.builder()
                .images(review.getImages())
                .reviewContent(review.getComment())
                .reviewContent(review.getComment())
                .isDeleted(review.getIsDeleted())
                .id(review.getId())

                .build();
    }
}


