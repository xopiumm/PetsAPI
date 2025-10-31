package ru.xopiumm.service.dto.pet;

import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class PetServiceId {
    private Long id;
    private String name;
    private LocalDate birthday;
    private String breed;
    private String color;
    private Long ownerId;
    private Set<Long> friendIds;
}
