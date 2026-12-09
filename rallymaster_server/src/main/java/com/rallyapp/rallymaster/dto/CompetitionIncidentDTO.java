package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionIncidentDTO;

public class CompetitionIncidentDTO extends BaseCompetitionIncidentDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitionIncidentDTO () {
  }
  
  public CompetitionIncidentDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitionIncidentDTO.Builder {
    public CompetitionIncidentDTO build() {
      return new CompetitionIncidentDTO(this);
    }
  }
}
