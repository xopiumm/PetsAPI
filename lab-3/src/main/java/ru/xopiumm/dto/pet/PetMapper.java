package ru.xopiumm.dto.pet;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.xopiumm.model.Pet;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class PetMapper {
    public PetSent toDTO(Pet pet) {
        PetSent dto = new PetSent();

        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setBirthday(pet.getBirthday());

        dto.setBreed(pet.getBreed());
        dto.setColor(pet.getColor().name());

        dto.setOwnerId(pet.getOwner() != null ? pet.getOwner().getId() : null);

        Set<Long> allFriendIds = Stream.concat(
                pet.getFriends().stream(),
                pet.getFriendOf().stream()
            )
            .map(Pet::getId)
            .collect(Collectors.toSet());

        dto.setFriendIds(allFriendIds);

        return dto;
    }
}
