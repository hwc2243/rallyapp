package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResolutionDTO;

public class CompetitorCheckpointResolutionDTO extends BaseCompetitorCheckpointResolutionDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorCheckpointResolutionDTO () {
  }
  
  public CompetitorCheckpointResolutionDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorCheckpointResolutionDTO.Builder {
    public CompetitorCheckpointResolutionDTO build() {
      return new CompetitorCheckpointResolutionDTO(this);
    }
  }
}
