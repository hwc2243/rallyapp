package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.CompetitionAlert;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import com.rallyapp.rallymaster.model.RallyEntry;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitionAlertRecipient<COMPETITIONALERT, RALLYENTRY>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public CompetitionAlertRecipientStatus getStatus ();
  public void setStatus (CompetitionAlertRecipientStatus status);
  

  public LocalDateTime getDeliveredAt ();
  public void setDeliveredAt (LocalDateTime deliveredAt);
  

  public LocalDateTime getAcknowledgedAt ();
  public void setAcknowledgedAt (LocalDateTime acknowledgedAt);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public COMPETITIONALERT getAlert ();
  public void setAlert (COMPETITIONALERT alert);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

}
