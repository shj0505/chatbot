package app.recycle.support.config;

import app.recycle.domain.admin.Admin;
import app.recycle.domain.admin.AdminRepository;
import app.recycle.domain.admin.AdminRole;
import app.recycle.domain.admin.AdminRoleRepository;
import app.recycle.domain.privilege.Privilege;
import app.recycle.domain.privilege.PrivilegeRepository;
import app.recycle.domain.role.Role;
import app.recycle.domain.role.RolePrivilege;
import app.recycle.domain.role.RolePrivilegeRepository;
import app.recycle.domain.role.RoleRepository;
import app.recycle.domain.uicode.UICode;
import app.recycle.domain.uicode.UICodeRepository;
import app.recycle.domain.uri.Uri;
import app.recycle.domain.uri.UriRepository;
import app.recycle.domain.uri.UriRole;
import app.recycle.domain.uri.UriRoleRepository;
import app.recycle.core.enums.AppType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AdminRepository adminRepository;
    private final AdminRoleRepository adminRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePrivilegeRepository rolePrivilegeRepository;
    private final PrivilegeRepository privilegeRepository;
    private final UriRepository uriRepository;
    private final UriRoleRepository uriRoleRepository;
    private final UICodeRepository uiCodeRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.initData.core:false}")
    private boolean isCoreDataRequired;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!isCoreDataRequired) return;

        log.info("Initializing core data...");

        // 1. Privilege 생성
        initPrivileges();

        // 2. Role 생성
        initRoles();

        // 3. Admin 생성
        initAdmins();

        // 4. URI Admin 메뉴 생성
        initUriAdmin();

        // 5. URI Front 메뉴 생성
        initUriFront();

        // 6. UI Code 생성
        initUICode();

        // 7. 챗봇 관리 메뉴 생성
        initUriChatbot();

        log.info("Core data initialization completed.");
    }

    private void initPrivileges() {
        if (privilegeRepository.findById("ADMIN_API").isEmpty()) {
            privilegeRepository.save(new Privilege("ADMIN_API", "ADMIN API 이용 권한", AppType.ADMIN, 0));
            log.info("Created privilege: ADMIN_API");
        }
        if (privilegeRepository.findById("ADMIN_ACCESS").isEmpty()) {
            privilegeRepository.save(new Privilege("ADMIN_ACCESS", "ADMIN 사이트 접근 권한", AppType.ADMIN, 1));
            log.info("Created privilege: ADMIN_ACCESS");
        }
        // Front 권한 추가
        if (privilegeRepository.findById("FRONT_API").isEmpty()) {
            privilegeRepository.save(new Privilege("FRONT_API", "Front API 사용권한", AppType.FRONT, 0));
            log.info("Created privilege: FRONT_API");
        }
        if (privilegeRepository.findById("FRONT_ACCESS").isEmpty()) {
            privilegeRepository.save(new Privilege("FRONT_ACCESS", "Front 사이트 접근 권한", AppType.FRONT, 1));
            log.info("Created privilege: FRONT_ACCESS");
        }
    }

    private void initRoles() {
        Privilege apiPrivilege = privilegeRepository.findById("ADMIN_API").orElse(null);
        Privilege accessPrivilege = privilegeRepository.findById("ADMIN_ACCESS").orElse(null);

        createRoleIfNotExists("ROLE_SUPER", "SUPER 관리자", AppType.ADMIN, 0, List.of(apiPrivilege, accessPrivilege));
        createRoleIfNotExists("ROLE_MANAGER", "매니저", AppType.ADMIN, 1, List.of(apiPrivilege, accessPrivilege));
        createRoleIfNotExists("ROLE_STAFF", "스텝", AppType.ADMIN, 2, List.of(apiPrivilege, accessPrivilege));

        // Front 역할 추가
        Privilege frontApiPrivilege = privilegeRepository.findById("FRONT_API").orElse(null);
        Privilege frontAccessPrivilege = privilegeRepository.findById("FRONT_ACCESS").orElse(null);
        createRoleIfNotExists("ROLE_GENERAL", "일반 사용자", AppType.FRONT, 0, List.of(frontApiPrivilege, frontAccessPrivilege));
    }

    private void createRoleIfNotExists(String roleId, String description, AppType appType, int orderNo, List<Privilege> privileges) {
        if (roleRepository.findById(roleId).isEmpty()) {
            Role role = roleRepository.save(new Role(roleId, description, appType, orderNo));
            log.info("Created role: {}", roleId);

            for (Privilege privilege : privileges) {
                if (privilege != null) {
                    RolePrivilege rp = new RolePrivilege(UUID.randomUUID().toString(), role, privilege);
                    rolePrivilegeRepository.save(rp);
                }
            }
        }
    }

    private void initAdmins() {
        createAdminIfNotExists("recycle-super", "recycle1@#$", "super@framework.org", "ROLE_SUPER");
        createAdminIfNotExists("recycle-manager", "manager1@#$", "manager@framework.org", "ROLE_MANAGER");
        createAdminIfNotExists("recycle-staff", "staff1@#$", "staff@framework.org", "ROLE_STAFF");
    }

    private void createAdminIfNotExists(String loginId, String password, String email, String roleId) {
        if (adminRepository.findByLoginId(loginId).isEmpty()) {
            Admin admin = new Admin();
            admin.setId(UUID.randomUUID().toString());
            admin.setLoginId(loginId);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setNickname(loginId);
            admin.setEmail(email);
            admin.setPasswordChangedAt(LocalDate.now());
            admin.setPasswordUpdatedAt(java.time.LocalDateTime.now());
            admin.setAccountDisabled(false);
            admin.setLoginFailCount(0);
            admin.setAccountLock(false);

            Admin savedAdmin = adminRepository.save(admin);

            Role role = roleRepository.findById(roleId).orElse(null);
            if (role != null) {
                AdminRole ar = new AdminRole(UUID.randomUUID().toString(), savedAdmin, role);
                adminRoleRepository.save(ar);
            }

            log.info("Created admin: {} / {}", loginId, password);
        }
    }

    // ==================== URI Admin 메뉴 초기화 ====================
    private void initUriAdmin() {
        // 이미 URI가 존재하면 건너뜀
        if (uriRepository.findById("uri.admin").isPresent()) {
            log.info("ADMIN URIs already exist, skipping...");
            return;
        }

        final String ADMIN = "uri.admin";

        final String ADMIN_SETTINGS = "uri.admin.settings";
        final String ADMIN_SETTINGS_ADMIN_GROUP = "uri.admin.settings.admins.group";
        final String ADMIN_SETTINGS_ADMIN = "uri.admin.settings.admins";
        final String ADMIN_SETTINGS_ADMIN_CREATE = "uri.admin.settings.admins.create";
        final String ADMIN_SETTINGS_ADMIN_UPDATE = "uri.admin.settings.admins.update.{{pathVar}}";
        final String ADMIN_SETTINGS_ADMIN_DELETE = "uri.admin.settings.admins.delete";
        final String ADMIN_SETTINGS_ADMIN_EXCEL = "uri.admin.settings.admins.excel";
        final String ADMIN_SETTINGS_ADMIN_ROLE = "uri.admin.settings.adminRoles";
        final String ADMIN_SETTINGS_ADMIN_PRIVILEGE = "uri.admin.settings.adminPrivilege";

        final String ADMIN_SETTINGS_USER_GROUP = "uri.admin.settings.user.group";
        final String ADMIN_SETTINGS_USER = "uri.admin.settings.user";
        final String ADMIN_SETTINGS_USER_UPDATE = "uri.admin.settings.user.update";
        final String ADMIN_SETTINGS_USER_ROLE = "uri.admin.settings.user.role";
        final String ADMIN_SETTINGS_USER_PRIVILEGE = "uri.admin.settings.user.privilege";

        final String ADMIN_SETTINGS_URI_ADMIN = "uri.admin.settings.uri.admin";
        final String ADMIN_SETTINGS_URI_FRONT = "uri.admin.settings.uri.front";
        final String ADMIN_SETTINGS_CODE = "uri.admin.settings.uicode";

        final String ADMIN_SETTINGS_OPERATION_LOG = "uri.admin.settings.operationLog";
        final String ADMIN_SETTINGS_OPERATION_LOG_UPDATE = "uri.admin.settings.operationLog.{{pathVar}}";
        final String ADMIN_SETTINGS_OPERATION_LOG_EXCEL = "uri.admin.settings.operationLog.excel";

        int order = 0;

        // 최상위
        appendURI(ADMIN, null, order++, "메인", "/", true, Set.of("ROLE_SUPER", "ROLE_MANAGER", "ROLE_STAFF"));

        // 1 depth
        appendURI(ADMIN_SETTINGS, ADMIN, order++, "Settings", "/true", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // Settings > 관리자 & 역할
        appendURI(ADMIN_SETTINGS_ADMIN_GROUP, ADMIN_SETTINGS, order++, "관리자 & 역할", "/settings/adminGroup", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN, ADMIN_SETTINGS_ADMIN_GROUP, order++, "관리자 목록", "/settings/admins", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_CREATE, ADMIN_SETTINGS_ADMIN, order++, "관리자 등록", "/settings/admins/create", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_DELETE, ADMIN_SETTINGS_ADMIN, order++, "관리자 삭제", "/settings/admins/delete", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_UPDATE, ADMIN_SETTINGS_ADMIN, order++, "관리자 수정", "/settings/admins/update/{{pathVar}}", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_EXCEL, ADMIN_SETTINGS_ADMIN, order++, "관리자 엑셀 다운로드", "/settings/admins/excel", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_ROLE, ADMIN_SETTINGS_ADMIN_GROUP, order++, "관리자 역할", "/settings/adminRoles", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_ADMIN_PRIVILEGE, ADMIN_SETTINGS_ADMIN_GROUP, order++, "관리자 권한", "/settings/adminPrivilege", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // Settings > 사용자 & 역할
        appendURI(ADMIN_SETTINGS_USER_GROUP, ADMIN_SETTINGS, order++, "사용자 & 역할", "/settings/userGroup", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_USER, ADMIN_SETTINGS_USER_GROUP, order++, "사용자 목록", "/settings/users", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_USER_UPDATE, ADMIN_SETTINGS_USER, order++, "사용자 수정", "/settings/users/{{pathVar}}", false, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_USER_ROLE, ADMIN_SETTINGS_USER_GROUP, order++, "사용자 역할", "/settings/userRoles", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_USER_PRIVILEGE, ADMIN_SETTINGS_USER_GROUP, order++, "사용자 권한", "/settings/userPrivilege", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // Settings > API Client 관리
        final String ADMIN_SETTINGS_APICLIENT_GROUP = "uri.admin.settings.apiclient.group";
        final String ADMIN_SETTINGS_APICLIENT = "uri.admin.settings.apiclient";
        final String ADMIN_SETTINGS_APICLIENT_CREATE = "uri.admin.settings.apiclient.create";
        final String ADMIN_SETTINGS_APICLIENT_UPDATE = "uri.admin.settings.apiclient.update.{{pathVar}}";
        final String ADMIN_SETTINGS_APIAUDITLOG = "uri.admin.settings.apiauditlog";

        appendURI(ADMIN_SETTINGS_APICLIENT_GROUP, ADMIN_SETTINGS, order++, "API Client 관리", "/settings/apiClientGroup", true, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_APICLIENT, ADMIN_SETTINGS_APICLIENT_GROUP, order++, "API Client 목록", "/settings/apiclients", true, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_APICLIENT_CREATE, ADMIN_SETTINGS_APICLIENT, order++, "API Client 등록", "/settings/apiclients/create", false, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_APICLIENT_UPDATE, ADMIN_SETTINGS_APICLIENT, order++, "API Client 수정", "/settings/apiclients/{{pathVar}}", false, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_APIAUDITLOG, ADMIN_SETTINGS_APICLIENT_GROUP, order++, "API Audit Log", "/settings/apiauditlogs", true, Set.of("ROLE_SUPER"));

        // Settings > URI 관리
        appendURI(ADMIN_SETTINGS_URI_ADMIN, ADMIN_SETTINGS, order++, "URI 관리 (관리자)", "/settings/uri/ADMIN", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_URI_FRONT, ADMIN_SETTINGS, order++, "URI 관리 (FRONT)", "/settings/uri/FRONT", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI(ADMIN_SETTINGS_CODE, ADMIN_SETTINGS, order++, "UI 코드 (공통코드)", "/settings/uicode", true, Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // Settings > Operation Log
        appendURI(ADMIN_SETTINGS_OPERATION_LOG, ADMIN_SETTINGS, order++, "Operation Log (수행로그)", "/analysis/operationlog", true, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_OPERATION_LOG_UPDATE, ADMIN_SETTINGS_OPERATION_LOG, order++, "수행로그 상세", "/analysis/operationlog/{{pathVar}}", false, Set.of("ROLE_SUPER"));
        appendURI(ADMIN_SETTINGS_OPERATION_LOG_EXCEL, ADMIN_SETTINGS_OPERATION_LOG, order++, "수행로그 Excel", "/analysis/operationlog/excel", false, Set.of("ROLE_SUPER"));

        log.info("Created ADMIN URI menu structure");
    }

    private void appendURI(String id, String parentId, int orderNo, String text, String uri, boolean showOnNavi, Set<String> roleIds) {
        appendURI(AppType.ADMIN, id, parentId, orderNo, text, uri, showOnNavi, roleIds);
    }

    private void appendURI(AppType appType, String id, String parentId, int orderNo, String text, String uri, boolean showOnNavi, Set<String> roleIds) {
        Uri uriEntity = new Uri(id, appType, parentId, orderNo, text, uri, showOnNavi, text, text, null, null, null, null);
        uriRepository.save(uriEntity);

        if (roleIds != null) {
            for (String roleId : roleIds) {
                Role role = roleRepository.findById(roleId).orElse(null);
                if (role != null) {
                    UriRole uriRole = new UriRole(UUID.randomUUID().toString(), uriEntity, role);
                    uriRoleRepository.save(uriRole);
                }
            }
        }
    }

    // ==================== URI 챗봇 관리 메뉴 초기화 ====================
    private void initUriChatbot() {
        if (uriRepository.findById("uri.admin.chatbot").isPresent()) {
            log.info("Chatbot URIs already exist, skipping...");
            return;
        }

        final String ADMIN = "uri.admin";
        final String CHATBOT = "uri.admin.chatbot";

        int order = 100;

        // 챗봇 관리 (1-depth)
        appendURI(CHATBOT, ADMIN, order++, "챗봇 관리", "/chatbot", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER", "ROLE_STAFF"));

        // ADM_01 대화 내역 조회 (read-only)
        appendURI("uri.admin.chatbot.conversations", CHATBOT, order++, "대화 내역", "/admin/chatbotmessage/list", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER", "ROLE_STAFF"));

        // ADM_02 통계 대시보드 (read-only)
        appendURI("uri.admin.chatbot.stats", CHATBOT, order++, "통계 대시보드", "/chatbot/stats", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER", "ROLE_STAFF"));

        // ADM_03 API 실행 로그 (read-only)
        appendURI("uri.admin.chatbot.apilogs", CHATBOT, order++, "API 실행 로그", "/chatbot/apilogs", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // ADM_04 인텐트 관리 (CRUD)
        appendURI("uri.admin.chatbot.intents", CHATBOT, order++, "인텐트 관리", "/chatbot/intents", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.intents.create", "uri.admin.chatbot.intents", order++, "인텐트 등록", "/chatbot/intents/create", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.intents.update.{{pathVar}}", "uri.admin.chatbot.intents", order++, "인텐트 수정", "/chatbot/intents/{{pathVar}}", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // ADM_05 응답 문구 관리 (CRUD)
        appendURI("uri.admin.chatbot.scenarios", CHATBOT, order++, "응답 문구 관리", "/chatbot/scenarios", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.scenarios.create", "uri.admin.chatbot.scenarios", order++, "응답 문구 등록", "/chatbot/scenarios/create", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.scenarios.update.{{pathVar}}", "uri.admin.chatbot.scenarios", order++, "응답 문구 수정", "/chatbot/scenarios/{{pathVar}}", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // ADM_06 프롬프트 관리 (CRUD)
        appendURI("uri.admin.chatbot.prompts", CHATBOT, order++, "프롬프트 관리", "/chatbot/prompts", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.prompts.create", "uri.admin.chatbot.prompts", order++, "프롬프트 등록", "/chatbot/prompts/create", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.prompts.update.{{pathVar}}", "uri.admin.chatbot.prompts", order++, "프롬프트 수정", "/chatbot/prompts/{{pathVar}}", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        // ADM_07 라우팅 규칙 관리 (CRUD - 구현 예정)
        appendURI("uri.admin.chatbot.routingrules", CHATBOT, order++, "라우팅 규칙 관리", "/chatbot/routingrules", true,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.routingrules.create", "uri.admin.chatbot.routingrules", order++, "라우팅 규칙 등록", "/chatbot/routingrules/create", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));
        appendURI("uri.admin.chatbot.routingrules.update.{{pathVar}}", "uri.admin.chatbot.routingrules", order++, "라우팅 규칙 수정", "/chatbot/routingrules/{{pathVar}}", false,
                Set.of("ROLE_SUPER", "ROLE_MANAGER"));

        log.info("Created Chatbot URI menu structure");
    }

    // ==================== URI Front 메뉴 초기화 ====================
    private void initUriFront() {
        if (uriRepository.findById("uri.front").isPresent()) {
            log.info("FRONT URIs already exist, skipping...");
            return;
        }

        final String FRONT = "uri.front";
        int order = 0;

        // 최상위
        appendURI(AppType.FRONT, FRONT, null, order++, "프론트", "/", true, null);

        // 로그인
        appendURI(AppType.FRONT, FRONT + ".login", FRONT, order++, "로그인", "/login", false, null);

        // 회원가입
        appendURI(AppType.FRONT, FRONT + ".user.register", FRONT, order++, "회원가입", "/user/register", false, null);

        // 정보수정
        appendURI(AppType.FRONT, FRONT + ".user.info", FRONT, order++, "정보수정", "/user/info", false, Set.of("ROLE_GENERAL"));

        log.info("Created FRONT URI menu structure");
    }

    // ==================== UI Code 초기화 ====================
    private void initUICode() {
        final String UICODE = "code";
        final String UICODE_PAGEABLE = "code.pageable";
        final String UICODE_PAGEABLE_ROWS = "code.pageable.rows";

        if (uiCodeRepository.findById(UICODE).isEmpty()) {
            // root 노드 - code
            uiCodeRepository.save(new UICode(UICODE, null, null, "UI Code", "", null, true, null));

            // code - pageable
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE, UICODE, 0, "Pageable", "", null, true, null));

            // code - pageable - rows
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE_ROWS, UICODE_PAGEABLE, 0, "ROW 갯수", "", null, true, null));
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE_ROWS + ".10", UICODE_PAGEABLE_ROWS, 1, "10", "10", null, true, null));
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE_ROWS + ".20", UICODE_PAGEABLE_ROWS, 2, "20", "20", null, true, null));
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE_ROWS + ".50", UICODE_PAGEABLE_ROWS, 3, "50", "50", null, true, null));
            uiCodeRepository.save(new UICode(UICODE_PAGEABLE_ROWS + ".100", UICODE_PAGEABLE_ROWS, 4, "100", "100", null, true, null));

            log.info("Created UI Code data");
        }
    }
}
