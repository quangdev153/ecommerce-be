package ecommerce.authservice.mapper;

import ecommerce.authservice.dto.AddressDTO;
import ecommerce.authservice.entity.Address;
import ecommerce.common.mapper.BaseMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper extends BaseMapper<Address, AddressDTO> {
}
