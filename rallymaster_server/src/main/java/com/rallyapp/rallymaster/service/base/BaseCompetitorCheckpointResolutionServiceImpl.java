package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorCheckpointResolutionPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResolutionPersistence;
import com.rallyapp.rallymaster.service.base.MultitenantServiceImpl;
import com.rallyapp.rallymaster.service.event.CrudOperation;
import com.rallyapp.rallymaster.service.event.EntityCrudEvent;
import com.rallyapp.rallymaster.service.event.ServiceEvent;
import com.rallyapp.rallymaster.service.event.ServiceEventBus;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseCompetitorCheckpointResolutionServiceImpl<D extends CompetitorCheckpointResolutionDTO & Multitenant, E extends CompetitorCheckpointResolutionEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitorCheckpointResolutionService<D, ID> {

  @Autowired
  private BaseCompetitorCheckpointResolutionPersistence<E, ID> baseCompetitorCheckpointResolutionPersistence;

  @Autowired
  protected CompetitorCheckpointResolutionPersistence competitorCheckpointResolutionPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitorCheckpointResolution");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitorCheckpointResolutionPersistence.save(entity);
    D savedDto = toDto(saved);
    publishCrudEvent(CrudOperation.CREATED, savedDto);
    return savedDto;
  }
  
  @Override
  @Transactional
  public void delete (ID id) throws ServiceException
  {
    D deletedDto = serviceEventBus == null ? null : get(id);
    try {
      get(id);
    } catch (ServiceException ex) {
      throw new ServiceException("Access denied for deleting competitorCheckpointResolution with id = " + id);
    }
    
    baseCompetitorCheckpointResolutionPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitorCheckpointResolutionPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndCheckpointResultId (Long checkpointResultId)
  {
	return toDto(baseCompetitorCheckpointResolutionPersistence.findFirstByOrganizationIdAndCheckpointResultId(tenantDiscriminator.getOrganizationId(),checkpointResultId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitorCheckpointResolutionPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitorCheckpointResolution with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitorCheckpointResolution with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitorCheckpointResolutionPersistence.save(entity);
    D savedDto = toDto(saved);
    publishCrudEvent(CrudOperation.UPDATED, savedDto);
    return savedDto;
  }

  protected void publishEvent (ServiceEvent event)
  {
    if (serviceEventBus != null) {
      serviceEventBus.publish(event);
    }
  }

  protected void publishCrudEvent (CrudOperation operation, D dto)
  {
    if (dto != null) {
      publishEvent(new EntityCrudEvent<D>(operation, "competitorCheckpointResolution", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
