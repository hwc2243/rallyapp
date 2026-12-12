package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitionAlert;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitionAlertDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected CompetitionAlertAlertType alertType = null;
  
  protected CompetitionAlertStatus status = null;
  
  protected String message = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime createdAt = null;
  
  protected Long createdByUserId = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime cancelledAt = null;
  
  protected Long cancelledByUserId = null;
  
  protected Long organizationId = null;
  



  protected BaseCompetitionAlertDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitionAlertDTO (Builder builder)
  {
    this.id = builder.id;
    this.alertType = builder.alertType;
    this.status = builder.status;
    this.message = builder.message;
    this.createdAt = builder.createdAt;
    this.createdByUserId = builder.createdByUserId;
    this.cancelledAt = builder.cancelledAt;
    this.cancelledByUserId = builder.cancelledByUserId;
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
			
		BaseCompetitionAlertDTO other = (BaseCompetitionAlertDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private CompetitionAlertAlertType alertType = null;
  
  private CompetitionAlertStatus status = null;
  
  private String message = null;
  
  private LocalDateTime createdAt = null;
  
  private Long createdByUserId = null;
  
  private LocalDateTime cancelledAt = null;
  
  private Long cancelledByUserId = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder alertType(CompetitionAlertAlertType alertType) {
      this.alertType = alertType;
      return this;
    }

    public Builder status(CompetitionAlertStatus status) {
      this.status = status;
      return this;
    }

    public Builder message(String message) {
      this.message = message;
      return this;
    }

    public Builder createdAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder createdByUserId(Long createdByUserId) {
      this.createdByUserId = createdByUserId;
      return this;
    }

    public Builder cancelledAt(LocalDateTime cancelledAt) {
      this.cancelledAt = cancelledAt;
      return this;
    }

    public Builder cancelledByUserId(Long cancelledByUserId) {
      this.cancelledByUserId = cancelledByUserId;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitionAlertDTO build();
  }
}
