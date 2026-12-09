package com.hush0k.traderlife.user.internal;

import com.hush0k.traderlife.user.UserCreateDto;
import com.hush0k.traderlife.user.UserShortResponseDto;
import com.hush0k.traderlife.user.internal.dto.request.UserUpdateDto;
import com.hush0k.traderlife.user.internal.dto.response.DeletedUserResponseDto;
import com.hush0k.traderlife.user.internal.dto.response.UserResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toUser(UserCreateDto dto);
    UserResponseDto toUserResponseDto(User user);
    DeletedUserResponseDto toDeletedUserResponseDto(User user);
    UserShortResponseDto toUserShortResponseDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromDto(UserUpdateDto dto, @MappingTarget User user);

}
