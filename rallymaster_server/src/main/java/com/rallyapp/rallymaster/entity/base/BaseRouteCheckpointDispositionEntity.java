package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseRouteCheckpointDisposition;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.RouteCheckpointDisposition;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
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
public abstract class BaseRouteCheckpointDispositionEntity extends AbstractBaseEntity
    implements BaseRouteCheckpointDisposition<RouteEntity, CheckpointEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  @Enumerated(EnumType.STRING)
  protected RouteCheckpointDispositionDisposition disposition = null;
  
  @Column
  protected String reason = null;
  
  @Column
  protected LocalDateTime changedAt = null;
  
  @Column
  protected Long changedByUserId = null;
  
  @Column
  protected Long organizationId = null;
  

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
			
		BaseRouteCheckpointDispositionEntity other = (BaseRouteCheckpointDispositionEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
