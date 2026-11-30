package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.Checkpoint;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitorTimeAllowanceSnapshot<RALLYENTRY, ROUTE, CHECKPOINT>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public Long getAmountMillis ();
  public void setAmountMillis (Long amountMillis);
  

  public LocalDateTime getRecordedAt ();
  public void setRecordedAt (LocalDateTime recordedAt);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

  public CHECKPOINT getCheckpoint ();
  public void setCheckpoint (CHECKPOINT checkpoint);
  

}
