package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionAlertDTO;

public class CompetitionAlertDTO extends BaseCompetitionAlertDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitionAlertDTO () {
  }
  
  public CompetitionAlertDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitionAlertDTO.Builder {
    public CompetitionAlertDTO build() {
      return new CompetitionAlertDTO(this);
    }
  }
}
