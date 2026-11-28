package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorTimeAllowanceDTO;

public class CompetitorTimeAllowanceDTO extends BaseCompetitorTimeAllowanceDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorTimeAllowanceDTO () {
  }
  
  public CompetitorTimeAllowanceDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorTimeAllowanceDTO.Builder {
    public CompetitorTimeAllowanceDTO build() {
      return new CompetitorTimeAllowanceDTO(this);
    }
  }
}
