package ecommerce.cartservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ecommerce.cartservice.dto.CartItemDTO;
import ecommerce.cartservice.dto.CartRedisItem;
import ecommerce.grpc.product.GetProductVariantRequest;
import ecommerce.grpc.product.GetProductVariantResponse;
import ecommerce.grpc.product.ProductGrpcServiceGrpc;
import ecommerce.grpc.product.ProductVariantDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GrpcClient("product-service")
    private ProductGrpcServiceGrpc.ProductGrpcServiceBlockingStub productBlockingStub;

    @Transactional
    public List<CartItemDTO> getCartItems(Long userId){
        String cartKey= "cart:"+userId;
        Map<Object,Object> map = redisTemplate.opsForHash().entries(cartKey);
        if(map.isEmpty()){
            return new ArrayList<>();
        }
        List<Long>variantIdsInCart = map.keySet().stream().map(key -> Long.parseLong(key.toString())).collect(Collectors.toList());

        GetProductVariantRequest request = GetProductVariantRequest.newBuilder()
                .addAllIds(variantIdsInCart)
                .build();

        GetProductVariantResponse response = productBlockingStub.getVariantByIds(request);

        Map<Long, ProductVariantDTO> variantDTOMap= response.getVariantsList().stream().collect(Collectors.toMap(ProductVariantDTO::getId, p -> p));

        List<CartItemDTO> cartItemDTOList=new ArrayList<>();

        for(Map.Entry<Object,Object> entry:map.entrySet()){
            Long variantId = Long.parseLong(entry.getKey().toString());
            
            CartRedisItem redisItem = parseRedisItem(entry.getValue().toString());
            if(redisItem == null) continue;
            
            ProductVariantDTO productVariantDTO = variantDTOMap.get(variantId);

            if(productVariantDTO !=null){
                cartItemDTOList.add(CartItemDTO.builder()
                                .price(productVariantDTO.getPrice())
                                .stock(productVariantDTO.getStock())
                                .imageUrl(productVariantDTO.getImgUrl())
                                .quantity(redisItem.getQuantity())
                                .selected(redisItem.getSelected())
                                .variantName(productVariantDTO.getName())
                                .variantId(variantId)
                        .build());
            }
            else{
                redisTemplate.opsForHash().delete(cartKey, String.valueOf(variantId));
            }
        }
        return cartItemDTOList;
    }

    @Transactional
    public void addToCart(Long userId, Long variantId, Integer quantity){
        String cartKey= "cart:"+userId;
        String hashKey= String.valueOf(variantId);

        Object currentObject = redisTemplate.opsForHash().get(cartKey,hashKey);
        CartRedisItem item = parseRedisItem(currentObject != null ? currentObject.toString() : null);
        
        if (item == null) {
            item = CartRedisItem.builder().quantity(0).selected(true).build();
        }
        item.setQuantity(item.getQuantity() + quantity);

        saveRedisItem(cartKey, hashKey, item);
    }
    
    @Transactional
    public void updateCartItemQuantity(Long userId, Long variantId, Integer quantity) {
        String cartKey= "cart:"+userId;
        String hashKey= String.valueOf(variantId);

        Object currentObject = redisTemplate.opsForHash().get(cartKey,hashKey);
        CartRedisItem item = parseRedisItem(currentObject != null ? currentObject.toString() : null);
        
        if (item != null) {
            item.setQuantity(quantity);
            saveRedisItem(cartKey, hashKey, item);
        }
    }

    @Transactional
    public void selectCartItem(Long userId, Long variantId, Boolean selected) {
        String cartKey= "cart:"+userId;
        String hashKey= String.valueOf(variantId);

        Object currentObject = redisTemplate.opsForHash().get(cartKey,hashKey);
        CartRedisItem item = parseRedisItem(currentObject != null ? currentObject.toString() : null);
        
        if (item != null) {
            item.setSelected(selected);
            saveRedisItem(cartKey, hashKey, item);
        }
    }

    @Transactional
    public void removeItemFromCart(Long userId, Long variantId){
        String cartKey= "cart:"+userId;
        String hashKey= String.valueOf(variantId);
        redisTemplate.opsForHash().delete(cartKey,hashKey);
    }

    @Transactional
    public void removeAllFromCart(Long userId){
        String cartKey= "cart:"+userId;
        redisTemplate.delete(cartKey);
    }
    
    private CartRedisItem parseRedisItem(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            if (!json.startsWith("{")) {
                return CartRedisItem.builder()
                        .quantity(Integer.parseInt(json))
                        .selected(true)
                        .build();
            }
            return objectMapper.readValue(json, CartRedisItem.class);
        } catch (Exception e) {
            log.error("Failed to parse CartRedisItem: {}", json, e);
            return null;
        }
    }
    
    private void saveRedisItem(String cartKey, String hashKey, CartRedisItem item) {
        try {
            String json = objectMapper.writeValueAsString(item);
            redisTemplate.opsForHash().put(cartKey, hashKey, json);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize CartRedisItem", e);
        }
    }

    @Transactional
    public List<CartItemDTO> getCartItemsSelected(Long userId){
        List<CartItemDTO> cartItemDTOList = getCartItems(userId);
        return cartItemDTOList.stream().filter(cartItemDTO -> Boolean.TRUE.equals(cartItemDTO.getSelected())).collect(Collectors.toList());
    }
}
