package UberBackend.UberProject_AuthService.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import UberBackend.UberProject_EntityService.models.Driver;

public interface DriverRepository extends JpaRepository<Driver, Long>  {

	Optional<Driver> findByAadharCard(String aadharCard);
 }
