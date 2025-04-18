package ru.xopiumm.service.pet;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.xopiumm.dto.pet.PetReceived;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Color;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;

import java.time.LocalDate;
import java.util.List;

import static ru.xopiumm.service.pet.PetSpecifications.*;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;

    public Pet createPet(PetReceived dto) {
        Pet pet = new Pet();

        pet.setName(dto.getName());
        pet.setBirthday(dto.getBirthday());
        pet.setBreed(dto.getBreed());
        pet.setColor(Color.valueOf(dto.getColor().toUpperCase()));

        if (dto.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new NotFoundException("Owner not found: " + dto.getOwnerId()));
            pet.setOwner(owner);
        }

        petRepository.save(pet);

        if (dto.getFriendIds() != null) {
            List<Pet> friends = petRepository.findAllById(dto.getFriendIds());
            for (Pet friend : friends) {
                pet.addFriend(friend);
            }
        }

        return petRepository.save(pet);
    }

    public Page<Pet> getFilteredPets(String name, LocalDate birthday, Long ownerId, Long friendId, Pageable pageable) {
        Specification<Pet> spec = Specification.where(hasName(name))
                .and(hasBirthday(birthday))
                .and(hasOwnerId(ownerId))
                .and(hasFriendId(friendId));

        return petRepository.findAll(spec, pageable);
    }

    public Pet getById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + id));
    }

    public void deleteById(Long id) {
        Pet pet = getById(id);

        for (Pet friend : pet.getFriends()) {
            friend.getFriendOf().remove(pet);
        }
        for (Pet friend : pet.getFriendOf()) {
            friend.getFriends().remove(pet);
        }

        if (pet.getOwner() != null) {
            pet.getOwner().getPets().remove(pet);
            pet.setOwner(null);
        }

        pet.getFriends().clear();
        pet.getFriendOf().clear();

        petRepository.delete(pet);
    }

    public void deleteAll() {
        List<Pet> pets = petRepository.findAll();
        for (Pet pet : pets) {
            for (Pet friend : pet.getFriends()) {
                friend.getFriendOf().remove(pet);
            }
            for (Pet friend : pet.getFriendOf()) {
                friend.getFriends().remove(pet);
            }

            if (pet.getOwner() != null) {
                pet.getOwner().getPets().remove(pet);
                pet.setOwner(null);
            }

            pet.getFriends().clear();
            pet.getFriendOf().clear();
        }

        petRepository.deleteAll();
    }

    public Pet updatePet(Long id, PetReceived dto) {
        Pet pet = getById(id);

        if (dto.getName() != null)
            pet.setName(dto.getName());

        if (dto.getBirthday() != null)
            pet.setBirthday(dto.getBirthday());

        if (dto.getBreed() != null)
            pet.setBreed(dto.getBreed());

        if (dto.getColor() != null)
            pet.setColor(Color.valueOf(dto.getColor().toUpperCase()));

        if (dto.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new NotFoundException("Owner not found: " + dto.getOwnerId()));
            pet.setOwner(owner);
        }

        if (dto.getFriendIds() != null) {
            for (Pet friend : pet.getFriends()) {
                friend.getFriendOf().remove(pet);
            }
            for (Pet friend : pet.getFriendOf()) {
                friend.getFriends().remove(pet);
            }
            pet.getFriends().clear();
            pet.getFriendOf().clear();

            List<Pet> newFriends = petRepository.findAllById(dto.getFriendIds());
            newFriends.forEach(pet::addFriend);
        }

        return petRepository.save(pet);
    }
}
