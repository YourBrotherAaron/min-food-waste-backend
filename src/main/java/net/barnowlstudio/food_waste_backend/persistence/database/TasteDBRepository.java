package net.barnowlstudio.food_waste_backend.persistence.database;

import net.barnowlstudio.food_waste_backend.persistence.entity.TasteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TasteDBRepository extends JpaRepository<TasteEntity, Long> {
}
