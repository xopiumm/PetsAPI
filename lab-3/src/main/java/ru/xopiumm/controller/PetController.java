package ru.xopiumm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.controller.dto.pet.PetReceived;
import ru.xopiumm.controller.dto.pet.PetSent;
import ru.xopiumm.service.PetService;
import ru.xopiumm.service.dto.pet.PetServiceMapper;
import ru.xopiumm.service.dto.pet.PetServiceNoId;

import java.time.LocalDate;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;
    private final PetServiceMapper petServiceMapper;

    @PostMapping
    public PetSent createPet(@RequestBody PetReceived dto) {
        PetServiceNoId serviceDTO = petServiceMapper.fromReceived(dto);

        return petServiceMapper.toPetSent(petService.createPet(serviceDTO));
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
                .map(petServiceMapper::toPetSent);
    }

    @GetMapping("/{id}")
    public PetSent getPet(@PathVariable("id") Long id) {
        return petServiceMapper.toPetSent(petService.getById(id));
    }

    @PutMapping("/{id}")
    public PetSent updatePet(@PathVariable("id") Long id, @RequestBody PetReceived dto) {
        PetServiceNoId serviceDTO = petServiceMapper.fromReceived(dto);

        return petServiceMapper.toPetSent(petService.updatePet(id, serviceDTO));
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
