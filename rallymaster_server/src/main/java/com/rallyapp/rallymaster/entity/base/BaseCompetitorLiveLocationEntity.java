package com.rallyapp.rallymaster.entity.base;


import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.base.BaseCompetitorLiveLocation;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorLiveLocation;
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
public abstract class BaseCompetitorLiveLocationEntity extends AbstractBaseEntity
    implements BaseCompetitorLiveLocation<RallyEntryEntity, RouteEntity>, Multitenant, Serializable
{
  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id = null;

  @Column
  protected LocalDateTime recordedAt = null;
  
  @Column
  protected Double latitude = null;
  
  @Column
  protected Double longitude = null;
  
  @Column
  protected Double heading = null;
  
  @Column
  protected Double speed = null;
  
  @Column
  protected Double accuracy = null;
  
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
  

  public LocalDateTime getRecordedAt ()
  {
    return this.recordedAt;
  }
  
  public void setRecordedAt (LocalDateTime recordedAt)
  {
    this.recordedAt = recordedAt;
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
  

  public Double getHeading ()
  {
    return this.heading;
  }
  
  public void setHeading (Double heading)
  {
    this.heading = heading;
  }
  

  public Double getSpeed ()
  {
    return this.speed;
  }
  
  public void setSpeed (Double speed)
  {
    this.speed = speed;
  }
  

  public Double getAccuracy ()
  {
    return this.accuracy;
  }
  
  public void setAccuracy (Double accuracy)
  {
    this.accuracy = accuracy;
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
			
		BaseCompetitorLiveLocationEntity other = (BaseCompetitorLiveLocationEntity) obj;
		return Objects.equals(getId(), other.getId());
	}

}
