package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.Taste;
import net.barnowlstudio.food_waste_backend.dto.TasteDTO;
import net.barnowlstudio.food_waste_backend.persistence.entity.TasteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface TasteMapper {
    Taste toDomain(TasteDTO dto);
    TasteDTO toDTO(Taste domain);
    @Mapping(target = "allergyConsent", expression = "java(entity.getAllergyConsentAt() != null)")
    Taste toDomain(TasteEntity entity);
    TasteEntity toEntity(Long userId, Taste taste, Instant allergyConsentAt);
}
