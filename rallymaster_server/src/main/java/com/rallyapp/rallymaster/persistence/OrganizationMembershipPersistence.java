package com.rallyapp.rallymaster.persistence;

import com.rallyapp.rallymaster.entity.OrganizationMembershipEntity;
import com.rallyapp.rallymaster.persistence.base.BaseOrganizationMembershipPersistence;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizationMembershipPersistence extends BaseOrganizationMembershipPersistence<OrganizationMembershipEntity,Long>
{
  @Modifying
  @Query("delete from OrganizationMembership membership where membership.id = :membershipId "
      + "and membership.organizationId = :organizationId")
  int deleteFromOrganization(@Param("membershipId") Long membershipId,
      @Param("organizationId") Long organizationId);
} 
