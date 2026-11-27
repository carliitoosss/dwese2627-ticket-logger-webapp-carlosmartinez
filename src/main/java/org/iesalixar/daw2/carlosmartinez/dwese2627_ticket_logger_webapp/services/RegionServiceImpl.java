package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers.RegionMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Casos de uso, reglas de negocio y mapeo a DTO; sin dependencias de la vista. */
@Service
@Transactional
public class RegionServiceImpl implements RegionService {
    private final RegionRepository regionRepository;

    public RegionServiceImpl(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegionDTO> list(Pageable pageable) {
        return regionRepository.findAll(pageable).map(RegionMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegionDTO> listAll() {
        return RegionMapper.toDTOList(regionRepository.findAll(Sort.by("name")));
    }

    @Override
    @Transactional(readOnly = true)
    public RegionUpdateDTO getForEdit(Long id) {
        return RegionMapper.toUpdateDTO(requireRegion(id));
    }

    @Override
    public void create(RegionCreateDTO dto) {
        if (regionRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }
        Region entity = RegionMapper.toEntity(dto);
        regionRepository.save(entity);
    }

    @Override
    public void update(RegionUpdateDTO dto) {
        Region entity = requireRegion(dto.getId());
        if (regionRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }
        RegionMapper.copyToExistingEntity(dto, entity);
        regionRepository.save(entity);
    }

    @Override
    public void delete(Long id) {
        requireRegion(id);
        regionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RegionDetailDTO getDetail(Long id) {
        return RegionMapper.toDetailDTO(regionRepository.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("region", "id", id)));
    }

    private Region requireRegion(Long id) {
        Region entity = id == null ? null : regionRepository.findById(id).orElse(null);
        if (entity == null) throw new ResourceNotFoundException("region", "id", id);
        return entity;
    }
}
