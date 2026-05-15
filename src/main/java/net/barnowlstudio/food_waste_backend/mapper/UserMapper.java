package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.User;
import net.barnowlstudio.food_waste_backend.dto.response.user.GetUserResponse;
import net.barnowlstudio.food_waste_backend.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    GetUserResponse domainToDTO(User dto);
    UserEntity domainToEntity(User domain);
    User entityToDomain(UserEntity entity);
}
