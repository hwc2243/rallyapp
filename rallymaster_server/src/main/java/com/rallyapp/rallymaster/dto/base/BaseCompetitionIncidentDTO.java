package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CompetitionIncidentDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitionIncident;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitionIncidentDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String incidentId = null;
  
  protected CompetitionIncidentIncidentType incidentType = null;
  
  protected CompetitionIncidentStatus status = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime occurredAt = null;
  
  protected String message = null;
  
  protected Double latitude = null;
  
  protected Double longitude = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime acknowledgedAt = null;
  
  protected String acknowledgementMessage = null;
  
  protected Long acknowledgedByUserId = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime competitorConfirmedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime resolvedAt = null;
  
  protected String resolutionMessage = null;
  
  protected Long resolvedByUserId = null;
  
  protected Long organizationId = null;
  



  protected BaseCompetitionIncidentDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitionIncidentDTO (Builder builder)
  {
    this.id = builder.id;
    this.incidentId = builder.incidentId;
    this.incidentType = builder.incidentType;
    this.status = builder.status;
    this.occurredAt = builder.occurredAt;
    this.message = builder.message;
    this.latitude = builder.latitude;
    this.longitude = builder.longitude;
    this.acknowledgedAt = builder.acknowledgedAt;
    this.acknowledgementMessage = builder.acknowledgementMessage;
    this.acknowledgedByUserId = builder.acknowledgedByUserId;
    this.competitorConfirmedAt = builder.competitorConfirmedAt;
    this.resolvedAt = builder.resolvedAt;
    this.resolutionMessage = builder.resolutionMessage;
    this.resolvedByUserId = builder.resolvedByUserId;
    this.organizationId = builder.organizationId;
  }

  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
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
  




    @Override
	public int hashCode() {
		return Objects.hash(id);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
			
		BaseCompetitionIncidentDTO other = (BaseCompetitionIncidentDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String incidentId = null;
  
  private CompetitionIncidentIncidentType incidentType = null;
  
  private CompetitionIncidentStatus status = null;
  
  private LocalDateTime occurredAt = null;
  
  private String message = null;
  
  private Double latitude = null;
  
  private Double longitude = null;
  
  private LocalDateTime acknowledgedAt = null;
  
  private String acknowledgementMessage = null;
  
  private Long acknowledgedByUserId = null;
  
  private LocalDateTime competitorConfirmedAt = null;
  
  private LocalDateTime resolvedAt = null;
  
  private String resolutionMessage = null;
  
  private Long resolvedByUserId = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder incidentId(String incidentId) {
      this.incidentId = incidentId;
      return this;
    }

    public Builder incidentType(CompetitionIncidentIncidentType incidentType) {
      this.incidentType = incidentType;
      return this;
    }

    public Builder status(CompetitionIncidentStatus status) {
      this.status = status;
      return this;
    }

    public Builder occurredAt(LocalDateTime occurredAt) {
      this.occurredAt = occurredAt;
      return this;
    }

    public Builder message(String message) {
      this.message = message;
      return this;
    }

    public Builder latitude(Double latitude) {
      this.latitude = latitude;
      return this;
    }

    public Builder longitude(Double longitude) {
      this.longitude = longitude;
      return this;
    }

    public Builder acknowledgedAt(LocalDateTime acknowledgedAt) {
      this.acknowledgedAt = acknowledgedAt;
      return this;
    }

    public Builder acknowledgementMessage(String acknowledgementMessage) {
      this.acknowledgementMessage = acknowledgementMessage;
      return this;
    }

    public Builder acknowledgedByUserId(Long acknowledgedByUserId) {
      this.acknowledgedByUserId = acknowledgedByUserId;
      return this;
    }

    public Builder competitorConfirmedAt(LocalDateTime competitorConfirmedAt) {
      this.competitorConfirmedAt = competitorConfirmedAt;
      return this;
    }

    public Builder resolvedAt(LocalDateTime resolvedAt) {
      this.resolvedAt = resolvedAt;
      return this;
    }

    public Builder resolutionMessage(String resolutionMessage) {
      this.resolutionMessage = resolutionMessage;
      return this;
    }

    public Builder resolvedByUserId(Long resolvedByUserId) {
      this.resolvedByUserId = resolvedByUserId;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitionIncidentDTO build();
  }
}
