package ru.xopiumm.service.owner;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.xopiumm.dto.owner.OwnerReceived;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;

import java.time.LocalDate;
import java.util.List;

import static ru.xopiumm.service.owner.OwnerSpecifications.hasBirthday;
import static ru.xopiumm.service.owner.OwnerSpecifications.hasName;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;

    public Owner createOwner(OwnerReceived dto) {
        Owner owner = new Owner();
        owner.setName(dto.getName());
        owner.setBirthday(dto.getBirthday());

        if (dto.getPetIds() != null) {
            List<Pet> pets = petRepository.findAllById(dto.getPetIds());
            pets.forEach(owner::addPet);
        }

        return ownerRepository.save(owner);
    }

    public Page<Owner> getFilteredOwners(String name, LocalDate birthday, Pageable pageable) {
        Specification<Owner> spec = Specification.where(hasName(name))
                .and(hasBirthday(birthday));
        return ownerRepository.findAll(spec, pageable);
    }

    public Owner getById(Long id) {
        return ownerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Owner not found: " + id));
    }

    public void deleteById(Long id) {
        Owner owner = getById(id);

        for (Pet pet : owner.getPets()) {
            pet.setOwner(null);
        }

        ownerRepository.delete(owner);
    }

    public void deleteAll() {
        List<Owner> owners = ownerRepository.findAll();

        for (Owner owner : owners) {
            for (Pet pet : owner.getPets()) {
                pet.setOwner(null);
            }
        }

        ownerRepository.deleteAll();
    }

    public Owner updateOwner(Long id, OwnerReceived dto) {
        Owner owner = getById(id);

        if (dto.getName() != null)
            owner.setName(dto.getName());

        if (dto.getBirthday() != null)
            owner.setBirthday(dto.getBirthday());

        if (dto.getPetIds() != null) {
            for (Pet pet : owner.getPets()) {
                pet.setOwner(null);
            }

            owner.getPets().clear();

            List<Pet> newPets = petRepository.findAllById(dto.getPetIds());
            newPets.forEach(owner::addPet);
        }

        return ownerRepository.save(owner);
    }
}
