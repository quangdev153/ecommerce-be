package ecommerce.authservice.service;

import ecommerce.authservice.entity.Address;
import ecommerce.authservice.entity.User;
import ecommerce.authservice.repository.AddressRepository;
import ecommerce.authservice.repository.UserRepository;
import ecommerce.common.exception.ResourceNotFoundException;
import ecommerce.grpc.user.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
public class UserGrpcServiceImpl extends UserGrpcServiceGrpc.UserGrpcServiceImplBase {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    @Override
    public void getUserByIds(GetUserIdsRequest getUserIdsRequest, StreamObserver<GetUsersIdsResponse> getUsersIdsResponseStreamObserver){
        List<Long> userIds = getUserIdsRequest.getIdList();

        List<User> users = userRepository.findByIdIn(userIds);

        List<UserResponse> userResponses = users.stream().map(user -> UserResponse.newBuilder()
                .setId(user.getId())
                .setFullname(user.getFullname())
                .setAvatar(user.getAvatar())
                .build()).collect(Collectors.toList());

        GetUsersIdsResponse getUsersIdsResponse = GetUsersIdsResponse.newBuilder()
                .addAllUsers(userResponses)
                .build();

        getUsersIdsResponseStreamObserver.onNext(getUsersIdsResponse);
        getUsersIdsResponseStreamObserver.onCompleted();
    }

    @Override
    public void getAddressById(GetAddressByIdRequest request, StreamObserver<AddressGrpcDTO> response){
        Long addressId = request.getAddressId();

        Address address=addressRepository.findById(addressId).orElseThrow(() -> new ResourceNotFoundException("address not found"));

        String fullAddress = address.getAddressName()+ ", "+address.getWard()+", "+address.getCity();

        AddressGrpcDTO addressGrpcDTO = AddressGrpcDTO.newBuilder()
                .setId(addressId)
                .setFullAddress(fullAddress)
                .setOwnerName(address.getOwnerName())
                .setPhone(address.getPhone())
                .build();

        response.onNext(addressGrpcDTO);
        response.onCompleted();
    }



}
