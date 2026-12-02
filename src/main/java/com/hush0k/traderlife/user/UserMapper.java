package com.hush0k.traderlife.user;

import com.hush0k.traderlife.user.dto.request.UserCreateDto;
import com.hush0k.traderlife.user.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.dto.response.UserResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toUser(UserCreateDto dto);
    UserResponseDto toUserResponseDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromDto(UserUpdateDto dto, @MappingTarget User user);

}
