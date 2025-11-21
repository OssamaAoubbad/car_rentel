package com.carrental.car_rentel.mapper.UserMapper;


import com.carrental.car_rentel.dto.RegisterRequest;
import com.carrental.car_rentel.dto.UserDTO.UserDTO;
import com.carrental.car_rentel.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Convertir User → UserDTO
    @Mapping(target = "password", ignore = true) // Ne pas exposer le mot de passe
    UserDTO toDTO(User user);

    // Convertir RegisterRequest → User
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // Le mot de passe sera encodé séparément
    @Mapping(target = "role", constant = "USER")
    User toEntity(RegisterRequest registerRequest);

    // Mettre à jour une entité User existante
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    void updateUserFromDTO(UserDTO userDTO, @MappingTarget User user);
}