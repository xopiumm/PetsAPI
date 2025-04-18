package ru.xopiumm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.dto.pet.PetMapper;
import ru.xopiumm.dto.pet.PetReceived;
import ru.xopiumm.dto.pet.PetSent;
import ru.xopiumm.model.Pet;
import ru.xopiumm.service.pet.PetService;

import java.time.LocalDate;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;
    private final PetMapper petMapper;

    @PostMapping
    public PetSent createPet(@RequestBody PetReceived dto) {
        Pet pet = petService.createPet(dto);
        return petMapper.toDTO(pet);
    }

    @GetMapping
    public Page<PetSent> getPets(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) Long friendId,
            Pageable pageable
    ) {
        return petService.getFilteredPets(name, birthday, ownerId, friendId, pageable)
                .map(petMapper::toDTO);
    }

    @GetMapping("/{id}")
    public PetSent getPet(@PathVariable("id") Long id) {
        Pet pet = petService.getById(id);
        return petMapper.toDTO(pet);
    }

    @PutMapping("/{id}")
    public PetSent updatePet(@PathVariable("id") Long id, @RequestBody PetReceived dto) {
        Pet pet = petService.updatePet(id, dto);
        return petMapper.toDTO(pet);
    }

    @DeleteMapping("/{id}")
    public void deletePet(@PathVariable("id") Long id) {
        petService.deleteById(id);
    }

    @DeleteMapping
    public void deleteAllPets() {
        petService.deleteAll();
    }
}
