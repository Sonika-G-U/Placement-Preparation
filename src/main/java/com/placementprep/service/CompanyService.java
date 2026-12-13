package com.placementprep.service;

import com.placementprep.dto.CompanyDto;
import com.placementprep.dto.CompanyRequest;
import com.placementprep.exception.BadRequestException;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.Company;
import com.placementprep.model.InterviewExperience;
import com.placementprep.model.enums.FinalResult;
import com.placementprep.repository.CompanyRepository;
import com.placementprep.repository.InterviewExperienceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages company profiles and aggregates interview statistics per company.
 */
@Service
public class CompanyService {

    private static final String[] PALETTE = {
            "#1e3a8a", "#0f4c81", "#1d4ed8", "#0369a1", "#1e40af", "#2563eb"
    };

    private final CompanyRepository companyRepository;
    private final InterviewExperienceRepository experienceRepository;

    public CompanyService(CompanyRepository companyRepository,
                          InterviewExperienceRepository experienceRepository) {
        this.companyRepository = companyRepository;
        this.experienceRepository = experienceRepository;
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> getCompanies(String query) {
        List<Company> companies = (query != null && !query.isBlank())
                ? companyRepository.findByNameContainingIgnoreCaseOrderByNameAsc(query.trim())
                : companyRepository.findAllByOrderByNameAsc();

        List<InterviewExperience> allExperiences = experienceRepository.findAllWithDetails();
        return companies.stream()
                .map(company -> toDto(company, allExperiences))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        List<InterviewExperience> experiences = experienceRepository.searchExperiences(id, null, null, null, null);
        return toDto(company, experiences);
    }

    @Transactional
    public CompanyDto createCompany(CompanyRequest request) {
        String trimmedName = request.getName().trim();
        if (companyRepository.findByNameIgnoreCase(trimmedName).isPresent()) {
            throw new BadRequestException("A company with the name '" + trimmedName + "' already exists.");
        }

        Company company = new Company();
        applyRequest(company, request);
        Company saved = companyRepository.save(company);
        return toDto(saved, List.of());
    }

    @Transactional
    public CompanyDto updateCompany(Long id, CompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        String trimmedName = request.getName().trim();
        companyRepository.findByNameIgnoreCase(trimmedName).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Another company with the name '" + trimmedName + "' already exists.");
            }
        });

        applyRequest(company, request);
        Company updated = companyRepository.save(company);
        List<InterviewExperience> experiences = experienceRepository.searchExperiences(id, null, null, null, null);
        return toDto(updated, experiences);
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        companyRepository.delete(company);
    }

    @Transactional
    public Company findOrCreateByName(String companyName) {
        String cleanName = companyName.trim();
        return companyRepository.findByNameIgnoreCase(cleanName)
                .orElseGet(() -> {
                    Company newCompany = new Company();
                    newCompany.setName(cleanName);
                    newCompany.setIndustry("Technology & Services");
                    newCompany.setLogoColor(PALETTE[Math.abs(cleanName.hashCode()) % PALETTE.length]);
                    return companyRepository.save(newCompany);
                });
    }

    private void applyRequest(Company company, CompanyRequest request) {
        company.setName(request.getName().trim());
        company.setIndustry(trimOrNull(request.getIndustry()));
        company.setWebsite(trimOrNull(request.getWebsite()));
        company.setHeadquarters(trimOrNull(request.getHeadquarters()));
        company.setDescription(trimOrNull(request.getDescription()));
        if (request.getLogoColor() != null && !request.getLogoColor().isBlank()) {
            company.setLogoColor(request.getLogoColor().trim());
        } else if (company.getLogoColor() == null) {
            company.setLogoColor(PALETTE[Math.abs(company.getName().hashCode()) % PALETTE.length]);
        }
    }

    public CompanyDto toDto(Company company, List<InterviewExperience> experiencesPool) {
        List<InterviewExperience> companyExps = experiencesPool.stream()
                .filter(e -> e.getCompany().getId().equals(company.getId()))
                .toList();

        CompanyDto dto = new CompanyDto();
        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setIndustry(company.getIndustry());
        dto.setWebsite(company.getWebsite());
        dto.setHeadquarters(company.getHeadquarters());
        dto.setDescription(company.getDescription());
        dto.setLogoColor(company.getLogoColor());
        dto.setExperienceCount(companyExps.size());
        dto.setSelectedCount(companyExps.stream()
                .filter(e -> e.getFinalResult() == FinalResult.SELECTED)
                .count());
        dto.setCreatedAt(company.getCreatedAt());
        return dto;
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
