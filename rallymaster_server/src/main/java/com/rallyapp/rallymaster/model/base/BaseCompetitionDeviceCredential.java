package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitionDeviceCredential<RALLYENTRY, ROUTE>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getCredentialId ();
  public void setCredentialId (String credentialId);
  

  public String getSecretHash ();
  public void setSecretHash (String secretHash);
  

  public CompetitionDeviceCredentialDeviceRole getDeviceRole ();
  public void setDeviceRole (CompetitionDeviceCredentialDeviceRole deviceRole);
  

  public LocalDateTime getIssuedAt ();
  public void setIssuedAt (LocalDateTime issuedAt);
  

  public LocalDateTime getLastUsedAt ();
  public void setLastUsedAt (LocalDateTime lastUsedAt);
  

  public LocalDateTime getRevokedAt ();
  public void setRevokedAt (LocalDateTime revokedAt);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

}
