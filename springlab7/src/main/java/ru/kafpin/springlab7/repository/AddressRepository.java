package ru.kafpin.springlab7.repository;

import org.springframework.data.repository.CrudRepository;
import ru.kafpin.springlab7.model.Address;

public interface AddressRepository extends CrudRepository<Address, Long> {
}
