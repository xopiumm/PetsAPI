package ru.xopiumm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Color;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;
import ru.xopiumm.service.dto.pet.PetServiceId;
import ru.xopiumm.service.dto.pet.PetServiceMapper;
import ru.xopiumm.service.dto.pet.PetServiceNoId;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static ru.xopiumm.service.PetSpecifications.*;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final PetServiceMapper petServiceMapper;

    @Transactional
    public PetServiceId createPet(PetServiceNoId serviceDTO) {
        Pet pet = petServiceMapper.toPet(serviceDTO);

        if (serviceDTO.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(serviceDTO.getOwnerId())
                    .orElseThrow(() -> new NotFoundException("Owner not found: " + serviceDTO.getOwnerId()));
            pet.setOwner(owner);
        }

        Pet savedPet = petRepository.save(pet);

        if (serviceDTO.getFriendIds() != null && !serviceDTO.getFriendIds().isEmpty()) {
            List<Pet> friends = petRepository.findAllById(serviceDTO.getFriendIds());
            for (Pet friend : friends) {
                savedPet.addFriend(friend);
            }
            savedPet = petRepository.save(savedPet);
        }

        return petServiceMapper.toServiceId(savedPet);
    }

    @Transactional(readOnly = true)
    public Page<PetServiceId> getFilteredPets(String name, LocalDate birthday, Long ownerId, Long friendId, Pageable pageable) {
        Specification<Pet> spec = Specification.where(hasName(name))
                .and(hasBirthday(birthday))
                .and(hasOwnerId(ownerId))
                .and(hasFriendId(friendId));

        Page<Pet> petPage = petRepository.findAll(spec, pageable);
        List<PetServiceId> dtoList = petPage.getContent().stream()
                .map(petServiceMapper::toServiceId)
                .collect(Collectors.toList());
                
        return new PageImpl<>(dtoList, pageable, petPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PetServiceId getById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + id));

        return petServiceMapper.toServiceId(pet);
    }

    @Transactional
    public void deleteById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + id));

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

    @Transactional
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

    @Transactional
    public PetServiceId updatePet(Long id, PetServiceNoId serviceDTO) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + id));

        if (serviceDTO.getName() != null)
            pet.setName(serviceDTO.getName());

        if (serviceDTO.getBirthday() != null)
            pet.setBirthday(serviceDTO.getBirthday());

        if (serviceDTO.getBreed() != null)
            pet.setBreed(serviceDTO.getBreed());

        if (serviceDTO.getColor() != null)
            pet.setColor(Color.valueOf(serviceDTO.getColor().toUpperCase()));

        if (serviceDTO.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(serviceDTO.getOwnerId())
                    .orElseThrow(() -> new NotFoundException("Owner not found: " + serviceDTO.getOwnerId()));
            pet.setOwner(owner);
        }

        if (serviceDTO.getFriendIds() != null) {
            for (Pet friend : pet.getFriends()) {
                friend.getFriendOf().remove(pet);
            }
            for (Pet friend : pet.getFriendOf()) {
                friend.getFriends().remove(pet);
            }
            pet.getFriends().clear();
            pet.getFriendOf().clear();

            List<Pet> newFriends = petRepository.findAllById(serviceDTO.getFriendIds());
            newFriends.forEach(pet::addFriend);
        }

        Pet updatedPet = petRepository.save(pet);

        return petServiceMapper.toServiceId(updatedPet);
    }
}
