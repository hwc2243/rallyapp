package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitorTimeAllowance;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorTimeAllowance;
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
public abstract class BaseCompetitorTimeAllowanceEntity extends AbstractBaseEntity
    implements BaseCompetitorTimeAllowance<RallyEntryEntity, RouteEntity, CheckpointEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String submissionId = null;
  
  @Column
  protected LocalDateTime recordedAt = null;
  
  @Column
  protected Long amountMillis = null;
  
  @Column
  protected Long organizationId = null;
  

  @ManyToOne
  @JoinColumn(name= "rallyEntryId", nullable=true)
  protected RallyEntryEntity rallyEntry;

  @ManyToOne
  @JoinColumn(name= "routeId", nullable=true)
  protected RouteEntity route;

  @ManyToOne
  @JoinColumn(name= "checkpointId", nullable=true)
  protected CheckpointEntity checkpoint;

  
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
  

  public String getSubmissionId ()
  {
    return this.submissionId;
  }
  
  public void setSubmissionId (String submissionId)
  {
    this.submissionId = submissionId;
  }
  

  public LocalDateTime getRecordedAt ()
  {
    return this.recordedAt;
  }
  
  public void setRecordedAt (LocalDateTime recordedAt)
  {
    this.recordedAt = recordedAt;
  }
  

  public Long getAmountMillis ()
  {
    return this.amountMillis;
  }
  
  public void setAmountMillis (Long amountMillis)
  {
    this.amountMillis = amountMillis;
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


  public CheckpointEntity getCheckpoint ()
  {
    return this.checkpoint;
  }
  
  public void setCheckpoint (CheckpointEntity checkpoint)
  {
    this.checkpoint = checkpoint;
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
			
		BaseCompetitorTimeAllowanceEntity other = (BaseCompetitorTimeAllowanceEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
