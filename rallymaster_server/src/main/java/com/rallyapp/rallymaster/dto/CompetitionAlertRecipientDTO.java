package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionAlertRecipientDTO;

public class CompetitionAlertRecipientDTO extends BaseCompetitionAlertRecipientDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitionAlertRecipientDTO () {
  }
  
  public CompetitionAlertRecipientDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitionAlertRecipientDTO.Builder {
    public CompetitionAlertRecipientDTO build() {
      return new CompetitionAlertRecipientDTO(this);
    }
  }
}
