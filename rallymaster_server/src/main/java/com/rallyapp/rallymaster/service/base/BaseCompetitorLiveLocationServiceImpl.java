package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorLiveLocationDTO;
import com.rallyapp.rallymaster.dto.CompetitorLiveLocationDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorLiveLocationPersistence;
import com.rallyapp.rallymaster.persistence.CompetitorLiveLocationPersistence;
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

public abstract class BaseCompetitorLiveLocationServiceImpl<D extends CompetitorLiveLocationDTO & Multitenant, E extends CompetitorLiveLocationEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitorLiveLocationService<D, ID> {

  @Autowired
  private BaseCompetitorLiveLocationPersistence<E, ID> baseCompetitorLiveLocationPersistence;

  @Autowired
  protected CompetitorLiveLocationPersistence competitorLiveLocationPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitorLiveLocation");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitorLiveLocationPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitorLiveLocation with id = " + id);
    }
    
    baseCompetitorLiveLocationPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitorLiveLocationPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndRallyEntryIdAndRouteId (Long rallyEntryId, Long routeId)
  {
	return toDto(baseCompetitorLiveLocationPersistence.findFirstByOrganizationIdAndRallyEntryIdAndRouteId(tenantDiscriminator.getOrganizationId(),rallyEntryId, routeId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitorLiveLocationPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitorLiveLocation with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitorLiveLocation with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitorLiveLocationPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitorLiveLocation", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
