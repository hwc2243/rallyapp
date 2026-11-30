package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.Checkpoint;
import com.rallyapp.rallymaster.model.Route;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseRouteCheckpointDisposition<ROUTE, CHECKPOINT>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public RouteCheckpointDispositionDisposition getDisposition ();
  public void setDisposition (RouteCheckpointDispositionDisposition disposition);
  

  public String getReason ();
  public void setReason (String reason);
  

  public LocalDateTime getChangedAt ();
  public void setChangedAt (LocalDateTime changedAt);
  

  public Long getChangedByUserId ();
  public void setChangedByUserId (Long changedByUserId);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

  public CHECKPOINT getCheckpoint ();
  public void setCheckpoint (CHECKPOINT checkpoint);
  

}
