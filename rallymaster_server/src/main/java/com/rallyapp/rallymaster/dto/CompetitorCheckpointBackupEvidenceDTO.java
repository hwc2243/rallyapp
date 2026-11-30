package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointBackupEvidenceDTO;

public class CompetitorCheckpointBackupEvidenceDTO extends BaseCompetitorCheckpointBackupEvidenceDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorCheckpointBackupEvidenceDTO () {
  }
  
  public CompetitorCheckpointBackupEvidenceDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorCheckpointBackupEvidenceDTO.Builder {
    public CompetitorCheckpointBackupEvidenceDTO build() {
      return new CompetitorCheckpointBackupEvidenceDTO(this);
    }
  }
}
