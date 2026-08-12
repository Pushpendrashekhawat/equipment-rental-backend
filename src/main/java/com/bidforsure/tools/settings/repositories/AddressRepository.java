package com.bidforsure.tools.settings.repositories;

import com.bidforsure.tools.settings.models.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
}
