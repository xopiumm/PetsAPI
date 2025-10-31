package ru.xopiumm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;
import ru.xopiumm.service.dto.owner.OwnerServiceId;
import ru.xopiumm.service.dto.owner.OwnerServiceMapper;
import ru.xopiumm.service.dto.owner.OwnerServiceNoId;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static ru.xopiumm.service.OwnerSpecifications.hasBirthday;
import static ru.xopiumm.service.OwnerSpecifications.hasName;

@Service
@RequiredArgsConstructor
public class OwnerService {
    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;
    private final OwnerServiceMapper ownerServiceMapper;

    @Transactional
    public OwnerServiceId createOwner(OwnerServiceNoId serviceDTO) {
        Owner owner = ownerServiceMapper.toOwner(serviceDTO);

        if (serviceDTO.getPetIds() != null && !serviceDTO.getPetIds().isEmpty()) {
            List<Pet> pets = petRepository.findAllById(serviceDTO.getPetIds());
            pets.forEach(owner::addPet);
        }

        Owner savedOwner = ownerRepository.save(owner);

        return ownerServiceMapper.toServiceId(savedOwner);
    }

    @Transactional(readOnly = true)
    public Page<OwnerServiceId> getFilteredOwners(String name, LocalDate birthday, Pageable pageable) {
        Specification<Owner> spec = Specification.where(hasName(name))
                .and(hasBirthday(birthday));
                
        Page<Owner> ownerPage = ownerRepository.findAll(spec, pageable);
        List<OwnerServiceId> dtoList = ownerPage.getContent().stream()
                .map(ownerServiceMapper::toServiceId)
                .collect(Collectors.toList());
                
        return new PageImpl<>(dtoList, pageable, ownerPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public OwnerServiceId getById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Owner not found: " + id));

        return ownerServiceMapper.toServiceId(owner);
    }

    @Transactional
    public void deleteById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Owner not found: " + id));

        for (Pet pet : owner.getPets()) {
            pet.setOwner(null);
        }

        ownerRepository.delete(owner);
    }

    @Transactional
    public void deleteAll() {
        List<Owner> owners = ownerRepository.findAll();

        for (Owner owner : owners) {
            for (Pet pet : owner.getPets()) {
                pet.setOwner(null);
            }
        }

        ownerRepository.deleteAll();
    }

    @Transactional
    public OwnerServiceId updateOwner(Long id, OwnerServiceNoId serviceDTO) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Owner not found: " + id));

        if (serviceDTO.getName() != null) {
            owner.setName(serviceDTO.getName());
        }

        if (serviceDTO.getBirthday() != null) {
            owner.setBirthday(serviceDTO.getBirthday());
        }

        if (serviceDTO.getPetIds() != null) {
            for (Pet pet : owner.getPets()) {
                pet.setOwner(null);
            }
            owner.getPets().clear();

            List<Pet> newPets = petRepository.findAllById(serviceDTO.getPetIds());
            newPets.forEach(owner::addPet);
        }

        Owner updatedOwner = ownerRepository.save(owner);

        return ownerServiceMapper.toServiceId(updatedOwner);
    }
}
