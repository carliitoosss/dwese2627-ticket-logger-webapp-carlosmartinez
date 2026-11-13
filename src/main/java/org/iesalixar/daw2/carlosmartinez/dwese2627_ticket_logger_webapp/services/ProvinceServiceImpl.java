package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.daos.*;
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
    private final ProvinceDAO provinceDAO;
    private final RegionDAO regionDAO;

    public ProvinceServiceImpl(ProvinceDAO provinceDAO, RegionDAO regionDAO) {
        this.provinceDAO = provinceDAO;
        this.regionDAO = regionDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProvinceDTO> list(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(Sort.Order.asc("name"));
        long total = provinceDAO.countProvinces();
        List<ProvinceDTO> content = ProvinceMapper.toDTOList(provinceDAO.listProvincesPage(
                pageable.getPageNumber(), pageable.getPageSize(), order.getProperty(), order.getDirection().name()));
        return new PageImpl<>(content, pageable, total);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceUpdateDTO getForEdit(Long id) {
        return ProvinceMapper.toUpdateDTO(requireProvince(id));
    }

    @Override
    public void create(ProvinceCreateDTO dto) {
        if (provinceDAO.existsProvinceByCode(dto.getCode())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }
        Province entity = ProvinceMapper.toEntity(dto);
        entity.setRegion(requireRegion(dto.getRegionId()));
        provinceDAO.insertProvince(entity);
    }

    @Override
    public void update(ProvinceUpdateDTO dto) {
        Province entity = requireProvince(dto.getId());
        if (provinceDAO.existsProvinceByCodeAndNotId(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("province", "code", dto.getCode());
        }
        ProvinceMapper.copyToExistingEntity(dto, entity);
        entity.setRegion(requireRegion(dto.getRegionId()));
        provinceDAO.updateProvince(entity);
    }

    @Override
    public void delete(Long id) {
        requireProvince(id);
        provinceDAO.deleteProvince(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProvinceDetailDTO getDetail(Long id) {
        return ProvinceMapper.toDetailDTO(requireProvince(id));
    }

    private Province requireProvince(Long id) {
        Province entity = id == null ? null : provinceDAO.getProvinceById(id);
        if (entity == null) throw new ResourceNotFoundException("province", "id", id);
        return entity;
    }

    private Region requireRegion(Long id) {
        Region region = id == null ? null : regionDAO.getRegionById(id);
        if (region == null) throw new ResourceNotFoundException("region", "id", id);
        return region;
    }
}
