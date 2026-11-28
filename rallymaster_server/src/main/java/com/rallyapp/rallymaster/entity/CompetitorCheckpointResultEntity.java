package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.CompetitorTelemetryEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorCheckpointResult")
@Table(name="competitor_checkpoint_result",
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
public class CompetitorCheckpointResultEntity
    extends BaseCompetitorCheckpointResultEntity
    implements CompetitorCheckpointResult<RallyEntryEntity, RouteEntity, CheckpointEntity, CompetitorTelemetryEntity, CompetitorCheckpointResolutionEntity>, Serializable
{
	public CompetitorCheckpointResultEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorCheckpointResultEntity (Builder builder)
    {
        this.submissionId = builder.submissionId;
        this.submittedAt = builder.submittedAt;
        this.processedAt = builder.processedAt;
        this.clientCalculationVersion = builder.clientCalculationVersion;
        this.timingPlanVersion = builder.timingPlanVersion;
        this.clientActualArrivalEpochMillis = builder.clientActualArrivalEpochMillis;
        this.clientExpectedArrivalEpochMillis = builder.clientExpectedArrivalEpochMillis;
        this.clientAppliedTaMillis = builder.clientAppliedTaMillis;
        this.clientVarianceMillis = builder.clientVarianceMillis;
        this.clientPoints = builder.clientPoints;
        this.clientResult = builder.clientResult;
        this.serverActualArrivalEpochMillis = builder.serverActualArrivalEpochMillis;
        this.serverExpectedArrivalEpochMillis = builder.serverExpectedArrivalEpochMillis;
        this.serverAppliedTaMillis = builder.serverAppliedTaMillis;
        this.serverVarianceMillis = builder.serverVarianceMillis;
        this.serverPoints = builder.serverPoints;
        this.serverResult = builder.serverResult;
        this.status = builder.status;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String submissionId = null;
        private LocalDateTime submittedAt = null;
        private LocalDateTime processedAt = null;
        private String clientCalculationVersion = null;
        private Long timingPlanVersion = null;
        private Long clientActualArrivalEpochMillis = null;
        private Long clientExpectedArrivalEpochMillis = null;
        private Long clientAppliedTaMillis = null;
        private Long clientVarianceMillis = null;
        private Long clientPoints = null;
        private CompetitorCheckpointResultClientResult clientResult = null;
        private Long serverActualArrivalEpochMillis = null;
        private Long serverExpectedArrivalEpochMillis = null;
        private Long serverAppliedTaMillis = null;
        private Long serverVarianceMillis = null;
        private Long serverPoints = null;
        private CompetitorCheckpointResultServerResult serverResult = null;
        private CompetitorCheckpointResultStatus status = null;
        private Long organizationId = null;

        public Builder submissionId(String submissionId) {
            this.submissionId = submissionId;
            return this;
        }

        public Builder submittedAt(LocalDateTime submittedAt) {
            this.submittedAt = submittedAt;
            return this;
        }

        public Builder processedAt(LocalDateTime processedAt) {
            this.processedAt = processedAt;
            return this;
        }

        public Builder clientCalculationVersion(String clientCalculationVersion) {
            this.clientCalculationVersion = clientCalculationVersion;
            return this;
        }

        public Builder timingPlanVersion(Long timingPlanVersion) {
            this.timingPlanVersion = timingPlanVersion;
            return this;
        }

        public Builder clientActualArrivalEpochMillis(Long clientActualArrivalEpochMillis) {
            this.clientActualArrivalEpochMillis = clientActualArrivalEpochMillis;
            return this;
        }

        public Builder clientExpectedArrivalEpochMillis(Long clientExpectedArrivalEpochMillis) {
            this.clientExpectedArrivalEpochMillis = clientExpectedArrivalEpochMillis;
            return this;
        }

        public Builder clientAppliedTaMillis(Long clientAppliedTaMillis) {
            this.clientAppliedTaMillis = clientAppliedTaMillis;
            return this;
        }

        public Builder clientVarianceMillis(Long clientVarianceMillis) {
            this.clientVarianceMillis = clientVarianceMillis;
            return this;
        }

        public Builder clientPoints(Long clientPoints) {
            this.clientPoints = clientPoints;
            return this;
        }

        public Builder clientResult(CompetitorCheckpointResultClientResult clientResult) {
            this.clientResult = clientResult;
            return this;
        }

        public Builder serverActualArrivalEpochMillis(Long serverActualArrivalEpochMillis) {
            this.serverActualArrivalEpochMillis = serverActualArrivalEpochMillis;
            return this;
        }

        public Builder serverExpectedArrivalEpochMillis(Long serverExpectedArrivalEpochMillis) {
            this.serverExpectedArrivalEpochMillis = serverExpectedArrivalEpochMillis;
            return this;
        }

        public Builder serverAppliedTaMillis(Long serverAppliedTaMillis) {
            this.serverAppliedTaMillis = serverAppliedTaMillis;
            return this;
        }

        public Builder serverVarianceMillis(Long serverVarianceMillis) {
            this.serverVarianceMillis = serverVarianceMillis;
            return this;
        }

        public Builder serverPoints(Long serverPoints) {
            this.serverPoints = serverPoints;
            return this;
        }

        public Builder serverResult(CompetitorCheckpointResultServerResult serverResult) {
            this.serverResult = serverResult;
            return this;
        }

        public Builder status(CompetitorCheckpointResultStatus status) {
            this.status = status;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitorCheckpointResultEntity build() {
            return new CompetitorCheckpointResultEntity(this);
        }
    }
}
