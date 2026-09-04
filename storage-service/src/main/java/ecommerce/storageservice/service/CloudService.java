package ecommerce.storageservice.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import ecommerce.common.exception.BusinessException;
import ecommerce.storageservice.config.CloudConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudService {
    private final Cloudinary cloudinary;

    public String upload(Long userId, MultipartFile file,String folder) throws IOException {
        if(userId==null||file==null){
            throw new BusinessException("Lỗi file hoặc k thấy user");
        }
        try {
            Map<?, ?> results = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", folder,
                    "resource_type", "image"));
            return results.get("secure_url").toString();
        }catch (Exception e){
            throw new BusinessException(e.getMessage());
        }
    }

    public List<String> uploads(Long userId, List<MultipartFile> files, String folder) throws IOException{
        return files.stream().map(multipartFile -> {
            try {
                return upload(userId,multipartFile,folder);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).toList();
    }




}
