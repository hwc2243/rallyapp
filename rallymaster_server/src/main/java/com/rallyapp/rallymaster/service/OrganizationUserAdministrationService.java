package com.rallyapp.rallymaster.service;

import com.rallyapp.rallymaster.dto.OrganizationDTO;
import com.rallyapp.rallymaster.dto.UserDTO;
import com.rallyapp.rallymaster.entity.OrganizationMembershipEntity;
import com.rallyapp.rallymaster.keycloak.KeycloakUserProvisioningService;
import com.rallyapp.rallymaster.model.OrganizationMembershipRole;
import com.rallyapp.rallymaster.persistence.OrganizationMembershipPersistence;
import com.rallyapp.rallymaster.persistence.OrganizationPersistence;
import com.rallyapp.rallymaster.persistence.UserPersistence;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Organization-scoped user administration with membership and last-admin safeguards. */
@Service
public class OrganizationUserAdministrationService {
  private final OrganizationMembershipPersistence memberships;
  private final UserPersistence users;
  private final OrganizationPersistence organizations;
  private final KeycloakUserProvisioningService keycloak;
  private final ResendEmailService resend;

  public OrganizationUserAdministrationService(OrganizationMembershipPersistence memberships,
      UserPersistence users, OrganizationPersistence organizations, KeycloakUserProvisioningService keycloak, ResendEmailService resend) {
    this.memberships = memberships; this.users = users; this.organizations = organizations; this.keycloak = keycloak; this.resend = resend;
  }

  @Transactional(readOnly = true)
  public List<UserRow> usersFor(OrganizationDTO organization) {
    requireOrganization(organization);
    return memberships.findByOrganizationId(organization.getId()).stream()
        .map(this::row).sorted(Comparator.comparing(UserRow::lastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(UserRow::firstName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))).toList();
  }

  @Transactional(readOnly = true)
  public UserRow userFor(OrganizationDTO organization, Long membershipId) {
    return row(membership(organization, membershipId));
  }

  @Transactional
  public CreateResult create(OrganizationDTO organization, String email, String firstName, String lastName,
      OrganizationMembershipRole role) {
    requireOrganization(organization); validate(email, role);
    String normalizedEmail = email.trim().toLowerCase();
    var existingUser = users.findFirstByEmailAddress(normalizedEmail);
    if (existingUser != null) {
      if (memberships.findFirstByOrganizationIdAndUserId(organization.getId(), existingUser.getId()) != null) {
        throw new IllegalArgumentException("This user already belongs to the selected organization.");
      }
      OrganizationMembershipEntity membership = new OrganizationMembershipEntity();
      membership.setOrganization(organizations.getReferenceById(organization.getId())); membership.setUser(existingUser); membership.setRole(role);
      memberships.save(membership);
      var keycloakUser = keycloak.findByEmail(normalizedEmail);
      if (keycloakUser == null) {
        keycloak.createAndInvite(normalizedEmail, existingUser.getFirstName(), existingUser.getLastName());
        return new CreateResult(true, true, false, row(membership));
      }
      resend.sendWelcome(normalizedEmail, organization.getName());
      return new CreateResult(true, false, true, row(membership));
    }

    var keycloakUser = keycloak.findByEmail(normalizedEmail);
    UserDTO local = new UserDTO();
    local.setEmailAddress(normalizedEmail);
    local.setFirstName(keycloakUser == null ? trim(firstName) : keycloakUser.firstName());
    local.setLastName(keycloakUser == null ? trim(lastName) : keycloakUser.lastName());
    var entity = users.save(toEntity(local));
    OrganizationMembershipEntity membership = new OrganizationMembershipEntity();
    membership.setOrganization(organizations.getReferenceById(organization.getId())); membership.setUser(entity); membership.setRole(role);
    memberships.save(membership);

    if (keycloakUser == null) {
      keycloak.createAndInvite(normalizedEmail, local.getFirstName(), local.getLastName());
      return new CreateResult(false, true, false, row(membership));
    }
    resend.sendWelcome(normalizedEmail, organization.getName());
    return new CreateResult(false, false, true, row(membership));
  }

  @Transactional
  public void update(OrganizationDTO organization, Long membershipId, String email, String firstName,
      String lastName, OrganizationMembershipRole role) {
    validate(email, role); OrganizationMembershipEntity membership = membership(organization, membershipId);
    if (membership.getRole() == OrganizationMembershipRole.ADMIN && role != OrganizationMembershipRole.ADMIN && adminCount(organization) == 1)
      throw new IllegalArgumentException("An organization must retain at least one ADMIN.");
    if (profileEditable(membership)) {
      String normalizedEmail = email.trim().toLowerCase();
      var keycloakUser = keycloak.findByEmail(membership.getUser().getEmailAddress());
      if (keycloakUser == null) throw new IllegalStateException("The Keycloak account could not be found.");
      keycloak.updateProfile(keycloakUser.id(), normalizedEmail, trim(firstName), trim(lastName));
      membership.getUser().setEmailAddress(normalizedEmail); membership.getUser().setFirstName(trim(firstName)); membership.getUser().setLastName(trim(lastName));
      users.save(membership.getUser());
    }
    membership.setRole(role); memberships.save(membership);
  }

  @Transactional
  public void delete(OrganizationDTO organization, Long membershipId) {
    OrganizationMembershipEntity membership = membership(organization, membershipId);
    if (membership.getRole() == OrganizationMembershipRole.ADMIN && adminCount(organization) == 1)
      throw new IllegalArgumentException("An organization must retain at least one ADMIN.");
    int removed = memberships.deleteFromOrganization(membership.getId(), organization.getId());
    memberships.flush();
    if (removed != 1) {
      throw new IllegalStateException("The user could not be removed from this organization.");
    }
  }

  @Transactional(readOnly = true)
  public boolean isAdmin(OrganizationDTO organization, UserDTO user) {
    if (organization == null || user == null || organization.getId() == null || user.getId() == null) return false;
    OrganizationMembershipEntity membership = memberships.findFirstByOrganizationIdAndUserId(organization.getId(), user.getId());
    return membership != null && membership.getRole() == OrganizationMembershipRole.ADMIN;
  }

  private OrganizationMembershipEntity membership(OrganizationDTO organization, Long id) {
    OrganizationMembershipEntity value = memberships.findById(id).orElseThrow(() -> new IllegalArgumentException("User membership was not found."));
    if (!organization.getId().equals(value.getOrganizationId())) throw new SecurityException("Organization access denied.");
    return value;
  }
  private UserRow row(OrganizationMembershipEntity value) { return new UserRow(value.getId(), value.getUser().getEmailAddress(), value.getUser().getFirstName(), value.getUser().getLastName(), value.getRole(), profileEditable(value)); }
  private boolean profileEditable(OrganizationMembershipEntity membership) { return memberships.findByUserId(membership.getUser().getId()).size() <= 1; }
  private long adminCount(OrganizationDTO organization) { return memberships.findByOrganizationId(organization.getId()).stream().filter(value -> value.getRole() == OrganizationMembershipRole.ADMIN).count(); }
  private static void requireOrganization(OrganizationDTO value) { if (value == null || value.getId() == null) throw new SecurityException("Select an organization first."); }
  private static void validate(String email, OrganizationMembershipRole role) { if (email == null || email.isBlank() || !email.contains("@")) throw new IllegalArgumentException("Enter a valid email address."); if (role == null) throw new IllegalArgumentException("Select a role."); }
  private static String trim(String value) { return value == null ? "" : value.trim(); }
  private static com.rallyapp.rallymaster.entity.UserEntity toEntity(UserDTO user) { com.rallyapp.rallymaster.entity.UserEntity entity = new com.rallyapp.rallymaster.entity.UserEntity(); entity.setEmailAddress(user.getEmailAddress()); entity.setFirstName(user.getFirstName()); entity.setLastName(user.getLastName()); return entity; }
  public record UserRow(Long membershipId, String emailAddress, String firstName, String lastName, OrganizationMembershipRole role, boolean profileEditable) { }
  public record CreateResult(boolean existingLocalUser, boolean invitedNewKeycloakUser,
      boolean welcomeEmailQueued, UserRow user) { }
}
