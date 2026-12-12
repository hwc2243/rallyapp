package com.rallyapp.rallymaster.service.base;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.entity.base.BaseCompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitionAlertRecipientPersistence;
import com.rallyapp.rallymaster.persistence.CompetitionAlertRecipientPersistence;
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

public abstract class BaseCompetitionAlertRecipientServiceImpl<D extends CompetitionAlertRecipientDTO & Multitenant, E extends CompetitionAlertRecipientEntity & Multitenant, ID>
  extends MultitenantServiceImpl
  implements BaseCompetitionAlertRecipientService<D, ID> {

  @Autowired
  private BaseCompetitionAlertRecipientPersistence<E, ID> baseCompetitionAlertRecipientPersistence;

  @Autowired
  protected CompetitionAlertRecipientPersistence competitionAlertRecipientPersistence;

  @Autowired(required = false)
  protected ServiceEventBus serviceEventBus;


    @Override
  @Transactional
  public D create (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for creating competitionAlertRecipient");
    }
    
    E entity = toEntity(dto);
    E saved = baseCompetitionAlertRecipientPersistence.save(entity);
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
      throw new ServiceException("Access denied for deleting competitionAlertRecipient with id = " + id);
    }
    
    baseCompetitionAlertRecipientPersistence.deleteById(id);
    if (deletedDto != null) {
      publishCrudEvent(CrudOperation.DELETED, deletedDto);
    }
  }
  
  @Override
  public List<D> findAll () throws ServiceException
  {
    List<E> entities = baseCompetitionAlertRecipientPersistence.findByOrganizationId(tenantDiscriminator.getOrganizationId());
    return toDtos(entities);
  }

  @Override
  public D fetchByOrganizationIdAndAlertIdAndRallyEntryId (Long alertId, Long rallyEntryId)
  {
	return toDto(baseCompetitionAlertRecipientPersistence.findFirstByOrganizationIdAndAlertIdAndRallyEntryId(tenantDiscriminator.getOrganizationId(),alertId, rallyEntryId));
  }


  @Override
  public D get (ID id) throws ServiceException
  {
    Optional<E> optional = baseCompetitionAlertRecipientPersistence.findById(id);

    if (optional.isPresent()) {
      if (!hasAccess(optional.get())) {
		throw new ServiceException("Access denied for competitionAlertRecipient with id = " + id);
	  }
	}
    return optional.isEmpty() ? null : toDto(optional.get());
  }

  
  @Override
  @Transactional
  public D update (D dto) throws ServiceException
  {
    if (!hasAccess(dto)) {
      throw new ServiceException("Access denied for updating competitionAlertRecipient with id = " + dto.getId());
    }
    E entity = toEntity(dto);
    E saved = baseCompetitionAlertRecipientPersistence.save(entity);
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
      publishEvent(new EntityCrudEvent<D>(operation, "competitionAlertRecipient", dto.getId(), dto));
    }
  }

  protected abstract E toEntity (D dto);
  protected abstract List<E> toEntities (List<D> dtos);

  protected abstract D toDto (E entity);
  protected abstract List<D> toDtos (List<E> entities);
}
