package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.RouteCheckpointDispositionDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseRouteCheckpointDisposition;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseRouteCheckpointDispositionDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected RouteCheckpointDispositionDisposition disposition = null;
  
  protected String reason = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime changedAt = null;
  
  protected Long changedByUserId = null;
  
  protected Long organizationId = null;
  



  protected BaseRouteCheckpointDispositionDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseRouteCheckpointDispositionDTO (Builder builder)
  {
    this.id = builder.id;
    this.disposition = builder.disposition;
    this.reason = builder.reason;
    this.changedAt = builder.changedAt;
    this.changedByUserId = builder.changedByUserId;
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


  public RouteCheckpointDispositionDisposition getDisposition ()
  {
    return this.disposition;
  }
  
  public void setDisposition (RouteCheckpointDispositionDisposition disposition)
  {
    this.disposition = disposition;
  }

  public String getReason ()
  {
    return this.reason;
  }
  
  public void setReason (String reason)
  {
    this.reason = reason;
  }
  

  public LocalDateTime getChangedAt ()
  {
    return this.changedAt;
  }
  
  public void setChangedAt (LocalDateTime changedAt)
  {
    this.changedAt = changedAt;
  }
  

  public Long getChangedByUserId ()
  {
    return this.changedByUserId;
  }
  
  public void setChangedByUserId (Long changedByUserId)
  {
    this.changedByUserId = changedByUserId;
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
			
		BaseRouteCheckpointDispositionDTO other = (BaseRouteCheckpointDispositionDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private RouteCheckpointDispositionDisposition disposition = null;
  
  private String reason = null;
  
  private LocalDateTime changedAt = null;
  
  private Long changedByUserId = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder disposition(RouteCheckpointDispositionDisposition disposition) {
      this.disposition = disposition;
      return this;
    }

    public Builder reason(String reason) {
      this.reason = reason;
      return this;
    }

    public Builder changedAt(LocalDateTime changedAt) {
      this.changedAt = changedAt;
      return this;
    }

    public Builder changedByUserId(Long changedByUserId) {
      this.changedByUserId = changedByUserId;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract RouteCheckpointDispositionDTO build();
  }
}
