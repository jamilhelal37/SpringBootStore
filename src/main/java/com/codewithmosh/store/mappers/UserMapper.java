package com.codewithmosh.store.mappers;

import com.codewithmosh.store.Dtos.RegisterUserDto;
import com.codewithmosh.store.Dtos.UpdateUserDto;
import com.codewithmosh.store.Dtos.UserDto;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(RegisterUserDto request);
    void update(UpdateUserDto request, @MappingTarget() User user);
}
