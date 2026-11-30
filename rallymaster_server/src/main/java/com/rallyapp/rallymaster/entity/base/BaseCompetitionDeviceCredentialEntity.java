package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitionDeviceCredential;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredential;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@MappedSuperclass
public abstract class BaseCompetitionDeviceCredentialEntity extends AbstractBaseEntity
    implements BaseCompetitionDeviceCredential<RallyEntryEntity, RouteEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String credentialId = null;
  
  @Column
  protected String secretHash = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionDeviceCredentialDeviceRole deviceRole = null;
  
  @Column
  protected LocalDateTime issuedAt = null;
  
  @Column
  protected LocalDateTime lastUsedAt = null;
  
  @Column
  protected LocalDateTime revokedAt = null;
  
  @Column
  protected Long organizationId = null;
  

  @ManyToOne
  @JoinColumn(name= "rallyEntryId", nullable=true)
  protected RallyEntryEntity rallyEntry;

  @ManyToOne
  @JoinColumn(name= "routeId", nullable=true)
  protected RouteEntity route;

  
  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
  }

  public Object getKey ()
  {
    return this.id;
  }
  

  public String getCredentialId ()
  {
    return this.credentialId;
  }
  
  public void setCredentialId (String credentialId)
  {
    this.credentialId = credentialId;
  }
  

  public String getSecretHash ()
  {
    return this.secretHash;
  }
  
  public void setSecretHash (String secretHash)
  {
    this.secretHash = secretHash;
  }
  

  public CompetitionDeviceCredentialDeviceRole getDeviceRole ()
  {
    return this.deviceRole;
  }
  
  public void setDeviceRole (CompetitionDeviceCredentialDeviceRole deviceRole)
  {
    this.deviceRole = deviceRole;
  }

  public LocalDateTime getIssuedAt ()
  {
    return this.issuedAt;
  }
  
  public void setIssuedAt (LocalDateTime issuedAt)
  {
    this.issuedAt = issuedAt;
  }
  

  public LocalDateTime getLastUsedAt ()
  {
    return this.lastUsedAt;
  }
  
  public void setLastUsedAt (LocalDateTime lastUsedAt)
  {
    this.lastUsedAt = lastUsedAt;
  }
  

  public LocalDateTime getRevokedAt ()
  {
    return this.revokedAt;
  }
  
  public void setRevokedAt (LocalDateTime revokedAt)
  {
    this.revokedAt = revokedAt;
  }
  

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
  }
  

  public RallyEntryEntity getRallyEntry ()
  {
    return this.rallyEntry;
  }
  
  public void setRallyEntry (RallyEntryEntity rallyEntry)
  {
    this.rallyEntry = rallyEntry;
  }


  public RouteEntity getRoute ()
  {
    return this.route;
  }
  
  public void setRoute (RouteEntity route)
  {
    this.route = route;
  }



    @Override
	public int hashCode() {
		return Objects.hash(this.getId());
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
			
		BaseCompetitionDeviceCredentialEntity other = (BaseCompetitionDeviceCredentialEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
