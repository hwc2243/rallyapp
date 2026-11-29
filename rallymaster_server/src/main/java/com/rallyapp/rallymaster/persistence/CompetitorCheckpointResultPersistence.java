package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorCheckpointResultPersistence;

public interface CompetitorCheckpointResultPersistence extends BaseCompetitorCheckpointResultPersistence<CompetitorCheckpointResultEntity,Long>
{
  boolean existsByOrganizationIdAndRallyEntryId(Long organizationId, Long rallyEntryId);
} 
