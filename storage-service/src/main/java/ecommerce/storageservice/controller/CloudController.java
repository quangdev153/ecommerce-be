package ecommerce.storageservice.controller;

import ecommerce.common.dto.ApiResponse;
import ecommerce.common.exception.BusinessException;
import ecommerce.storageservice.service.CloudService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/upload")
public class CloudController {
    private final CloudService cloudService;


    @PostMapping
    public ApiResponse<Map<String,String>> upload (@RequestHeader(name = "X-User-Id") Long userId, @RequestParam(name = "file")MultipartFile file) throws IOException {
        if(userId==null){
            throw new BusinessException("Lỗi ko tìm thấy user đăng");
        }
        String url=cloudService.upload(userId,file,"Qshop");
        return ApiResponse.success(Map.of("url",url),"upload-success");
    }

    @PostMapping("/multi")
    public ApiResponse<Map<String,List<String>>> uploads(@RequestHeader(name = "X-User-Id") Long userId, @RequestParam(name = "file")List<MultipartFile> files) throws IOException {
        if(userId==null){
            throw new BusinessException("Lỗi ko tìm thấy user đăng");
        }
        List<String> urls=cloudService.uploads(userId,files,"Qshop");
        return ApiResponse.success(Map.of("url",urls),"upload-success");
    }

}
