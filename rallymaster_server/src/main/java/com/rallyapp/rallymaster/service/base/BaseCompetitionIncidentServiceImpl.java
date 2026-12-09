package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionIncidentDTO;
import com.rallyapp.rallymaster.dto.CompetitionIncidentDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitionIncidentEntity;
import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitionIncidentPersistence;
import com.rallyapp.rallymaster.persistence.CompetitionIncidentPersistence;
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

public abstract class BaseCompetitionIncidentServiceImpl<D extends CompetitionIncidentDTO & Multitenant, E extends CompetitionIncidentEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitionIncidentService<D, ID> {

  @Autowired
  private BaseCompetitionIncidentPersistence<E, ID> baseCompetitionIncidentPersistence;

  @Autowired
  protected CompetitionIncidentPersistence competitionIncidentPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitionIncident");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitionIncidentPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitionIncident with id = " + id);
    }
    
    baseCompetitionIncidentPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitionIncidentPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndRallyEntryIdAndIncidentId (Long rallyEntryId, String incidentId)
  {
	return toDto(baseCompetitionIncidentPersistence.findFirstByOrganizationIdAndRallyEntryIdAndIncidentId(tenantDiscriminator.getOrganizationId(),rallyEntryId, incidentId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitionIncidentPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitionIncident with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  @Override
  public List<D> findByRouteId (Long routeId)
  {
    return toDtos(baseCompetitionIncidentPersistence.findByOrganizationIdAndRoute_Id(tenantDiscriminator.getOrganizationId(), routeId));
  }
  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitionIncident with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitionIncidentPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitionIncident", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
