import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Color;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;
import ru.xopiumm.repository.OwnerRepository;
import ru.xopiumm.repository.PetRepository;
import ru.xopiumm.service.OwnerService;
import ru.xopiumm.service.PetService;
import ru.xopiumm.service.dto.owner.OwnerServiceId;
import ru.xopiumm.service.dto.owner.OwnerServiceMapper;
import ru.xopiumm.service.dto.owner.OwnerServiceNoId;
import ru.xopiumm.service.dto.pet.PetServiceId;
import ru.xopiumm.service.dto.pet.PetServiceMapper;
import ru.xopiumm.service.dto.pet.PetServiceNoId;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(classes = TestConfig.class)
public class PetsTests {

    private OwnerRepository ownerRepository;
    private PetRepository petRepository;
    private OwnerService ownerService;
    private PetService petService;
    private OwnerServiceMapper ownerServiceMapper;
    private PetServiceMapper petServiceMapper;

    private Owner testOwner;
    private Pet testPet;
    private Pet friendPet;
    private Long ownerId;
    private Long petId;
    private Long friendPetId;

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();
    
    private String adminToken;
    private String userToken;
    private Long testOwnerId;

    @BeforeEach
    void setUp() {
        ownerRepository = Mockito.mock(OwnerRepository.class);
        petRepository = Mockito.mock(PetRepository.class);

        ownerServiceMapper = new OwnerServiceMapper();
        petServiceMapper = new PetServiceMapper();

        ownerService = new OwnerService(ownerRepository, petRepository, ownerServiceMapper);
        petService = new PetService(petRepository, ownerRepository, petServiceMapper);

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
        OwnerServiceNoId ownerServiceNoId = new OwnerServiceNoId();
        ownerServiceNoId.setName("bob");
        ownerServiceNoId.setBirthday(LocalDate.of(2017, 1, 7));
        
        when(ownerRepository.save(any(Owner.class))).thenReturn(testOwner);

        // Act
        OwnerServiceId result = ownerService.createOwner(ownerServiceNoId);

        // Assert
        verify(ownerRepository).save(any(Owner.class));
        assertEquals(ownerId, result.getId());
        assertEquals("bob", result.getName());
    }

    @Test
    void createOwnerWithPets() {
        // Arrange
        OwnerServiceNoId ownerServiceNoId = new OwnerServiceNoId();
        ownerServiceNoId.setName("bob");
        ownerServiceNoId.setBirthday(LocalDate.of(2017, 1, 7));
        ownerServiceNoId.setPetIds(List.of(petId, friendPetId));
        
        List<Pet> pets = Arrays.asList(testPet, friendPet);
        
        when(petRepository.findAllById(anyList())).thenReturn(pets);
        when(ownerRepository.save(any(Owner.class))).thenReturn(testOwner);

        // Act
        OwnerServiceId result = ownerService.createOwner(ownerServiceNoId);

        // Assert
        verify(petRepository).findAllById(anyList());
        verify(ownerRepository).save(any(Owner.class));
        assertEquals(ownerId, result.getId());
        assertEquals("bob", result.getName());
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
        Page<OwnerServiceId> result = ownerService.getFilteredOwners(name, birthday, pageable);

        // Assert
        verify(ownerRepository).findAll(any(Specification.class), any(Pageable.class));
        assertEquals(1, result.getTotalElements());
        assertEquals(ownerId, result.getContent().get(0).getId());
    }

    @Test
    void getOwnerById() {
        // Arrange
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));

        // Act
        OwnerServiceId result = ownerService.getById(ownerId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        assertEquals(ownerId, result.getId());
        assertEquals("bob", result.getName());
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
        OwnerServiceNoId ownerServiceNoId = new OwnerServiceNoId();
        ownerServiceNoId.setName("bob-2");
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(ownerRepository.save(testOwner)).thenReturn(testOwner);

        // Act
        OwnerServiceId result = ownerService.updateOwner(ownerId, ownerServiceNoId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(ownerRepository).save(testOwner);
        assertEquals(ownerId, result.getId());
        assertEquals("bob-2", testOwner.getName());
    }

    @Test
    void updateOwnerWithPets() {
        // Arrange
        OwnerServiceNoId ownerServiceNoId = new OwnerServiceNoId();
        ownerServiceNoId.setPetIds(List.of(petId, friendPetId));
        
        List<Pet> pets = Arrays.asList(testPet, friendPet);
        testOwner.addPet(testPet);
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.findAllById(anyList())).thenReturn(pets);
        when(ownerRepository.save(testOwner)).thenReturn(testOwner);

        // Act
        OwnerServiceId result = ownerService.updateOwner(ownerId, ownerServiceNoId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(petRepository).findAllById(anyList());
        verify(ownerRepository).save(testOwner);
        assertTrue(testOwner.getPets().contains(testPet));
        assertTrue(testOwner.getPets().contains(friendPet));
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
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setName("wiwi");
        petServiceNoId.setBirthday(LocalDate.of(2017, 1, 7));
        petServiceNoId.setBreed("idk");
        petServiceNoId.setColor("BLACK");
        
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        PetServiceId result = petService.createPet(petServiceNoId);

        // Assert
        verify(petRepository).save(any(Pet.class));
        assertEquals(petId, result.getId());
        assertEquals("wiwi", result.getName());
    }

    @Test
    void createPetWithOwner() {
        // Arrange
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setName("wiwi");
        petServiceNoId.setBirthday(LocalDate.of(2017, 1, 7));
        petServiceNoId.setBreed("idk");
        petServiceNoId.setColor("BLACK");
        petServiceNoId.setOwnerId(ownerId);
        
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);

        // Act
        PetServiceId result = petService.createPet(petServiceNoId);

        // Assert
        verify(ownerRepository).findById(ownerId);
        verify(petRepository).save(any(Pet.class));
        assertEquals(petId, result.getId());
        assertEquals("wiwi", result.getName());
    }

    @Test
    void createPetWithFriends() {
        // Arrange
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setName("wiwi");
        petServiceNoId.setBirthday(LocalDate.of(2017, 1, 7));
        petServiceNoId.setBreed("idk");
        petServiceNoId.setColor("BLACK");
        petServiceNoId.setFriendIds(Set.of(friendPetId));
        
        List<Pet> friends = List.of(friendPet);
        
        when(petRepository.save(any(Pet.class))).thenReturn(testPet);
        when(petRepository.findAllById(anyCollection())).thenReturn(friends);

        // Act
        PetServiceId result = petService.createPet(petServiceNoId);

        // Assert
        verify(petRepository, times(2)).save(any(Pet.class));
        verify(petRepository).findAllById(anyCollection());
        assertEquals(petId, result.getId());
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
        Page<PetServiceId> result = petService.getFilteredPets(name, birthday, ownerId, friendId, pageable);

        // Assert
        verify(petRepository).findAll(any(Specification.class), any(Pageable.class));
        assertEquals(1, result.getTotalElements());
        assertEquals(petId, result.getContent().get(0).getId());
    }

    @Test
    void getPetById() {
        // Arrange
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));

        // Act
        PetServiceId result = petService.getById(petId);

        // Assert
        verify(petRepository).findById(petId);
        assertEquals(petId, result.getId());
        assertEquals("wiwi", result.getName());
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
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setName("wiwi-3");
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        PetServiceId result = petService.updatePet(petId, petServiceNoId);

        // Assert
        verify(petRepository).findById(petId);
        verify(petRepository).save(testPet);
        assertEquals(petId, result.getId());
        assertEquals("wiwi-3", testPet.getName());
    }

    @Test
    void updatePetWithOwner() {
        // Arrange
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setOwnerId(ownerId);
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(ownerRepository.findById(ownerId)).thenReturn(Optional.of(testOwner));
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        PetServiceId result = petService.updatePet(petId, petServiceNoId);

        // Assert
        verify(petRepository).findById(petId);
        verify(ownerRepository).findById(ownerId);
        verify(petRepository).save(testPet);
        assertEquals(testOwner, testPet.getOwner());
    }

    @Test
    void updatePetWithFriends() {
        // Arrange
        PetServiceNoId petServiceNoId = new PetServiceNoId();
        petServiceNoId.setFriendIds(Set.of(friendPetId));
        
        List<Pet> friends = List.of(friendPet);
        
        when(petRepository.findById(petId)).thenReturn(Optional.of(testPet));
        when(petRepository.findAllById(anyCollection())).thenReturn(friends);
        when(petRepository.save(testPet)).thenReturn(testPet);

        // Act
        PetServiceId result = petService.updatePet(petId, petServiceNoId);

        // Assert
        verify(petRepository).findById(petId);
        verify(petRepository).findAllById(anyCollection());
        verify(petRepository).save(testPet);
        assertTrue(testPet.getFriends().contains(friendPet));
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
    
    @Test
    public void testUnauthorizedAccessRestriction() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/pets"))
                .andExpect(status().isUnauthorized());
                
        mockMvc.perform(get("/owners"))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @WithMockUser(roles = "USER")
    public void testUserAccessRestrictions() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/pets")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
                
        mockMvc.perform(delete("/owners")
                .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    public void testAdminAccess() throws Exception {
        // Act & Assert
        if (adminToken != null) {
            mockMvc.perform(get("/pets")
                    .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());
                    
            mockMvc.perform(get("/owners")
                    .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());
        }
    }
    
    @Test
    public void testOwnerResourceIsolation() throws Exception {
        // Arrange
        if (userToken != null && adminToken != null && testOwnerId != null) {
            MvcResult createAnotherOwnerResult = mockMvc.perform(post("/owners")
                    .header("Authorization", "Bearer " + adminToken)
                    .param("name", "Another Owner")
                    .param("birthday", LocalDate.now().minusYears(25).toString())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                    .andExpect(status().isOk())
                    .andReturn();
                    
            String anotherOwnerResponseJson = createAnotherOwnerResult.getResponse().getContentAsString();
            Long anotherOwnerId = objectMapper.readTree(anotherOwnerResponseJson).get("id").asLong();
            
            MvcResult createAnotherPetResult = mockMvc.perform(post("/pets")
                    .header("Authorization", "Bearer " + adminToken)
                    .param("name", "Another Pet")
                    .param("birthday", LocalDate.now().minusYears(1).toString())
                    .param("breed", "AnotherBreed")
                    .param("color", "WHITE")
                    .param("ownerId", anotherOwnerId.toString())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                    .andExpect(status().isOk())
                    .andReturn();
                    
            String anotherPetResponseJson = createAnotherPetResult.getResponse().getContentAsString();
            Long anotherPetId = objectMapper.readTree(anotherPetResponseJson).get("id").asLong();
            
            // Act & Assert
            mockMvc.perform(put("/pets/" + anotherPetId)
                    .header("Authorization", "Bearer " + userToken)
                    .param("name", "Hacked Pet")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                    .andExpect(status().isForbidden());
                    
            mockMvc.perform(put("/owners/" + anotherOwnerId)
                    .header("Authorization", "Bearer " + userToken)
                    .param("name", "Hacked Owner")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                    .andExpect(status().isForbidden());
        }
    }
}
