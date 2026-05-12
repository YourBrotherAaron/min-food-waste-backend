package net.barnowlstudio.food_waste_backend.mapper;

import net.barnowlstudio.food_waste_backend.domain.Instruction;
import net.barnowlstudio.food_waste_backend.dto.InstructionDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InstructionMapper {

    InstructionDTO toDTO(Instruction domain);

    Instruction toDomain(InstructionDTO dto);
}
