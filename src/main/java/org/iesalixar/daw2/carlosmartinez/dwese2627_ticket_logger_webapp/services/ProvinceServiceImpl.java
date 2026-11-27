package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers.ProvinceMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Casos de uso, reglas de negocio y mapeo a DTO; sin dependencias de la vista. */
@Service
@Transactional
public class ProvinceServiceImpl implements ProvinceService {
    private final ProvinceRepository provinceRepository;
    private final RegionRepository regionRepository;

    public ProvinceServiceImpl(ProvinceRepository provinceRepository, RegionRepository regionRepository) {
        this.provinceRepository = provinceRepository;
        this.regionRepository = regionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProvinceDTO> list(Pageable pageable) {
        return provinceRepository.findAll(pageable).map(ProvinceMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceUpdateDTO getForEdit(Long id) {
        return ProvinceMapper.toUpdateDTO(requireProvince(id));
    }

    @Override
    public void create(ProvinceCreateDTO dto) {
        if (provinceRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }
        Province entity = ProvinceMapper.toEntity(dto);
        entity.setRegion(requireRegion(dto.getRegionId()));
        provinceRepository.save(entity);
    }

    @Override
    public void update(ProvinceUpdateDTO dto) {
        Province entity = requireProvince(dto.getId());
        if (provinceRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }
        ProvinceMapper.copyToExistingEntity(dto, entity);
        entity.setRegion(requireRegion(dto.getRegionId()));
        provinceRepository.save(entity);
    }

    @Override
    public void delete(Long id) {
        requireProvince(id);
        provinceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceDetailDTO getDetail(Long id) {
        return ProvinceMapper.toDetailDTO(requireProvince(id));
    }

    private Province requireProvince(Long id) {
        Province entity = id == null ? null : provinceRepository.findById(id).orElse(null);
        if (entity == null) throw new ResourceNotFoundException("province", "id", id);
        return entity;
    }

    private Region requireRegion(Long id) {
        Region region = id == null ? null : regionRepository.findById(id).orElse(null);
        if (region == null) throw new ResourceNotFoundException("region", "id", id);
        return region;
    }
}
