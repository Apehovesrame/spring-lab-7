package ru.kafpin.springlab7.controller;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kafpin.springlab7.dto.ServicemanDTO;
import ru.kafpin.springlab7.dto.ServicemanResponseDTO;
import ru.kafpin.springlab7.model.Address;
import ru.kafpin.springlab7.model.Rank;
import ru.kafpin.springlab7.model.Serviceman;
import ru.kafpin.springlab7.repository.AddressRepository;
import ru.kafpin.springlab7.repository.RankRepository;
import ru.kafpin.springlab7.repository.ServicemanRepository;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ServicemanRestController {

    private final ServicemanRepository servicemanRepository;
    private final RankRepository rankRepository;
    private final AddressRepository addressRepository;

    public ServicemanRestController(ServicemanRepository servicemanRepository,
                                    RankRepository rankRepository,
                                    AddressRepository addressRepository) {
        this.servicemanRepository = servicemanRepository;
        this.rankRepository = rankRepository;
        this.addressRepository = addressRepository;
    }

    @GetMapping("/servicemen")
    public Iterable<Serviceman> getAllServicemen(@RequestParam(value = "rank", required = false) String rank) {
        if (rank != null && !rank.isBlank()) {
            return servicemanRepository.findByRankTitleContainsIgnoreCase(rank.trim());
        }
        return servicemanRepository.findAll();
    }

    @GetMapping("/servicemen/{id}")
    public Serviceman getServiceman(@PathVariable("id") Long id) {
        return servicemanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Военнослужащий с ID " + id + " не найден"));
    }

    @PostMapping("/servicemen")
    @ResponseStatus(HttpStatus.CREATED)
    public Serviceman createServiceman(@RequestBody ServicemanDTO dto) {
        Serviceman serviceman = new Serviceman();
        applyDto(serviceman, dto);
        return servicemanRepository.save(serviceman);
    }

    @PostMapping("/servicemen/dto")
    @ResponseStatus(HttpStatus.CREATED)
    public ServicemanResponseDTO createServicemanDto(@RequestBody ServicemanDTO dto) {
        Serviceman saved = createServiceman(dto);
        ServicemanResponseDTO responseDTO = new ServicemanResponseDTO();
        responseDTO.setId(saved.getId());
        responseDTO.setSurname(saved.getSurname());
        responseDTO.setName(saved.getName());
        responseDTO.setPatronymic(saved.getPatronymic());
        responseDTO.setNationality(saved.getNationality());
        responseDTO.setBirthDate(saved.getBirthDate());
        responseDTO.setPosition(saved.getPosition());
        responseDTO.setRankTitle(saved.getRank().getTitle());
        responseDTO.setAddressId(saved.getAddress().getId());
        return responseDTO;
    }

    @PutMapping("/servicemen/{id}")
    public Serviceman updateServiceman(@PathVariable("id") Long id, @RequestBody ServicemanDTO dto) {
        Serviceman serviceman = servicemanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Военнослужащий с ID " + id + " не найден"));
        applyDto(serviceman, dto);
        return servicemanRepository.save(serviceman);
    }

    @DeleteMapping("/servicemen/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteServiceman(@PathVariable("id") Long id) {
        if (!servicemanRepository.existsById(id)) {
            throw new EntityNotFoundException("Военнослужащий с ID " + id + " не найден");
        }
        servicemanRepository.deleteById(id);
    }

    @GetMapping("/ranks")
    public Iterable<Rank> getAllRanks() {
        return rankRepository.findAll();
    }

    @GetMapping("/addresses")
    public Iterable<Address> getAllAddresses() {
        return addressRepository.findAll();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    private void applyDto(Serviceman serviceman, ServicemanDTO dto) {
        Rank rank = rankRepository.findByTitleIgnoreCase(dto.getRankTitle())
                .orElseThrow(() -> new EntityNotFoundException("Звание не найдено: " + dto.getRankTitle()));
        Address address = addressRepository.findById(dto.getAddressId())
                .orElseThrow(() -> new EntityNotFoundException("Адрес с ID " + dto.getAddressId() + " не найден"));

        serviceman.setSurname(dto.getSurname());
        serviceman.setName(dto.getName());
        serviceman.setPatronymic(dto.getPatronymic());
        serviceman.setNationality(dto.getNationality());
        serviceman.setBirthDate(dto.getBirthDate());
        serviceman.setPosition(dto.getPosition());
        serviceman.setRank(rank);
        serviceman.setAddress(address);
    }
}
