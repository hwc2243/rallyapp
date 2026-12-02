package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitorLiveLocationDTO;

public class CompetitorLiveLocationDTO extends BaseCompetitorLiveLocationDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitorLiveLocationDTO () {
  }
  
  public CompetitorLiveLocationDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitorLiveLocationDTO.Builder {
    public CompetitorLiveLocationDTO build() {
      return new CompetitorLiveLocationDTO(this);
    }
  }
}
