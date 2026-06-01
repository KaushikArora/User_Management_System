package com.xebia.ums.mapper;

import com.xebia.ums.dto.UserDTO;
import com.xebia.ums.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * MapStruct mapper for converting between User entity and UserDTO.
 * Automatically generates implementation at compile time.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /** Singleton instance for non-Spring usage */
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    /**
     * Converts a User entity to a UserDTO.
     * Excludes sensitive fields like passwordHash.
     *
     * @param user the User entity
     * @return corresponding UserDTO
     */
    UserDTO toDTO(User user);

    /**
     * Converts a UserDTO back to a User entity.
     * Note: passwordHash will be null — set separately.
     *
     * @param userDTO the UserDTO
     * @return corresponding User entity (without passwordHash)
     */
    User toEntity(UserDTO userDTO);
}
