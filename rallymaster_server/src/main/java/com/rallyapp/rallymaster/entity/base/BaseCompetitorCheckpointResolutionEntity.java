package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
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
public abstract class BaseCompetitorCheckpointResolutionEntity extends AbstractBaseEntity
    implements BaseCompetitorCheckpointResolution<CompetitorCheckpointResultEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitorCheckpointResolutionDecision decision = null;
  
  @Column
  protected Long finalPoints = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitorCheckpointResolutionFinalResult finalResult = null;
  
  @Column
  protected String reason = null;
  
  @Column
  protected LocalDateTime resolvedAt = null;
  
  @Column
  protected Long resolvedByUserId = null;
  
  @Column
  protected Long organizationId = null;
  

  @OneToOne(cascade=CascadeType.ALL)
  @JoinColumn(name= "checkpointResult_id", nullable=true)
  protected CompetitorCheckpointResultEntity checkpointResult;
  
  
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
  

  public CompetitorCheckpointResolutionDecision getDecision ()
  {
    return this.decision;
  }
  
  public void setDecision (CompetitorCheckpointResolutionDecision decision)
  {
    this.decision = decision;
  }

  public Long getFinalPoints ()
  {
    return this.finalPoints;
  }
  
  public void setFinalPoints (Long finalPoints)
  {
    this.finalPoints = finalPoints;
  }
  

  public CompetitorCheckpointResolutionFinalResult getFinalResult ()
  {
    return this.finalResult;
  }
  
  public void setFinalResult (CompetitorCheckpointResolutionFinalResult finalResult)
  {
    this.finalResult = finalResult;
  }

  public String getReason ()
  {
    return this.reason;
  }
  
  public void setReason (String reason)
  {
    this.reason = reason;
  }
  

  public LocalDateTime getResolvedAt ()
  {
    return this.resolvedAt;
  }
  
  public void setResolvedAt (LocalDateTime resolvedAt)
  {
    this.resolvedAt = resolvedAt;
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
  

  public CompetitorCheckpointResultEntity getCheckpointResult ()
  {
    return this.checkpointResult;
  }
  
  public void setCheckpointResult (CompetitorCheckpointResultEntity checkpointResult)
  {
    this.checkpointResult = checkpointResult;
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
			
		BaseCompetitorCheckpointResolutionEntity other = (BaseCompetitorCheckpointResolutionEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
