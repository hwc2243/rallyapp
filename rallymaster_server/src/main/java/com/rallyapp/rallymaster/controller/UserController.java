package com.rallyapp.rallymaster.controller;

import com.rallyapp.rallymaster.dto.OrganizationDTO;
import com.rallyapp.rallymaster.dto.UserDTO;
import com.rallyapp.rallymaster.model.OrganizationMembershipRole;
import com.rallyapp.rallymaster.service.OrganizationUserAdministrationService;
import com.rallyapp.rallymaster.spring.SessionContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Current-organization user and membership administration, available only to ADMINs. */
@Controller
@RequestMapping("/users")
public class UserController {
  private final OrganizationUserAdministrationService administration;
  public UserController(OrganizationUserAdministrationService administration) { this.administration = administration; }

  @GetMapping({"", "/"})
  public String list(ModelMap model) { OrganizationDTO organization = getOrganization(); model.put("users", administration.usersFor(organization)); return "user/list"; }

  @GetMapping("/new")
  public String createForm(ModelMap model) { getOrganization(); model.put("roles", OrganizationMembershipRole.values()); return "user/form"; }

  @PostMapping
  public String create(@RequestParam String emailAddress, @RequestParam(required = false) String firstName,
      @RequestParam(required = false) String lastName, @RequestParam OrganizationMembershipRole role,
      RedirectAttributes redirect) {
    try {
      var result = administration.create(getOrganization(), emailAddress, firstName, lastName, role);
      String message = result.existingLocalUser()
          ? "Existing user was added to this organization; the entered name was ignored."
          : "Existing Keycloak user was added to this organization.";
      if (result.invitedNewKeycloakUser()) message += " An account invitation was sent to set a password.";
      if (result.welcomeEmailQueued()) message += " A welcome email was queued.";
      redirect.addFlashAttribute("success", message);
      return "redirect:/users";
    } catch (IllegalArgumentException | IllegalStateException ex) { redirect.addFlashAttribute("error", ex.getMessage()); return "redirect:/users/new"; }
  }

  @GetMapping("/{membershipId}/edit")
  public String editForm(@PathVariable Long membershipId, ModelMap model) {
    var user = administration.userFor(getOrganization(), membershipId);
    model.put("user", user); model.put("roles", OrganizationMembershipRole.values()); model.put("editing", true);
    return "user/form";
  }

  @PostMapping("/{membershipId}")
  public String update(@PathVariable Long membershipId, @RequestParam String emailAddress,
      @RequestParam(required = false) String firstName, @RequestParam(required = false) String lastName,
      @RequestParam OrganizationMembershipRole role, RedirectAttributes redirect) {
    try { administration.update(getOrganization(), membershipId, emailAddress, firstName, lastName, role); redirect.addFlashAttribute("success", "User updated."); }
    catch (IllegalArgumentException | IllegalStateException ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
    return "redirect:/users";
  }

  @PostMapping("/{membershipId}/delete")
  public String delete(@PathVariable Long membershipId, RedirectAttributes redirect) {
    try { 
    	administration.delete(getOrganization(), membershipId);
    	redirect.addFlashAttribute("success", "User removed from this organization.");
    }
    catch (IllegalArgumentException ex) {
    	redirect.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/users";
  }

  private OrganizationDTO getOrganization() {
    OrganizationDTO organization = SessionContext.getCurrentOrganization();
    UserDTO user = SessionContext.getCurrentUser();
    if (!administration.isAdmin(organization, user)) { 
    	throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an organization ADMIN can manage users.");
    }
    return organization;
  }
}
