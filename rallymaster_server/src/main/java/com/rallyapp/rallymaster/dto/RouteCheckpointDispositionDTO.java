package com.rallyapp.rallymaster.dto;

import com.rallyapp.rallymaster.dto.base.BaseRouteCheckpointDispositionDTO;

public class RouteCheckpointDispositionDTO extends BaseRouteCheckpointDispositionDTO
{
  private static final long serialVersionUID = 1L;

  public RouteCheckpointDispositionDTO () {
  }
  
  public RouteCheckpointDispositionDTO (Builder builder) {
    super(builder);
  }
  
  public static class Builder extends BaseRouteCheckpointDispositionDTO.Builder {
    public RouteCheckpointDispositionDTO build() {
      return new RouteCheckpointDispositionDTO(this);
    }
  }
}
