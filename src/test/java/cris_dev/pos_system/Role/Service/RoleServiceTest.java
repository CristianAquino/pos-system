package cris_dev.pos_system.Role.Service;

import cris_dev.pos_system.Role.Model.DTO.Request.RoleCreateRequest;
import cris_dev.pos_system.Role.Model.DTO.Response.RoleIdResponse;
import cris_dev.pos_system.Role.Model.DTO.Response.RoleResponse;
import cris_dev.pos_system.Role.Model.Entity.RoleEntity;
import cris_dev.pos_system.Role.Repository.RoleRepository;
import cris_dev.pos_system.Role.Service.Impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    @Nested
    @DisplayName("testing obtener todos los roles")
    class allRoles {
        List<RoleEntity> roles;

        @BeforeEach
        void initial_list() {
            roles = List.of(
                    new RoleEntity(),
                    new RoleEntity());
        }

        @Test
        @DisplayName("Debe listar todos los roles no eliminados cuando status es null")
        void allRoles_whenStatusIsNull_returnsAllRoles() {
            // Arrange
            when(roleRepository.findBySoftDeleteIsNull()).thenReturn(roles);

            // Act
            List<RoleResponse> result = roleService.allRoles(null);

            // Assert
            assertNotNull(
                    result,
                    "los roles no deben tener fecha de eliminacion.");
            assertEquals(
                    2,
                    result.size(),
                    "debe haber 2 roles como resultado.");
            verify(roleRepository).findBySoftDeleteIsNull();
        }

        @Test
        @DisplayName("Debe listar todos los roles no eliminados cuando status" + " esta vacio")
        void allRoles_whenStatusIsEmpty_returnsAllRoles() {
            // Arrange
            String status = " ";
            when(roleRepository.findBySoftDeleteIsNull()).thenReturn(roles);

            // Act
            List<RoleResponse> result = roleService.allRoles(status);

            // Assert
            assertNotNull(result);
            assertEquals(
                    2,
                    result.size(),
                    "debe haber 2 roles como resultado.");
            verify(roleRepository).findBySoftDeleteIsNull();
        }

        @Test
        @DisplayName("Debe listar roles segun el estado recibido")
        void allRoles_whenStatusIsProvided_returnRolesByStatus() {
            // Arrange
            String status = "A";
            when(roleRepository.findByStatusAndSoftDeleteIsNull("A")).thenReturn(roles);

            // Act
            List<RoleResponse> result = roleService.allRoles(status);

            // Assert
            assertNotNull(
                    result,
                    "los roles no deben tener fecha de eliminacion.");
            assertEquals(
                    2,
                    result.size(),
                    "debe haber 2 roles como resultado.");
            assertEquals(
                    status,
                    result.get(0).status());
            verify(roleRepository).findByStatusAndSoftDeleteIsNull("A");

        }

        @Test
        @DisplayName("Debe eliminar espacios y convertir el estado en mayusculas")
        void allRoles_whenStatusContainsSpacesAndLowerCase_normalizeStatus() {
            // Arrange
            String status = " a ";
            when(roleRepository.findByStatusAndSoftDeleteIsNull("A")).thenReturn(roles);

            // Act
            List<RoleResponse> result = roleService.allRoles(status);

            // Assert
            assertNotNull(result);
            assertEquals(
                    "A",
                    result.get(0).status());
            verify(roleRepository).findByStatusAndSoftDeleteIsNull("A");

        }
    }

    @Nested
    @DisplayName("testing mostrar roles que han sido eliminados")
    class allRolesSoftDelete {
        List<RoleEntity> roles;

        @BeforeEach
        void initial_list() {
            roles = new ArrayList<RoleEntity>();
            RoleEntity role = new RoleEntity();
            role.setSoftDelete(OffsetDateTime.now());
            roles.add(role);
        }

        @Test
        @DisplayName("Debe listar todos los roles eliminados")
        void allRoles_whenSoftDeleteIsNotNull_returnsAllRoles() {
            // Arrange
            when(roleRepository.findBySoftDeleteIsNotNull()).thenReturn(roles);

            // Act
            List<RoleResponse> result = roleService.allRolesSoftDelete();

            // Assert
            assertNotNull(result);
            assertEquals(
                    1,
                    result.size(),
                    "debe haber 1 roles como resultado.");
            assertNotNull(roles.get(0).getSoftDelete());
            verify(roleRepository).findBySoftDeleteIsNotNull();
        }
    }

    @Nested
    @DisplayName("testing mostrar role obtenido mediante codigo unico")
    class getRole {

        String code;

        @BeforeEach
        void generateCode() {
            code = "R001";
        }

        @Test
        @DisplayName("Debe obtener un rol cuando existe su código")
        void getRole_whenRoleExist_returnRole() {
            // Arrange
            RoleEntity role = new RoleEntity();
            role.setCode(code);
            when(roleRepository.findByCode(code)).thenReturn(Optional.of(role));

            // Act
            RoleIdResponse result = roleService.getRole(code);

            // Assert
            assertNotNull(result);
            verify(roleRepository).findByCode(code);
        }

        @Test
        @DisplayName("Debe obtener un error cuando no existe su código")
        void getRole_whenRoleNotExists_throwsNotFound() {
            // Arrange
            when(roleRepository.findByCode(code)).thenReturn(Optional.empty());

            // Act
            ResponseStatusException exc = assertThrows(
                    ResponseStatusException.class,
                    () -> roleService.getRole(code));

            // Assert
            assertEquals(
                    HttpStatus.NOT_FOUND,
                    exc.getStatusCode());
            assertEquals(
                    "role no encontrado",
                    exc.getReason());
            verify(roleRepository).findByCode(code);
        }
    }

    @Nested
    @DisplayName("testing crear nuevo rol")
    class createRole {
        RoleCreateRequest payload;

        @BeforeEach
        void initialCreateRole() {
            payload = new RoleCreateRequest(" admin ");
        }

        @Test
        @DisplayName("Debe crear un rol cuando la descripción no existe")
        void createRole_whenDescriptionNotExists_returnsRole() {
            // Arrange
            when(roleRepository.existsByDescription("ADMIN")).thenReturn(false);
            when(roleRepository.save(any(RoleEntity.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            RoleResponse result = roleService.createRole(payload);

            // Assert
            assertNotNull(result);
            verify(roleRepository).existsByDescription("ADMIN");
            verify(roleRepository).save(argThat(role -> "ADMIN".equals(role.getDescription())));
        }

        @Test
        @DisplayName("Debe lanzar CONFLICT cuando la descripción ya existe")
        void createRole_whenDescriptionExists_throwsConflict() {
            // Arrange
            when(roleRepository.existsByDescription("ADMIN")).thenReturn(true);

            // Act
            ResponseStatusException exc = assertThrows(
                    ResponseStatusException.class,
                    () -> roleService.createRole(payload));

            // Assert
            assertEquals(
                    HttpStatus.CONFLICT,
                    exc.getStatusCode());
            assertEquals(
                    "rol " + payload.description() + " ya existe",
                    exc.getReason());
            verify(roleRepository).existsByDescription("ADMIN");
            verify(
                    roleRepository,
                    never()).save(any(RoleEntity.class));
        }

        @Test
        @DisplayName("Debe normalizar la descripción antes de consultar")
        void createRole_whenDescriptionHasSpaces_normalizesDescription() {
            // Arrange
            when(roleRepository.existsByDescription("ADMIN")).thenReturn(false);
            when(roleRepository.save(any(RoleEntity.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            roleService.createRole(payload);

            // Assert
            verify(roleRepository).existsByDescription("ADMIN");
            verify(roleRepository).save(argThat(role -> "ADMIN".equals(role.getDescription())));
        }
    }

    @Nested
    @DisplayName("testing actualizar estado de un rol")
    class updStatusRole {
        String code;

        @BeforeEach
        void generateCode() {
            code = "R001";
        }

        @Test
        @DisplayName("Debe cambiar el estado de A a I")
        void updStatusRole_whenStatusIsActive_changesToInactive() {
            // Arrange
            RoleEntity role = new RoleEntity();
            role.setCode(code);
            role.setStatus("A");
            when(roleRepository.findByCode(code)).thenReturn(Optional.of(role));

            // Act
            RoleResponse result = roleService.updStatusRole(code);

            // Assert
            assertNotNull(result);
            assertEquals(
                    "I",
                    role.getStatus());
            verify(roleRepository).findByCode(code);
        }

        @Test
        @DisplayName("Debe cambiar el estado de I a A")
        void updStatusRole_whenStatusIsInactive_changesToActive() {
            // Arrange
            RoleEntity role = new RoleEntity();
            role.setCode(code);
            role.setStatus("I");
            when(roleRepository.findByCode(code)).thenReturn(Optional.of(role));

            // Act
            RoleResponse result = roleService.updStatusRole(code);

            // Assert
            assertNotNull(result);
            assertEquals(
                    "A",
                    role.getStatus());
            verify(roleRepository).findByCode(code);
        }

        @Test
        @DisplayName("Debe lanzar NOT_FOUND cuando el rol no existe")
        void updStatusRole_whenRoleNotExists_throwsNotFound() {
            // Arrange
            when(roleRepository.findByCode(code)).thenReturn(Optional.empty());

            // Act
            ResponseStatusException exc = assertThrows(
                    ResponseStatusException.class,
                    () -> roleService.updStatusRole(code));

            // Assert
            assertEquals(
                    HttpStatus.NOT_FOUND,
                    exc.getStatusCode());
            assertEquals(
                    "role no encontrado",
                    exc.getReason());
            verify(roleRepository).findByCode(code);
            verify(
                    roleRepository,
                    never()).save(any(RoleEntity.class));
        }

        @Nested
        @DisplayName("testing eliminando temporalmente recurso")
        class softDeleteRole {
            String code;

            @BeforeEach
            void generateCode() {
                code = "R001";
            }

            @Test
            @DisplayName("Debe eliminar temporalmente un rol por codigo")
            void softDeleteRole_whenRoleNotDelete_returnConfirmRoleDelete() {
                // Arrange
                when(roleRepository.existsByCodeAndSoftDeleteIsNull(code)).thenReturn(true);
                when(roleRepository.softDelete(code)).thenReturn(1);

                // Act
                String message = roleService.softDeleteRole(code);

                // Assert
                assertNotNull(message);
                assertEquals(
                        "Se realizo la eliminacion del rol",
                        message);
                verify(roleRepository).existsByCodeAndSoftDeleteIsNull(code);
                verify(roleRepository).softDelete(code);
            }

            @Test
            @DisplayName("Debe lanzar NOT_FOUND cuando el rol no existe o ya fue eliminado")
            void softDeleteRole_whenRoleNotExistsOrDelete_throwsNotFound() {
                // Arrange
                when(roleRepository.existsByCodeAndSoftDeleteIsNull(code)).thenReturn(false);

                // Act
                ResponseStatusException exc = assertThrows(
                        ResponseStatusException.class,
                        () -> roleService.softDeleteRole(code));

                // Assert
                assertEquals(
                        HttpStatus.NOT_FOUND,
                        exc.getStatusCode());
                assertEquals(
                        "No se pudo encontrar el rol o ya se encuentra eliminado",
                        exc.getReason());
                verify(roleRepository).existsByCodeAndSoftDeleteIsNull(code);
                verify(
                        roleRepository,
                        never()).softDelete(anyString());
            }

            @Test
            @DisplayName("Debe lanzar BAD_REQUEST cuando el rol no pudo ser eliminado")
            void softDeleteRole_whenRoleNotDelete_throwsBadRequest() {
                // Arrange
                when(roleRepository.existsByCodeAndSoftDeleteIsNull(code)).thenReturn(true);
                when(roleRepository.softDelete(code)).thenReturn(0);

                // Act
                ResponseStatusException exc = assertThrows(
                        ResponseStatusException.class,
                        () -> roleService.softDeleteRole(code).equals(0));

                // Assert
                assertEquals(
                        HttpStatus.BAD_REQUEST,
                        exc.getStatusCode());
                assertEquals(
                        "No se pudo realizar la eliminacion del rol",
                        exc.getReason());
                verify(roleRepository).existsByCodeAndSoftDeleteIsNull(code);
                verify(roleRepository).softDelete(code);
            }

            @Nested
            @DisplayName("testing restaurando recurso eliminado")
            class restoreSoftDeleteRole {
                String code;

                @BeforeEach
                void generateCode() {
                    code = "R001";
                }

                @Test
                @DisplayName("Debe restaurar un rol eliminado por codigo")
                void restoreSoftDeleteRole_whenRoleDelete_returnConfirmRoleRestore() {
                    // Arrange
                    when(roleRepository.existsByCodeAndSoftDeleteIsNotNull(code)).thenReturn(true);
                    when(roleRepository.restoreSoftDelete(code)).thenReturn(1);

                    // Act
                    String message = roleService.restoreSoftDeleteRole(code);

                    // Assert
                    assertNotNull(message);
                    assertEquals(
                            "Se realizo la restauracion del rol",
                            message);
                    verify(roleRepository).existsByCodeAndSoftDeleteIsNotNull(code);
                    verify(roleRepository).restoreSoftDelete(code);
                }

                @Test
                @DisplayName("Debe lanzar NOT_FOUND cuando el rol no existe o ya fue restaurado")
                void restoreSoftDeleteRole_whenRoleNotExistsOrRestore_throwsNotFound() {
                    // Arrange
                    when(roleRepository.existsByCodeAndSoftDeleteIsNotNull(code)).thenReturn(false);

                    // Act
                    ResponseStatusException exc = assertThrows(
                            ResponseStatusException.class,
                            () -> roleService.restoreSoftDeleteRole(code));

                    // Assert
                    assertEquals(
                            HttpStatus.NOT_FOUND,
                            exc.getStatusCode());
                    assertEquals(
                            "No se pudo encontrar el rol o ya se encuentra restaurado",
                            exc.getReason());
                    verify(roleRepository).existsByCodeAndSoftDeleteIsNotNull(code);
                    verify(
                            roleRepository,
                            never()).restoreSoftDelete(anyString());
                }

                @Test
                @DisplayName("Debe lanzar BAD_REQUEST cuando el rol no pudo ser restaurado")
                void restoreSoftDeleteRole_whenRoleNotRestore_throwsBadRequest() {
                    // Arrange
                    when(roleRepository.existsByCodeAndSoftDeleteIsNotNull(code)).thenReturn(true);
                    when(roleRepository.restoreSoftDelete(code)).thenReturn(0);

                    // Act
                    ResponseStatusException exc = assertThrows(
                            ResponseStatusException.class,
                            () -> roleService.restoreSoftDeleteRole(code).equals(0));

                    // Assert
                    assertEquals(
                            HttpStatus.BAD_REQUEST,
                            exc.getStatusCode());
                    assertEquals(
                            "No se pudo realizar la restauracion del rol",
                            exc.getReason());
                    verify(roleRepository).existsByCodeAndSoftDeleteIsNotNull(code);
                    verify(roleRepository).restoreSoftDelete(code);
                }
            }
        }
    }
}
