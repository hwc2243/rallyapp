package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.dto.CompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.entity.CompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitionDeviceCredentialPersistence;
import com.rallyapp.rallymaster.persistence.CompetitionDeviceCredentialPersistence;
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

public abstract class BaseCompetitionDeviceCredentialServiceImpl<D extends CompetitionDeviceCredentialDTO & Multitenant, E extends CompetitionDeviceCredentialEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitionDeviceCredentialService<D, ID> {

  @Autowired
  private BaseCompetitionDeviceCredentialPersistence<E, ID> baseCompetitionDeviceCredentialPersistence;

  @Autowired
  protected CompetitionDeviceCredentialPersistence competitionDeviceCredentialPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitionDeviceCredential");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitionDeviceCredentialPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitionDeviceCredential with id = " + id);
    }
    
    baseCompetitionDeviceCredentialPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitionDeviceCredentialPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndCredentialId (String credentialId)
  {
	return toDto(baseCompetitionDeviceCredentialPersistence.findFirstByOrganizationIdAndCredentialId(tenantDiscriminator.getOrganizationId(),credentialId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitionDeviceCredentialPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitionDeviceCredential with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  @Override
  public List<D> findByRallyEntryId (Long rallyEntryId)
  {
    return toDtos(baseCompetitionDeviceCredentialPersistence.findByOrganizationIdAndRallyEntry_Id(tenantDiscriminator.getOrganizationId(), rallyEntryId));
  }
  @Override
  public List<D> findByRouteId (Long routeId)
  {
    return toDtos(baseCompetitionDeviceCredentialPersistence.findByOrganizationIdAndRoute_Id(tenantDiscriminator.getOrganizationId(), routeId));
  }
  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitionDeviceCredential with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitionDeviceCredentialPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitionDeviceCredential", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
