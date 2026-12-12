package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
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
public abstract class BaseCompetitionAlertRecipientEntity extends AbstractBaseEntity
    implements BaseCompetitionAlertRecipient<CompetitionAlertEntity, RallyEntryEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitionAlertRecipientStatus status = null;
  
  @Column
  protected LocalDateTime deliveredAt = null;
  
  @Column
  protected LocalDateTime acknowledgedAt = null;
  
  @Column
  protected Long organizationId = null;
  

  @ManyToOne
  @JoinColumn(name= "alertId", nullable=true)
  protected CompetitionAlertEntity alert;

  @ManyToOne
  @JoinColumn(name= "rallyEntryId", nullable=true)
  protected RallyEntryEntity rallyEntry;

  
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
  

  public CompetitionAlertRecipientStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitionAlertRecipientStatus status)
  {
    this.status = status;
  }

  public LocalDateTime getDeliveredAt ()
  {
    return this.deliveredAt;
  }
  
  public void setDeliveredAt (LocalDateTime deliveredAt)
  {
    this.deliveredAt = deliveredAt;
  }
  

  public LocalDateTime getAcknowledgedAt ()
  {
    return this.acknowledgedAt;
  }
  
  public void setAcknowledgedAt (LocalDateTime acknowledgedAt)
  {
    this.acknowledgedAt = acknowledgedAt;
  }
  

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
  }
  

  public CompetitionAlertEntity getAlert ()
  {
    return this.alert;
  }
  
  public void setAlert (CompetitionAlertEntity alert)
  {
    this.alert = alert;
  }


  public RallyEntryEntity getRallyEntry ()
  {
    return this.rallyEntry;
  }
  
  public void setRallyEntry (RallyEntryEntity rallyEntry)
  {
    this.rallyEntry = rallyEntry;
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
			
		BaseCompetitionAlertRecipientEntity other = (BaseCompetitionAlertRecipientEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
