package net.barnowlstudio.food_waste_backend.business;

import net.barnowlstudio.food_waste_backend.domain.Taste;

public interface TasteService {
    /** An empty taste when the user never filled it in. */
    Taste getTaste(Long userId);

    Taste saveTaste(Long userId, Taste taste);
}
