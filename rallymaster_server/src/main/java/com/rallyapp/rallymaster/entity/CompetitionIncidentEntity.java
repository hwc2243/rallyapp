package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitionIncidentEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitionIncident;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitionIncident")
@Table(name="competition_incident",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "incidentId"
               })
       }
)
public class CompetitionIncidentEntity
    extends BaseCompetitionIncidentEntity
    implements CompetitionIncident<RallyEntryEntity, RouteEntity>, Serializable
{
	public CompetitionIncidentEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitionIncidentEntity (Builder builder)
    {
        this.incidentId = builder.incidentId;
        this.incidentType = builder.incidentType;
        this.status = builder.status;
        this.occurredAt = builder.occurredAt;
        this.message = builder.message;
        this.latitude = builder.latitude;
        this.longitude = builder.longitude;
        this.acknowledgedAt = builder.acknowledgedAt;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String incidentId = null;
        private CompetitionIncidentIncidentType incidentType = null;
        private CompetitionIncidentStatus status = null;
        private LocalDateTime occurredAt = null;
        private String message = null;
        private Double latitude = null;
        private Double longitude = null;
        private LocalDateTime acknowledgedAt = null;
        private Long organizationId = null;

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

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitionIncidentEntity build() {
            return new CompetitionIncidentEntity(this);
        }
    }
}
