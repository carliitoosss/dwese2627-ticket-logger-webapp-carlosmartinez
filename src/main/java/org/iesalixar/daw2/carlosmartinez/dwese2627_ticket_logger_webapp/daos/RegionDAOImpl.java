package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.daos;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Region;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;

import java.sql.SQLException;
import java.util.List;

@Repository
@Transactional
public class RegionDAOImpl implements RegionDAO {

    // Logger para registrar eventos de la aplicación.
    private static final Logger logger =LoggerFactory.getLogger(RegionDAOImpl.class);
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Obtiene todas las regiones de la base de datos.
     *
     * @return Lista de regiones.
     */
    @Override
    public List<Region> listAllRegions() {

        logger.info("Listing all regions from the database.");
        String hql = "SELECT r FROM Region r";
        List<Region> regions = entityManager.createQuery(hql, Region.class).getResultList();
        logger.info("Retrieved {} regions from the database.", regions.size());
        return regions;
    }
    /**
     * Lista una página de regiones.
     *
     * @param page página actual (0-based)
     * @param size número de elementos por página
     * @param sortField campo por el que se ordenan los resultados (id, code, name).
     * @param sortDir dirección de ordenación ("asc" o "desc").
     * @return lista de regiones para esa página
     */
    public List<Region> listRegionsPage(
            int page, int size, String sortField, String sortDir) {

        logger.info(
                "Listing regions page={}, size={}, sortField={}, sortDir={} from the database.",
                page, size, sortField, sortDir);

        int offset = page * size;

        // 1. Construcción de Criteria
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Region> cq = cb.createQuery(Region.class);
        Root<Region> root = cq.from(Region.class);

        // 2. Determinar el campo de ordenación permitido (whitelist)
        Path<?> sortPath;
        switch (sortField) {
            case "id" -> sortPath = root.get("id");
            case "code" -> sortPath = root.get("code");
            case "name" -> sortPath = root.get("name");
            default -> {
                logger.warn(
                        "Unknown sortField '{}', defaulting to 'name'.",
                        sortField);
                sortPath = root.get("name");
            }
        }

        // 3. Dirección de ordenación
        boolean descending = "desc".equalsIgnoreCase(sortDir);
        // cb.desc y cb.asc son funciones predefinidas de criteria para las ordenaciones
        Order order = descending ? cb.desc(sortPath) : cb.asc(sortPath);

        // 4. Aplicar ordenación a la query
        cq.select(root).orderBy(order);

        // 5. Crear TypedQuery, aplicar paginación y ejecutar
        return entityManager.createQuery(cq)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }
    /**
     * Devuelve el número total de regiones.
     */
    public long countRegions() {
        String hql = "SELECT COUNT(r) FROM Region r";
        Long total = entityManager.createQuery(hql, Long.class).getSingleResult();
        return (total != null) ? total : 0L;
    }

    /**
     * Inserta una nueva región en la base de datos.
     *
     * @param region Región que queremos insertar.
     */
    @Override
    public void insertRegion(Region region) {

        logger.info("Inserting region with code {} and name{}", region.getCode(), region.getName());
        entityManager.persist(region);
        logger.info("Inserted region sucessful");
    }

    /**
     * Actualiza una región existente.
     *
     * @param region Región con los nuevos datos.
     */
    @Override
    public void updateRegion(Region region) {

        logger.info("Updating region with ID {}", region.getId());
        entityManager.merge(region);
        logger.info("Updated region with ID: {}", region.getId());
    }

    /**
     * Elimina una región de la base de datos.
     *
     * @param id Identificador de la región que queremos eliminar.
     */
    @Override
    public void deleteRegion(Long id) {

        logger.info("Deleting region with ID {}", id);
        Region region=entityManager.find(Region.class,id);
        if(region!=null){
            entityManager.remove(region);
            logger.info("Deleted region with id: {}",id);
        }else{
            logger.info("Region with id:{} not found", id);
        }

    }

    /**
     * Recupera una región mediante su identificador.
     *
     * @param id Identificador de la región.
     * @return Región encontrada o null si no existe.
     */
    @Override
    public Region getRegionById(Long id) {

        logger.info("Retrieving region by ID: {}", id);
        Region region=entityManager.find(Region.class,id);
        if(region!=null){
            logger.info("Region retrieved:{} - {}", region.getCode(),region.getName());
        }else{
            logger.warn("No region found with ID {}", id);
        }
        return region;
    }

    /**
     * Comprueba si existe una región con un código determinado.
     *
     * @param code Código que queremos comprobar.
     * @return true si existe, false en caso contrario.
     */
    @Override
    public boolean existsRegionByCode(String code) {

        String hql = "SELECT COUNT(r) FROM Region r WHERE UPPER(r.code) = :code";
        Long count=entityManager.createQuery(hql, Long.class)
                .setParameter("code",code.toUpperCase())
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Region with code {} exists: {}", code, exists);
        return exists;
    }

    /**
     * Comprueba si otra región utiliza el código indicado.
     *
     * @param code Código que queremos comprobar.
     * @param id ID de la región que estamos editando.
     * @return true si el código pertenece a otra región.
     */
    @Override
    public boolean existsRegionByCodeAndNotId(String code, Long id) {

        logger.info("Checking if region with code {} exists excluding ID {}", code, id);

        String hql = "SELECT COUNT(r) FROM Region r WHERE UPPER(r.code) = :code AND r.id != :id";
        Long count=entityManager.createQuery(hql, Long.class)
                .setParameter("code",code.toUpperCase())
                .setParameter("id",id)
                .getSingleResult();
        boolean exists = count != null && count > 0;
        logger.info("Region with code: {} exists excluding id {}: {}", code, id,exists);
        return exists;
    }
}