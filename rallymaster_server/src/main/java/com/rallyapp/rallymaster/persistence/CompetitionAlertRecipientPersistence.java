package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitionAlertRecipientPersistence;
import java.util.List;

public interface CompetitionAlertRecipientPersistence extends BaseCompetitionAlertRecipientPersistence<CompetitionAlertRecipientEntity,Long>
{
	List<CompetitionAlertRecipientEntity> findByOrganizationIdAndAlert_Id(Long organizationId, Long alertId);
} 
