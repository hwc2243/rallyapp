package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorCheckpointResultPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorCheckpointResultPersistence;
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

public abstract class BaseCompetitorCheckpointResultServiceImpl<D extends CompetitorCheckpointResultDTO & Multitenant, E extends CompetitorCheckpointResultEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitorCheckpointResultService<D, ID> {

  @Autowired
  private BaseCompetitorCheckpointResultPersistence<E, ID> baseCompetitorCheckpointResultPersistence;

  @Autowired
  protected CompetitorCheckpointResultPersistence competitorCheckpointResultPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitorCheckpointResult");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitorCheckpointResultPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitorCheckpointResult with id = " + id);
    }
    
    baseCompetitorCheckpointResultPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitorCheckpointResultPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndRallyEntryIdAndSubmissionId (Long rallyEntryId, String submissionId)
  {
	return toDto(baseCompetitorCheckpointResultPersistence.findFirstByOrganizationIdAndRallyEntryIdAndSubmissionId(tenantDiscriminator.getOrganizationId(),rallyEntryId, submissionId));
  }

  @Override
  public D fetchByOrganizationIdAndRallyEntryIdAndCheckpointId (Long rallyEntryId, Long checkpointId)
  {
	return toDto(baseCompetitorCheckpointResultPersistence.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(tenantDiscriminator.getOrganizationId(),rallyEntryId, checkpointId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitorCheckpointResultPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitorCheckpointResult with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  @Override
  public List<D> findByRouteId (Long routeId)
  {
    return toDtos(baseCompetitorCheckpointResultPersistence.findByOrganizationIdAndRoute_Id(tenantDiscriminator.getOrganizationId(), routeId));
  }
  @Override
  public List<D> findByTelemetryId (Long telemetryId)
  {
    return toDtos(baseCompetitorCheckpointResultPersistence.findByOrganizationIdAndTelemetry_Id(tenantDiscriminator.getOrganizationId(), telemetryId));
  }
  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitorCheckpointResult with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitorCheckpointResultPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitorCheckpointResult", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
