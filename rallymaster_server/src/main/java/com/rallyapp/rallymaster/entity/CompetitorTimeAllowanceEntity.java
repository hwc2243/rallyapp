package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorTimeAllowanceEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.model.CompetitorTimeAllowance;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorTimeAllowance")
@Table(name="competitor_time_allowance",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "submissionId"
               }),
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id",
                       "checkpoint_id"
               })
       }
)
public class CompetitorTimeAllowanceEntity
    extends BaseCompetitorTimeAllowanceEntity
    implements CompetitorTimeAllowance<RallyEntryEntity, RouteEntity, CheckpointEntity>, Serializable
{
	public CompetitorTimeAllowanceEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorTimeAllowanceEntity (Builder builder)
    {
        this.submissionId = builder.submissionId;
        this.recordedAt = builder.recordedAt;
        this.amountMillis = builder.amountMillis;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String submissionId = null;
        private LocalDateTime recordedAt = null;
        private Long amountMillis = null;
        private Long organizationId = null;

        public Builder submissionId(String submissionId) {
            this.submissionId = submissionId;
            return this;
        }

        public Builder recordedAt(LocalDateTime recordedAt) {
            this.recordedAt = recordedAt;
            return this;
        }

        public Builder amountMillis(Long amountMillis) {
            this.amountMillis = amountMillis;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitorTimeAllowanceEntity build() {
            return new CompetitorTimeAllowanceEntity(this);
        }
    }
}
