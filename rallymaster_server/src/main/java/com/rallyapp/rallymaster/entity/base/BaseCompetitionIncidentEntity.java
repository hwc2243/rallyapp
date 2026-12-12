package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitionIncident;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionIncident;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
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
public abstract class BaseCompetitionIncidentEntity extends AbstractBaseEntity
    implements BaseCompetitionIncident<RallyEntryEntity, RouteEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String incidentId = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionIncidentIncidentType incidentType = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionIncidentStatus status = null;
  
  @Column
  protected LocalDateTime occurredAt = null;
  
  @Column
  protected String message = null;
  
  @Column
  protected Double latitude = null;
  
  @Column
  protected Double longitude = null;
  
  @Column
  protected LocalDateTime acknowledgedAt = null;
  
  @Column
  protected String acknowledgementMessage = null;
  
  @Column
  protected Long acknowledgedByUserId = null;
  
  @Column
  protected LocalDateTime competitorConfirmedAt = null;
  
  @Column
  protected LocalDateTime resolvedAt = null;
  
  @Column
  protected String resolutionMessage = null;
  
  @Column
  protected Long resolvedByUserId = null;
  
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
  

  public String getIncidentId ()
  {
    return this.incidentId;
  }
  
  public void setIncidentId (String incidentId)
  {
    this.incidentId = incidentId;
  }
  

  public CompetitionIncidentIncidentType getIncidentType ()
  {
    return this.incidentType;
  }
  
  public void setIncidentType (CompetitionIncidentIncidentType incidentType)
  {
    this.incidentType = incidentType;
  }

  public CompetitionIncidentStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitionIncidentStatus status)
  {
    this.status = status;
  }

  public LocalDateTime getOccurredAt ()
  {
    return this.occurredAt;
  }
  
  public void setOccurredAt (LocalDateTime occurredAt)
  {
    this.occurredAt = occurredAt;
  }
  

  public String getMessage ()
  {
    return this.message;
  }
  
  public void setMessage (String message)
  {
    this.message = message;
  }
  

  public Double getLatitude ()
  {
    return this.latitude;
  }
  
  public void setLatitude (Double latitude)
  {
    this.latitude = latitude;
  }
  

  public Double getLongitude ()
  {
    return this.longitude;
  }
  
  public void setLongitude (Double longitude)
  {
    this.longitude = longitude;
  }
  

  public LocalDateTime getAcknowledgedAt ()
  {
    return this.acknowledgedAt;
  }
  
  public void setAcknowledgedAt (LocalDateTime acknowledgedAt)
  {
    this.acknowledgedAt = acknowledgedAt;
  }
  

  public String getAcknowledgementMessage ()
  {
    return this.acknowledgementMessage;
  }
  
  public void setAcknowledgementMessage (String acknowledgementMessage)
  {
    this.acknowledgementMessage = acknowledgementMessage;
  }
  

  public Long getAcknowledgedByUserId ()
  {
    return this.acknowledgedByUserId;
  }
  
  public void setAcknowledgedByUserId (Long acknowledgedByUserId)
  {
    this.acknowledgedByUserId = acknowledgedByUserId;
  }
  

  public LocalDateTime getCompetitorConfirmedAt ()
  {
    return this.competitorConfirmedAt;
  }
  
  public void setCompetitorConfirmedAt (LocalDateTime competitorConfirmedAt)
  {
    this.competitorConfirmedAt = competitorConfirmedAt;
  }
  

  public LocalDateTime getResolvedAt ()
  {
    return this.resolvedAt;
  }
  
  public void setResolvedAt (LocalDateTime resolvedAt)
  {
    this.resolvedAt = resolvedAt;
  }
  

  public String getResolutionMessage ()
  {
    return this.resolutionMessage;
  }
  
  public void setResolutionMessage (String resolutionMessage)
  {
    this.resolutionMessage = resolutionMessage;
  }
  

  public Long getResolvedByUserId ()
  {
    return this.resolvedByUserId;
  }
  
  public void setResolvedByUserId (Long resolvedByUserId)
  {
    this.resolvedByUserId = resolvedByUserId;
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
			
		BaseCompetitionIncidentEntity other = (BaseCompetitionIncidentEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
