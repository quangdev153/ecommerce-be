package ecommerce.authservice.service;


import ecommerce.authservice.dto.AddressDTO;
import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.entity.Address;
import ecommerce.authservice.entity.User;
import ecommerce.authservice.mapper.AddressMapper;
import ecommerce.authservice.mapper.UserMapper;
import ecommerce.authservice.repository.AddressRepository;
import ecommerce.authservice.repository.UserRepository;
import ecommerce.common.dto.PageDTO;
import ecommerce.common.exception.BusinessException;
import ecommerce.common.security.JWTUtil;
import ecommerce.common.exception.ResourceNotFoundException;
import jakarta.persistence.Column;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final PasswordEncoder passwordEncoder;


    @Transactional
    public UserDTO getUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user-not-found"));
        UserDTO response = userMapper.toDto(user);
        response.setPassword(null);
        return response;
    }


    @Transactional
    public PageDTO<AddressDTO> getAllAddressByUser(Long userId, int page, int size){
        Pageable pageable = PageRequest.of(page-1,size);
        Page<Address> addresses = addressRepository.findByUserId(userId,pageable);
        List<AddressDTO> addressDTOS = addresses.getContent().stream().map(address -> mapToResponse(address)).toList();
        PageDTO<AddressDTO> response = new PageDTO<>();
        response.setData(addressDTOS);
        response.setPage(page);
        response.setTotal(addressDTOS.size());
        response.setHasMore(addresses.hasNext());
    return response;
    }



    @Transactional
    public AddressDTO createAddress(Long userId, AddressDTO addressDTO){
        if(userId == null){
            throw new ResourceNotFoundException("user-not-found");
        }
        Address address = Address.builder()
                .addressName(addressDTO.getAddressName())
                .ward(addressDTO.getWard())
                .city(addressDTO.getCity())
                .ownerName(addressDTO.getOwnerName())
                .type(addressDTO.getType())
                .isDefault(addressDTO.getIsDefault())
                .userId(userId)
                .build();

        addressRepository.save(address);
        return mapToResponse(address);
    }


    @Transactional
    public AddressDTO updateAddress(Long userId,Long id, AddressDTO addressDTO){
        if(userId == null){
            throw new ResourceNotFoundException("user-not-found");
        }
        Address address = addressRepository.findByIdAndUserId(id,userId);
        address.setAddressName(addressDTO.getAddressName());
        address.setWard(addressDTO.getWard());
        address.setCity(addressDTO.getCity());
        address.setOwnerName(addressDTO.getOwnerName());
        address.setType(addressDTO.getType());
        address.setIsDefault(addressDTO.getIsDefault());
         addressRepository.save(address);
        return mapToResponse(address);
    }

    @Transactional
    public void deleteAddress(Long userId,Long id){
        if(userId == null){
            throw new ResourceNotFoundException("user-not-found");
        }
        Address address = addressRepository.findByIdAndUserId(id,userId);
        address.setIsDeleted(true);
        addressRepository.save(address);
    }

    @Transactional
    public void defaultAddress(Long id, Long userId){
        Address address = addressRepository.findByUserIdAndIsDefaultTrue(userId);
        address.setIsDefault(false);
        Address newAddress = addressRepository.findByIdAndUserId(id,userId);
        newAddress.setIsDefault(true);
        addressRepository.save(newAddress);
    }

    @Transactional
    public void updateUser(Long userId, UserDTO request){
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user-not-found"));
        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUsername(request.getUsername());
        user.setGender(request.getGender());
       userRepository.save(user);
    }

    @Transactional
    public void updateAva(Long userId, String url){
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user-not-found"));
        user.setAvatar(url);
        userRepository.save(user);
    }

    @Transactional
    public void updatePass(Long userId, String oldPassword, String newPassword){
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user-not-found"));
        if(!passwordEncoder.encode(oldPassword).equalsIgnoreCase(user.getPassword())){
           throw new BusinessException("Mật khẩu cũ không đúng, mời nhập lại");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        log.info("Thay đổi mkhau thành công");
        userRepository.save(user);
    }


    private AddressDTO mapToResponse(Address address){
        return addressMapper.toDto(address);
    }

}
