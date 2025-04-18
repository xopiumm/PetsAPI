package ru.xopiumm.dto.owner;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OwnerSent {
    private Long id;
    private String name;
    private LocalDate birthday;
    private List<Long> petIds;
}
