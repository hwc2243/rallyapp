package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorTimeAllowanceSnapshotDTO;
import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceSnapshotDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorTimeAllowanceSnapshotPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorTimeAllowanceSnapshotPersistence;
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

public abstract class BaseCompetitorTimeAllowanceSnapshotServiceImpl<D extends CompetitorTimeAllowanceSnapshotDTO & Multitenant, E extends CompetitorTimeAllowanceSnapshotEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitorTimeAllowanceSnapshotService<D, ID> {

  @Autowired
  private BaseCompetitorTimeAllowanceSnapshotPersistence<E, ID> baseCompetitorTimeAllowanceSnapshotPersistence;

  @Autowired
  protected CompetitorTimeAllowanceSnapshotPersistence competitorTimeAllowanceSnapshotPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitorTimeAllowanceSnapshot");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitorTimeAllowanceSnapshotPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitorTimeAllowanceSnapshot with id = " + id);
    }
    
    baseCompetitorTimeAllowanceSnapshotPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitorTimeAllowanceSnapshotPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndRallyEntryIdAndCheckpointId (Long rallyEntryId, Long checkpointId)
  {
	return toDto(baseCompetitorTimeAllowanceSnapshotPersistence.findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(tenantDiscriminator.getOrganizationId(),rallyEntryId, checkpointId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitorTimeAllowanceSnapshotPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitorTimeAllowanceSnapshot with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  @Override
  public List<D> findByRouteId (Long routeId)
  {
    return toDtos(baseCompetitorTimeAllowanceSnapshotPersistence.findByOrganizationIdAndRoute_Id(tenantDiscriminator.getOrganizationId(), routeId));
  }
  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitorTimeAllowanceSnapshot with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitorTimeAllowanceSnapshotPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitorTimeAllowanceSnapshot", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
