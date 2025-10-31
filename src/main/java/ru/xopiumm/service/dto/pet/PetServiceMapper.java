package ru.xopiumm.service.dto.pet;

import org.springframework.stereotype.Component;
import ru.xopiumm.controller.dto.pet.PetReceived;
import ru.xopiumm.controller.dto.pet.PetSent;
import ru.xopiumm.model.Color;
import ru.xopiumm.model.Pet;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class PetServiceMapper {
    public PetServiceNoId fromReceived(PetReceived dto) {
        PetServiceNoId petServiceNoId = new PetServiceNoId();

        petServiceNoId.setName(dto.getName());
        petServiceNoId.setBirthday(dto.getBirthday());
        petServiceNoId.setBreed(dto.getBreed());
        petServiceNoId.setColor(dto.getColor());
        petServiceNoId.setOwnerId(dto.getOwnerId());
        petServiceNoId.setFriendIds(dto.getFriendIds());
        
        return petServiceNoId;
    }

    public PetServiceId toServiceId(Pet pet) {
        PetServiceId dto = new PetServiceId();

        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setBirthday(pet.getBirthday());
        dto.setBreed(pet.getBreed());
        dto.setColor(pet.getColor() != null ? pet.getColor().name() : null);
        dto.setOwnerId(pet.getOwner() != null ? pet.getOwner().getId() : null);
        
        Set<Long> friendIds = Stream.concat(
                pet.getFriends().stream(),
                pet.getFriendOf().stream()
            )
            .map(Pet::getId)
            .collect(Collectors.toSet());
            
        dto.setFriendIds(friendIds);
        
        return dto;
    }

    public Pet toPet(PetServiceNoId dto) {
        Pet pet = new Pet();

        pet.setName(dto.getName());
        pet.setBirthday(dto.getBirthday());
        pet.setBreed(dto.getBreed());
        
        if (dto.getColor() != null) {
            pet.setColor(Color.valueOf(dto.getColor().toUpperCase()));
        }
        
        return pet;
    }

    public PetSent toPetSent(PetServiceId dto) {
        PetSent sent = new PetSent();

        sent.setId(dto.getId());
        sent.setName(dto.getName());
        sent.setBirthday(dto.getBirthday());
        sent.setBreed(dto.getBreed());
        sent.setColor(dto.getColor());
        sent.setOwnerId(dto.getOwnerId());
        sent.setFriendIds(dto.getFriendIds());
        
        return sent;
    }
}
