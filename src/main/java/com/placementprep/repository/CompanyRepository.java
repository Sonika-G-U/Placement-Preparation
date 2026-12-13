package com.placementprep.repository;

import com.placementprep.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByNameIgnoreCase(String name);
    List<Company> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
    List<Company> findAllByOrderByNameAsc();
}
