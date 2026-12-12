package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitionAlert;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionAlert;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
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
public abstract class BaseCompetitionAlertEntity extends AbstractBaseEntity
    implements BaseCompetitionAlert<RouteEntity, CompetitionAlertRecipientEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionAlertAlertType alertType = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionAlertStatus status = null;
  
  @Column
  protected String message = null;
  
  @Column
  protected LocalDateTime createdAt = null;
  
  @Column
  protected Long createdByUserId = null;
  
  @Column
  protected LocalDateTime cancelledAt = null;
  
  @Column
  protected Long cancelledByUserId = null;
  
  @Column
  protected Long organizationId = null;
  

  @ManyToOne
  @JoinColumn(name= "routeId", nullable=true)
  protected RouteEntity route;

  @OneToMany(mappedBy = "alert", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
  protected List<CompetitionAlertRecipientEntity> recipients;
  
  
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
  

  public CompetitionAlertAlertType getAlertType ()
  {
    return this.alertType;
  }
  
  public void setAlertType (CompetitionAlertAlertType alertType)
  {
    this.alertType = alertType;
  }

  public CompetitionAlertStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitionAlertStatus status)
  {
    this.status = status;
  }

  public String getMessage ()
  {
    return this.message;
  }
  
  public void setMessage (String message)
  {
    this.message = message;
  }
  

  public LocalDateTime getCreatedAt ()
  {
    return this.createdAt;
  }
  
  public void setCreatedAt (LocalDateTime createdAt)
  {
    this.createdAt = createdAt;
  }
  

  public Long getCreatedByUserId ()
  {
    return this.createdByUserId;
  }
  
  public void setCreatedByUserId (Long createdByUserId)
  {
    this.createdByUserId = createdByUserId;
  }
  

  public LocalDateTime getCancelledAt ()
  {
    return this.cancelledAt;
  }
  
  public void setCancelledAt (LocalDateTime cancelledAt)
  {
    this.cancelledAt = cancelledAt;
  }
  

  public Long getCancelledByUserId ()
  {
    return this.cancelledByUserId;
  }
  
  public void setCancelledByUserId (Long cancelledByUserId)
  {
    this.cancelledByUserId = cancelledByUserId;
  }
  

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
  }
  

  public RouteEntity getRoute ()
  {
    return this.route;
  }
  
  public void setRoute (RouteEntity route)
  {
    this.route = route;
  }


  public List<CompetitionAlertRecipientEntity> getRecipients ()
  {
    return this.recipients;
  }
  
  public void setRecipients (List<CompetitionAlertRecipientEntity> recipients)
  {
    this.recipients = recipients;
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
			
		BaseCompetitionAlertEntity other = (BaseCompetitionAlertEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
