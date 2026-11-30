package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorTimeAllowanceSnapshotDTO;

public class CompetitorTimeAllowanceSnapshotDTO extends BaseCompetitorTimeAllowanceSnapshotDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorTimeAllowanceSnapshotDTO () {
  }
  
  public CompetitorTimeAllowanceSnapshotDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorTimeAllowanceSnapshotDTO.Builder {
    public CompetitorTimeAllowanceSnapshotDTO build() {
      return new CompetitorTimeAllowanceSnapshotDTO(this);
    }
  }
}
