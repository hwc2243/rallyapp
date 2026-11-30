package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
import com.rallyapp.rallymaster.persistence.base.BaseCompetitorCheckpointBackupEvidencePersistence;

public interface CompetitorCheckpointBackupEvidencePersistence extends BaseCompetitorCheckpointBackupEvidencePersistence<CompetitorCheckpointBackupEvidenceEntity,Long>
{
  CompetitorCheckpointBackupEvidenceEntity findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(
      Long organizationId, Long rallyEntryId, Long checkpointId);
} 
