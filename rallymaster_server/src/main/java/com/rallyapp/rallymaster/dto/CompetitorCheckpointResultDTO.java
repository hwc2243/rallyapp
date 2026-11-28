package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorCheckpointResultDTO;

public class CompetitorCheckpointResultDTO extends BaseCompetitorCheckpointResultDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorCheckpointResultDTO () {
  }
  
  public CompetitorCheckpointResultDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorCheckpointResultDTO.Builder {
    public CompetitorCheckpointResultDTO build() {
      return new CompetitorCheckpointResultDTO(this);
    }
  }
}
