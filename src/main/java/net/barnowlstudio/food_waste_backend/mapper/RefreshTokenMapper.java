package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.RefreshToken;
import net.barnowlstudio.food_waste_backend.persistence.entity.RefreshTokenEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RefreshTokenMapper {

    @Mapping(target = "user", ignore = true)
    RefreshTokenEntity toEntity(RefreshToken refreshToken);

    @Mapping(source = "user.id", target = "userId")
    RefreshToken toDomain(RefreshTokenEntity refreshTokenEntity);
}
