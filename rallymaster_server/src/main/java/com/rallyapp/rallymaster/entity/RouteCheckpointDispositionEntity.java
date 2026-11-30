package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseRouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.RouteCheckpointDisposition;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="RouteCheckpointDisposition")
@Table(name="route_checkpoint_disposition",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "route_id", 
                       "checkpoint_id"
               })
       }
)
public class RouteCheckpointDispositionEntity
    extends BaseRouteCheckpointDispositionEntity
    implements RouteCheckpointDisposition<RouteEntity, CheckpointEntity>, Serializable
{
	public RouteCheckpointDispositionEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private RouteCheckpointDispositionEntity (Builder builder)
    {
        this.disposition = builder.disposition;
        this.reason = builder.reason;
        this.changedAt = builder.changedAt;
        this.changedByUserId = builder.changedByUserId;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private RouteCheckpointDispositionDisposition disposition = null;
        private String reason = null;
        private LocalDateTime changedAt = null;
        private Long changedByUserId = null;
        private Long organizationId = null;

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
        public RouteCheckpointDispositionEntity build() {
            return new RouteCheckpointDispositionEntity(this);
        }
    }
}
