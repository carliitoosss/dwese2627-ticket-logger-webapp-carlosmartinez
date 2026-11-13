package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.daos.*;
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
    private final RegionDAO regionDAO;

    public RegionServiceImpl(RegionDAO regionDAO) {
        this.regionDAO = regionDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegionDTO> list(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(Sort.Order.asc("name"));
        long total = regionDAO.countRegions();
        List<RegionDTO> content = RegionMapper.toDTOList(regionDAO.listRegionsPage(
                pageable.getPageNumber(), pageable.getPageSize(), order.getProperty(), order.getDirection().name()));
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegionDTO> listAll() {
        return RegionMapper.toDTOList(regionDAO.listAllRegions());
    }

    @Override
    @Transactional(readOnly = true)
    public RegionUpdateDTO getForEdit(Long id) {
        return RegionMapper.toUpdateDTO(requireRegion(id));
    }

    @Override
    public void create(RegionCreateDTO dto) {
        if (regionDAO.existsRegionByCode(dto.getCode())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }
        Region entity = RegionMapper.toEntity(dto);
        regionDAO.insertRegion(entity);
    }

    @Override
    public void update(RegionUpdateDTO dto) {
        Region entity = requireRegion(dto.getId());
        if (regionDAO.existsRegionByCodeAndNotId(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }
        RegionMapper.copyToExistingEntity(dto, entity);
        regionDAO.updateRegion(entity);
    }

    @Override
    public void delete(Long id) {
        requireRegion(id);
        regionDAO.deleteRegion(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RegionDetailDTO getDetail(Long id) {
        return RegionMapper.toDetailDTO(requireRegion(id));
    }

    private Region requireRegion(Long id) {
        Region entity = id == null ? null : regionDAO.getRegionById(id);
        if (entity == null) throw new ResourceNotFoundException("region", "id", id);
        return entity;
    }
}
