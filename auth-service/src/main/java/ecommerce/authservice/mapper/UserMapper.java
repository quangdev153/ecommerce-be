package ecommerce.authservice.mapper;


import ecommerce.authservice.dto.UserDTO;
import ecommerce.authservice.entity.User;
import ecommerce.common.mapper.BaseMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper extends BaseMapper<User, UserDTO> {
}
