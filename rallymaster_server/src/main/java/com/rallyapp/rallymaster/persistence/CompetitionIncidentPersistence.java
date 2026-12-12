package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitionIncidentEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitionIncidentPersistence;

public interface CompetitionIncidentPersistence extends BaseCompetitionIncidentPersistence<CompetitionIncidentEntity,Long>
{
	public java.util.List<CompetitionIncidentEntity> findByOrganizationIdAndRoute_Rally_Id(Long organizationId, Long rallyId);
} 
