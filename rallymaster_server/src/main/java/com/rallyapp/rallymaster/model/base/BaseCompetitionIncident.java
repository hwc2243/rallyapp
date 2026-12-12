package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitionIncident<RALLYENTRY, ROUTE>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getIncidentId ();
  public void setIncidentId (String incidentId);
  

  public CompetitionIncidentIncidentType getIncidentType ();
  public void setIncidentType (CompetitionIncidentIncidentType incidentType);
  

  public CompetitionIncidentStatus getStatus ();
  public void setStatus (CompetitionIncidentStatus status);
  

  public LocalDateTime getOccurredAt ();
  public void setOccurredAt (LocalDateTime occurredAt);
  

  public String getMessage ();
  public void setMessage (String message);
  

  public Double getLatitude ();
  public void setLatitude (Double latitude);
  

  public Double getLongitude ();
  public void setLongitude (Double longitude);
  

  public LocalDateTime getAcknowledgedAt ();
  public void setAcknowledgedAt (LocalDateTime acknowledgedAt);
  

  public String getAcknowledgementMessage ();
  public void setAcknowledgementMessage (String acknowledgementMessage);
  

  public Long getAcknowledgedByUserId ();
  public void setAcknowledgedByUserId (Long acknowledgedByUserId);
  

  public LocalDateTime getCompetitorConfirmedAt ();
  public void setCompetitorConfirmedAt (LocalDateTime competitorConfirmedAt);
  

  public LocalDateTime getResolvedAt ();
  public void setResolvedAt (LocalDateTime resolvedAt);
  

  public String getResolutionMessage ();
  public void setResolutionMessage (String resolutionMessage);
  

  public Long getResolvedByUserId ();
  public void setResolvedByUserId (Long resolvedByUserId);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

}
