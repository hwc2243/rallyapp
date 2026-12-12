package com.rallyapp.rallymaster.upgrade;
import com.github.hwc2243.upgrade.UpgradeAction;
import org.springframework.jdbc.core.JdbcTemplate;
/** Adds immutable-ish lifecycle audit metadata to existing SOS incidents. */
public class V1_0_2CompetitionIncidentLifecycleUpgrade implements UpgradeAction {
  @Override public String getVersion(){return "1.0.2";}
  @Override public void execute(){ JdbcTemplate jdbc=UpgradeApplicationContext.getBean(JdbcTemplate.class);
    jdbc.execute("alter table competition_incident add column if not exists acknowledgement_message varchar(500)");
    jdbc.execute("alter table competition_incident add column if not exists acknowledged_by_user_id bigint");
    jdbc.execute("alter table competition_incident add column if not exists competitor_confirmed_at timestamp(6)");
    jdbc.execute("alter table competition_incident add column if not exists resolved_at timestamp(6)");
    jdbc.execute("alter table competition_incident add column if not exists resolution_message varchar(500)");
    jdbc.execute("alter table competition_incident add column if not exists resolved_by_user_id bigint"); }
}
