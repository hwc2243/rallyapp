package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorTelemetryEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointResult;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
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
public abstract class BaseCompetitorCheckpointResultEntity extends AbstractBaseEntity
    implements BaseCompetitorCheckpointResult<RallyEntryEntity, RouteEntity, CheckpointEntity, CompetitorTelemetryEntity, CompetitorCheckpointResolutionEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected String submissionId = null;
  
  @Column
  protected LocalDateTime submittedAt = null;
  
  @Column
  protected LocalDateTime processedAt = null;
  
  @Column
  protected String clientCalculationVersion = null;
  
  @Column
  protected Long timingPlanVersion = null;
  
  @Column
  protected Long clientActualArrivalEpochMillis = null;
  
  @Column
  protected Long clientExpectedArrivalEpochMillis = null;
  
  @Column
  protected Long clientAppliedTaMillis = null;
  
  @Column
  protected Long clientVarianceMillis = null;
  
  @Column
  protected Long clientPoints = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitorCheckpointResultClientResult clientResult = null;
  
  @Column
  protected Long serverActualArrivalEpochMillis = null;
  
  @Column
  protected Long serverExpectedArrivalEpochMillis = null;
  
  @Column
  protected Long serverAppliedTaMillis = null;
  
  @Column
  protected Long serverVarianceMillis = null;
  
  @Column
  protected Long serverPoints = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitorCheckpointResultServerResult serverResult = null;
  
  @Column
  @Enumerated(EnumType.STRING)
  protected CompetitorCheckpointResultStatus status = null;
  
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

  @ManyToOne
  @JoinColumn(name= "telemetryId", nullable=true)
  protected CompetitorTelemetryEntity telemetry;

  @OneToOne(cascade=CascadeType.ALL)
  @JoinColumn(name= "resolution_id", nullable=true)
  protected CompetitorCheckpointResolutionEntity resolution;
  
  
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
  

  public LocalDateTime getSubmittedAt ()
  {
    return this.submittedAt;
  }
  
  public void setSubmittedAt (LocalDateTime submittedAt)
  {
    this.submittedAt = submittedAt;
  }
  

  public LocalDateTime getProcessedAt ()
  {
    return this.processedAt;
  }
  
  public void setProcessedAt (LocalDateTime processedAt)
  {
    this.processedAt = processedAt;
  }
  

  public String getClientCalculationVersion ()
  {
    return this.clientCalculationVersion;
  }
  
  public void setClientCalculationVersion (String clientCalculationVersion)
  {
    this.clientCalculationVersion = clientCalculationVersion;
  }
  

  public Long getTimingPlanVersion ()
  {
    return this.timingPlanVersion;
  }
  
  public void setTimingPlanVersion (Long timingPlanVersion)
  {
    this.timingPlanVersion = timingPlanVersion;
  }
  

  public Long getClientActualArrivalEpochMillis ()
  {
    return this.clientActualArrivalEpochMillis;
  }
  
  public void setClientActualArrivalEpochMillis (Long clientActualArrivalEpochMillis)
  {
    this.clientActualArrivalEpochMillis = clientActualArrivalEpochMillis;
  }
  

  public Long getClientExpectedArrivalEpochMillis ()
  {
    return this.clientExpectedArrivalEpochMillis;
  }
  
  public void setClientExpectedArrivalEpochMillis (Long clientExpectedArrivalEpochMillis)
  {
    this.clientExpectedArrivalEpochMillis = clientExpectedArrivalEpochMillis;
  }
  

  public Long getClientAppliedTaMillis ()
  {
    return this.clientAppliedTaMillis;
  }
  
  public void setClientAppliedTaMillis (Long clientAppliedTaMillis)
  {
    this.clientAppliedTaMillis = clientAppliedTaMillis;
  }
  

  public Long getClientVarianceMillis ()
  {
    return this.clientVarianceMillis;
  }
  
  public void setClientVarianceMillis (Long clientVarianceMillis)
  {
    this.clientVarianceMillis = clientVarianceMillis;
  }
  

  public Long getClientPoints ()
  {
    return this.clientPoints;
  }
  
  public void setClientPoints (Long clientPoints)
  {
    this.clientPoints = clientPoints;
  }
  

  public CompetitorCheckpointResultClientResult getClientResult ()
  {
    return this.clientResult;
  }
  
  public void setClientResult (CompetitorCheckpointResultClientResult clientResult)
  {
    this.clientResult = clientResult;
  }

  public Long getServerActualArrivalEpochMillis ()
  {
    return this.serverActualArrivalEpochMillis;
  }
  
  public void setServerActualArrivalEpochMillis (Long serverActualArrivalEpochMillis)
  {
    this.serverActualArrivalEpochMillis = serverActualArrivalEpochMillis;
  }
  

  public Long getServerExpectedArrivalEpochMillis ()
  {
    return this.serverExpectedArrivalEpochMillis;
  }
  
  public void setServerExpectedArrivalEpochMillis (Long serverExpectedArrivalEpochMillis)
  {
    this.serverExpectedArrivalEpochMillis = serverExpectedArrivalEpochMillis;
  }
  

  public Long getServerAppliedTaMillis ()
  {
    return this.serverAppliedTaMillis;
  }
  
  public void setServerAppliedTaMillis (Long serverAppliedTaMillis)
  {
    this.serverAppliedTaMillis = serverAppliedTaMillis;
  }
  

  public Long getServerVarianceMillis ()
  {
    return this.serverVarianceMillis;
  }
  
  public void setServerVarianceMillis (Long serverVarianceMillis)
  {
    this.serverVarianceMillis = serverVarianceMillis;
  }
  

  public Long getServerPoints ()
  {
    return this.serverPoints;
  }
  
  public void setServerPoints (Long serverPoints)
  {
    this.serverPoints = serverPoints;
  }
  

  public CompetitorCheckpointResultServerResult getServerResult ()
  {
    return this.serverResult;
  }
  
  public void setServerResult (CompetitorCheckpointResultServerResult serverResult)
  {
    this.serverResult = serverResult;
  }

  public CompetitorCheckpointResultStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitorCheckpointResultStatus status)
  {
    this.status = status;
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


  public CompetitorTelemetryEntity getTelemetry ()
  {
    return this.telemetry;
  }
  
  public void setTelemetry (CompetitorTelemetryEntity telemetry)
  {
    this.telemetry = telemetry;
  }


  public CompetitorCheckpointResolutionEntity getResolution ()
  {
    return this.resolution;
  }
  
  public void setResolution (CompetitorCheckpointResolutionEntity resolution)
  {
    this.resolution = resolution;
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
			
		BaseCompetitorCheckpointResultEntity other = (BaseCompetitorCheckpointResultEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
