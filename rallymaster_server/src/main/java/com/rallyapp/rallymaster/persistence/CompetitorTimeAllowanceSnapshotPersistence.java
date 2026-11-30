package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorTimeAllowanceSnapshotPersistence;

public interface CompetitorTimeAllowanceSnapshotPersistence extends BaseCompetitorTimeAllowanceSnapshotPersistence<CompetitorTimeAllowanceSnapshotEntity,Long>
{
  CompetitorTimeAllowanceSnapshotEntity findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
      Long organizationId, Long rallyEntryId, Long checkpointId);
} 
