import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import ru.xopiumm.dto.owner.OwnerReceived;
import ru.xopiumm.dto.pet.PetReceived;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Color;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;
import ru.xopiumm.service.owner.OwnerService;
import ru.xopiumm.service.pet.PetService;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PetsTests {

    private OwnerRepository ownerRepository;
    private PetRepository petRepository;
    private OwnerService ownerService;
    private PetService petService;

    private Owner testOwner;
    private Pet testPet;
    private Pet friendPet;
    private Long ownerId;
    private Long petId;
    private Long friendPetId;

    @BeforeEach
    void setUp() {
        ownerRepository = Mockito.mock(OwnerRepository.class);
        petRepository = Mockito.mock(PetRepository.class);

        ownerService = new OwnerService(ownerRepository, petRepository);
        petService = new PetService(petRepository, ownerRepository);

        ownerId = 1L;
        petId = 1L;
        friendPetId = 2L;

        testOwner = new Owner("bob", LocalDate.of(2017, 1, 7));
        testOwner.setId(ownerId);

        testPet = new Pet("wiwi",
                LocalDate.of(2017, 1, 7),
                "idk",
                Color.BLACK,
                null);
        testPet.setId(petId);

        friendPet = new Pet("wiwi-2",
                LocalDate.of(2017, 1, 7),
                "idk-2",
                Color.WHITE, 
                null);
        friendPet.setId(friendPetId);
    }

    @Test
    void createOwner() {
        // Arrange
        OwnerReceived ownerDTO = new OwnerReceived();
        ownerDTO.setName("bob");
        ownerDTO.setBirthday(LocalDate.of(2017, 1, 7));
        
        when(ownerRepository.save(any(Owner.class))).thenReturn(testOwner);

        // Act
        Owner result = ownerService.createOwner(ownerDTO);

        // Assert
        verify(ownerRepository).save(any(Owner.class));
        assertEquals(testOwner, result);
    }

    @Test
    void createOwnerWithPets() {
        // Arrange
        OwnerReceived ownerDTO = new OwnerReceived();
        ownerDTO.setName("bob");
        ownerDTO.setBirthday(LocalDate.of(2017, 1, 7));
        ownerDTO.setPetIds(List.of(petId, friendPetId));
        
        List<Pet> pets = Arrays.asList(testPet, friendPet);
        
        when(petRepository.findAllById(any())).thenReturn(pets);
        when(ownerRepository.save(any(Owner.class))).thenReturn(testOwner);

        // Act
        Owner result = ownerService.createOwner(ownerDTO);

        // Assert
        verify(petRepository).findAllById(any());
        verify(ownerRepository).save(any(Owner.class));
        assertEquals(testOwner, result);
    }

    @Test
    void getFilteredOwners() {
        // Arrange
        String name = "bob";
        LocalDate birthday = LocalDate.of(2017, 1, 7);
        Pageable pageable = Mockito.mock(Pageable.class);
        Page<Owner> ownersPage = new PageImpl<>(List.of(testOwner));
        
        when(ownerRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(ownersPage);

        // Act
        Page<Owner> result = ownerService.getFilteredOwners(name, birthday, pageable);

        // Assert
        verify(ownerRepository).findAll(any(Specification.class), any(Pageable.class));
        assertEquals(1, result.getTotalElements());
        assertEquals(testOwner, result.getContent().get(0));
    }

    @Test
    void getOwnerById() {
        // Arrange
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));

        // Act
        Owner result = ownerService.getById(ownerId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        assertEquals(testOwner, result);
    }

    @Test
    void getOwnerByIdNotFound() {
        // Arrange
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> ownerService.getById(ownerId));
        verify(ownerRepository).findById(ownerId);
    }

    @Test
    void deleteOwnerById() {
        // Arrange
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        
        // Act
        ownerService.deleteById(ownerId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(ownerRepository).delete(testOwner);
    }

    @Test
    void updateOwner() {
        // Arrange
        OwnerReceived ownerDTO = new OwnerReceived();
        ownerDTO.setName("bob-2");
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(ownerRepository.save(testOwner)).thenReturn(testOwner);

        // Act
        Owner result = ownerService.updateOwner(ownerId, ownerDTO);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(ownerRepository).save(testOwner);
        assertEquals("bob-2", result.getName());
    }

    @Test
    void updateOwnerWithPets() {
        // Arrange
        OwnerReceived ownerDTO = new OwnerReceived();
        ownerDTO.setPetIds(List.of(petId, friendPetId));
        
        List<Pet> pets = Arrays.asList(testPet, friendPet);
        testOwner.addPet(testPet);
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.findAllById(any())).thenReturn(pets);
        when(ownerRepository.save(testOwner)).thenReturn(testOwner);

        // Act
        Owner result = ownerService.updateOwner(ownerId, ownerDTO);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(petRepository).findAllById(any());
        verify(ownerRepository).save(testOwner);
        assertTrue(result.getPets().contains(testPet));
        assertTrue(result.getPets().contains(friendPet));
    }

    @Test
    void deleteAllOwners() {
        // Arrange
        List<Owner> owners = List.of(testOwner);
        when(ownerRepository.findAll()).thenReturn(owners);
        
        // Act
        ownerService.deleteAll();

        // Assert
        verify(ownerRepository).findAll();
        verify(ownerRepository).deleteAll();
    }

    @Test
    void createPet() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setName("wiwi");
        petDTO.setBirthday(LocalDate.of(2017, 1, 7));
        petDTO.setBreed("idk");
        petDTO.setColor("BLACK");
        
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        Pet result = petService.createPet(petDTO);

        // Assert
        verify(petRepository, times(2)).save(any(Pet.class));
        assertEquals(testPet, result);
    }

    @Test
    void createPetWithOwner() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setName("wiwi");
        petDTO.setBirthday(LocalDate.of(2017, 1, 7));
        petDTO.setBreed("idk");
        petDTO.setColor("BLACK");
        petDTO.setOwnerId(ownerId);
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        Pet result = petService.createPet(petDTO);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(petRepository, times(2)).save(any(Pet.class));
        assertEquals(testPet, result);
    }

    @Test
    void createPetWithFriends() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setName("wiwi");
        petDTO.setBirthday(LocalDate.of(2017, 1, 7));
        petDTO.setBreed("idk");
        petDTO.setColor("BLACK");
        petDTO.setFriendIds(Set.of(friendPetId));
        
        List<Pet> friends = List.of(friendPet);
        
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);
        when(petRepository.findAllById(any())).thenReturn(friends);

        // Act
        Pet result = petService.createPet(petDTO);

        // Assert
        verify(petRepository, times(2)).save(any(Pet.class));
        verify(petRepository).findAllById(any());
        assertEquals(testPet, result);
    }

    @Test
    void getFilteredPets() {
        // Arrange
        String name = "wiwi";
        LocalDate birthday = LocalDate.of(2017, 1, 7);
        Long ownerId = 1L;
        Long friendId = 2L;
        Pageable pageable = Mockito.mock(Pageable.class);
        Page<Pet> petsPage = new PageImpl<>(List.of(testPet));
        
        when(petRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(petsPage);

        // Act
        Page<Pet> result = petService.getFilteredPets(name, birthday, ownerId, friendId, pageable);

        // Assert
        verify(petRepository).findAll(any(Specification.class), any(Pageable.class));
        assertEquals(1, result.getTotalElements());
        assertEquals(testPet, result.getContent().get(0));
    }

    @Test
    void getPetById() {
        // Arrange
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));

        // Act
        Pet result = petService.getById(petId);

        // Assert
        verify(petRepository).findById(petId);
        assertEquals(testPet, result);
    }

    @Test
    void getPetByIdNotFound() {
        // Arrange
        when(petRepository.findById(petId)).thenReturn(Optional.empty());

        // Assert
        assertThrows(NotFoundException.class, () -> petService.getById(petId));
        verify(petRepository).findById(petId);
    }

    @Test
    void deletePetById() {
        // Arrange
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        
        // Act
        petService.deleteById(petId);

        // Assert
        verify(petRepository).findById(petId);
        verify(petRepository).delete(testPet);
    }

    @Test
    void updatePet() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setName("wiwi-3");
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        Pet result = petService.updatePet(petId, petDTO);

        // Assert
        verify(petRepository).findById(petId);
        verify(petRepository).save(testPet);
        assertEquals("wiwi-3", result.getName());
    }

    @Test
    void updatePetWithOwner() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setOwnerId(ownerId);
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        Pet result = petService.updatePet(petId, petDTO);

        // Assert
        verify(petRepository).findById(petId);
        verify(ownerRepository).findById(ownerId);
        verify(petRepository).save(testPet);
        assertEquals(testOwner, result.getOwner());
    }

    @Test
    void updatePetWithFriends() {
        // Arrange
        PetReceived petDTO = new PetReceived();
        petDTO.setFriendIds(Set.of(friendPetId));
        
        List<Pet> friends = List.of(friendPet);
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(petRepository.findAllById(any())).thenReturn(friends);
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        Pet result = petService.updatePet(petId, petDTO);

        // Assert
        verify(petRepository).findById(petId);
        verify(petRepository).findAllById(any());
        verify(petRepository).save(testPet);
        assertTrue(result.getFriends().contains(friendPet));
    }

    @Test
    void deleteAllPets() {
        // Arrange
        List<Pet> pets = List.of(testPet);
        when(petRepository.findAll()).thenReturn(pets);
        
        // Act
        petService.deleteAll();

        // Assert
        verify(petRepository).findAll();
        verify(petRepository).deleteAll();
    }
}
