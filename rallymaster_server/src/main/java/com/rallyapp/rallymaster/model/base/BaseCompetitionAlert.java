package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitionAlert<ROUTE, COMPETITIONALERTRECIPIENT>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public CompetitionAlertAlertType getAlertType ();
  public void setAlertType (CompetitionAlertAlertType alertType);
  

  public CompetitionAlertStatus getStatus ();
  public void setStatus (CompetitionAlertStatus status);
  

  public String getMessage ();
  public void setMessage (String message);
  

  public LocalDateTime getCreatedAt ();
  public void setCreatedAt (LocalDateTime createdAt);
  

  public Long getCreatedByUserId ();
  public void setCreatedByUserId (Long createdByUserId);
  

  public LocalDateTime getCancelledAt ();
  public void setCancelledAt (LocalDateTime cancelledAt);
  

  public Long getCancelledByUserId ();
  public void setCancelledByUserId (Long cancelledByUserId);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

  public List<COMPETITIONALERTRECIPIENT> getRecipients ();
  public void setRecipients (List<COMPETITIONALERTRECIPIENT> recipients);


}
