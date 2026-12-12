package com.rallyapp.rallymaster.service.base;


import com.rallyapp.rallymaster.dto.base.BaseCompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import com.rallyapp.rallymaster.service.ServiceException;
import java.time.LocalDateTime;
import java.util.List;

public interface BaseCompetitionAlertRecipientService<D extends BaseCompetitionAlertRecipientDTO, ID> extends EntityService<D, ID> {

	public D fetchByOrganizationIdAndAlertIdAndRallyEntryId (Long alertId, Long rallyEntryId);
}
