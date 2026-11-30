package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseRouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.dto.RouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.entity.base.BaseRouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import com.rallyapp.rallymaster.persistence.base.BaseRouteCheckpointDispositionPersistence;
import com.rallyapp.rallymaster.persistence.RouteCheckpointDispositionPersistence;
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

public abstract class BaseRouteCheckpointDispositionServiceImpl<D extends RouteCheckpointDispositionDTO & Multitenant, E extends RouteCheckpointDispositionEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseRouteCheckpointDispositionService<D, ID> {

  @Autowired
  private BaseRouteCheckpointDispositionPersistence<E, ID> baseRouteCheckpointDispositionPersistence;

  @Autowired
  protected RouteCheckpointDispositionPersistence routeCheckpointDispositionPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating routeCheckpointDisposition");
    }
    
    E entity = toEntity(dto);
    E saved = baseRouteCheckpointDispositionPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting routeCheckpointDisposition with id = " + id);
    }
    
    baseRouteCheckpointDispositionPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseRouteCheckpointDispositionPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndRouteIdAndCheckpointId (Long routeId, Long checkpointId)
  {
	return toDto(baseRouteCheckpointDispositionPersistence.findFirstByOrganizationIdAndRouteIdAndCheckpointId(tenantDiscriminator.getOrganizationId(),routeId, checkpointId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseRouteCheckpointDispositionPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for routeCheckpointDisposition with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating routeCheckpointDisposition with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseRouteCheckpointDispositionPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "routeCheckpointDisposition", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
