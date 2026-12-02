package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitorLiveLocation<RALLYENTRY, ROUTE>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public LocalDateTime getRecordedAt ();
  public void setRecordedAt (LocalDateTime recordedAt);
  

  public Double getLatitude ();
  public void setLatitude (Double latitude);
  

  public Double getLongitude ();
  public void setLongitude (Double longitude);
  

  public Double getHeading ();
  public void setHeading (Double heading);
  

  public Double getSpeed ();
  public void setSpeed (Double speed);
  

  public Double getAccuracy ();
  public void setAccuracy (Double accuracy);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

}
