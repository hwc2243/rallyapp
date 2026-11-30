package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorTimeAllowanceSnapshotEntity;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorTimeAllowanceSnapshot;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorTimeAllowanceSnapshot")
@Table(name="competitor_time_allowance_snapshot",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "checkpoint_id"
               })
       }
)
public class CompetitorTimeAllowanceSnapshotEntity
    extends BaseCompetitorTimeAllowanceSnapshotEntity
    implements CompetitorTimeAllowanceSnapshot<RallyEntryEntity, RouteEntity, CheckpointEntity>, Serializable
{
	public CompetitorTimeAllowanceSnapshotEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorTimeAllowanceSnapshotEntity (Builder builder)
    {
        this.amountMillis = builder.amountMillis;
        this.recordedAt = builder.recordedAt;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private Long amountMillis = null;
        private LocalDateTime recordedAt = null;
        private Long organizationId = null;

        public Builder amountMillis(Long amountMillis) {
            this.amountMillis = amountMillis;
            return this;
        }

        public Builder recordedAt(LocalDateTime recordedAt) {
            this.recordedAt = recordedAt;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitorTimeAllowanceSnapshotEntity build() {
            return new CompetitorTimeAllowanceSnapshotEntity(this);
        }
    }
}
