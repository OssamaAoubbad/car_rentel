package com.carrental.car_rentel.mapper.UserMapper;

import com.carrental.car_rentel.dto.RegisterRequest;
import com.carrental.car_rentel.dto.UserDTO.UserDTO;
import com.carrental.car_rentel.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "password", ignore = true)
    UserDTO toDTO(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // encoding ailleurs
    @Mapping(target = "enabled", constant = "false")
    @Mapping(target = "role", constant = "USER")
    User toEntity(RegisterRequest registerRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    void updateUserFromDTO(UserDTO userDTO, @MappingTarget User user);
}
