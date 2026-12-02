package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorLiveLocationEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorLiveLocation;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorLiveLocation")
@Table(name="competitor_live_location",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "route_id"
               })
       }
)
public class CompetitorLiveLocationEntity
    extends BaseCompetitorLiveLocationEntity
    implements CompetitorLiveLocation<RallyEntryEntity, RouteEntity>, Serializable
{
	public CompetitorLiveLocationEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorLiveLocationEntity (Builder builder)
    {
        this.recordedAt = builder.recordedAt;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.heading = builder.heading;
        this.speed = builder.speed;
        this.accuracy = builder.accuracy;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private LocalDateTime recordedAt = null;
        private Double latitude = null;
        private Double longitude = null;
        private Double heading = null;
        private Double speed = null;
        private Double accuracy = null;
        private Long organizationId = null;

        public Builder recordedAt(LocalDateTime recordedAt) {
            this.recordedAt = recordedAt;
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

        public Builder heading(Double heading) {
            this.heading = heading;
            return this;
        }

        public Builder speed(Double speed) {
            this.speed = speed;
            return this;
        }

        public Builder accuracy(Double accuracy) {
            this.accuracy = accuracy;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitorLiveLocationEntity build() {
            return new CompetitorLiveLocationEntity(this);
        }
    }
}
