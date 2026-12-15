package com.rallyapp.rallymaster.upgrade;

import com.github.hwc2243.upgrade.UpgradeAction;
import java.sql.Connection;
import org.springframework.jdbc.core.JdbcTemplate;

/** Allows a user to hold independent memberships in more than one organization. */
public class V1_0_4OrganizationMembershipUniquenessUpgrade implements UpgradeAction {
  @Override public String getVersion() { return "1.0.4"; }
  @Override public void execute() {
    JdbcTemplate jdbc = UpgradeApplicationContext.getBean(JdbcTemplate.class);
    // Test contexts use H2 with create-drop schema generation. The entity
    // mapping supplies its composite constraint there; this migration is only
    // needed to repair the pre-existing PostgreSQL production constraint.
    try (Connection connection = jdbc.getDataSource().getConnection()) {
      if (!connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql")) return;
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to determine the database product for membership migration.", ex);
    }
    jdbc.execute("do $$ declare constraint_name text; begin "
        + "select c.conname into constraint_name from pg_constraint c "
        + "where c.conrelid='organization_membership'::regclass and c.contype='u' "
        + "and array_length(c.conkey, 1)=1 and c.conkey[1]=(select attnum from pg_attribute "
        + "where attrelid='organization_membership'::regclass and attname='user_id' and not attisdropped); "
        + "if constraint_name is not null then execute format('alter table organization_membership drop constraint %I', constraint_name); end if; "
        + "end $$");
    jdbc.execute("do $$ begin if not exists (select 1 from pg_constraint where conname='uk_organization_membership_user_organization') then "
        + "alter table organization_membership add constraint uk_organization_membership_user_organization unique (user_id, organization_id); end if; end $$");
  }
}
