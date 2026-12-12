package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface BaseCompetitionAlertService<D extends BaseCompetitionAlertDTO, ID> extends EntityService<D, ID> {
	public List<D> findByRouteId (Long routeId);
	public Collection<CompetitionAlertRecipientDTO> getRecipients (ID id) throws ServiceException;
}
