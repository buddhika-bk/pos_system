package lk.webpoint.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import lk.webpoint.dto.RoleDTO;
import lk.webpoint.entity.Role;
import lk.webpoint.repo.RoleRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleService {
    private final RoleRepo roleRepo = new RoleRepo();

    public boolean addRole(RoleDTO dto) {
        try {
            // Check if role already exists
            if (roleRepo.isRoleExists(dto.getRoleName())) {
                showAlert("Error", "Role already exists!");
                return false;
            }

            Role role = mapToEntity(dto);
            return roleRepo.saveRole(role);
        } catch (Exception e) {
            showAlert("Error", "Failed to add role: " + e.getMessage());
            return false;
        }
    }

    public List<RoleDTO> getAllRoles() {
        try {
            List<Role> roleList = roleRepo.getAllRoles();
            List<RoleDTO> dtos = new ArrayList<>();
            for (Role role : roleList) {
                dtos.add(mapToDTO(role));
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Error", "Failed to load roles: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean deleteRole(int roleId) {
        try {
            return roleRepo.deleteRole(roleId);
        } catch (Exception e) {
            showAlert("Error", "Failed to delete role: " + e.getMessage());
            return false;
        }
    }

    private Role mapToEntity(RoleDTO dto) {
        return new Role(0, dto.getRoleName()); // roleId will be auto-generated
    }

    private RoleDTO mapToDTO(Role role) {
        return new RoleDTO(role.getRoleId(), role.getRoleName());
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}