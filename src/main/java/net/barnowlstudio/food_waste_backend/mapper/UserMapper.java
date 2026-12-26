package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.AuthResponse;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    GetUserResponse domainToDTO(User dto);
    AuthResponse toAuthResponse(User domain);
    UserEntity domainToEntity(User domain);
    User entityToDomain(UserEntity entity);
}
