package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseCompetitionDeviceCredentialDTO;

public class CompetitionDeviceCredentialDTO extends BaseCompetitionDeviceCredentialDTO
{
  private static final long serialVersionUID = 1L;

  public CompetitionDeviceCredentialDTO () {
  }
  
  public CompetitionDeviceCredentialDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseCompetitionDeviceCredentialDTO.Builder {
    public CompetitionDeviceCredentialDTO build() {
      return new CompetitionDeviceCredentialDTO(this);
    }
  }
}
