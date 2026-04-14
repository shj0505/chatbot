package app.recycle.domain.user;

import app.recycle.domain.role.Role;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 사용자 목록 조회
     * GET /api/settings/users
     */
    @GetMapping("/api/settings/users")
    public ResponseEntity<Page<Map<String, Object>>> list(
            @RequestParam(required = false) String searchField,
            @RequestParam(required = false) String searchValue,
            @RequestParam(required = false) String searchRole,
            @PageableDefault(size = 20) Pageable pageable) {

        Specification<User> spec = buildSpecification(searchField, searchValue, searchRole);
        Page<Map<String, Object>> response = userService.getUsers(spec, pageable)
                .map(this::toSimpleUserResponse);

        return ResponseEntity.ok(response);
    }

    /**
     * 사용자 단건 조회
     * GET /api/settings/users/{id}
     */
    @GetMapping("/api/settings/users/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable String id) {
        return userService.getUser(id)
                .map(user -> ResponseEntity.ok(toUserDetailResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 사용자 정보 수정
     * PATCH /api/settings/users/update
     */
    @PatchMapping("/api/settings/users/update")
    public ResponseEntity<Map<String, Object>> update(
            @RequestParam String id,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Boolean accountDisabled,
            @RequestParam(required = false) Boolean accountLocked,
            @RequestParam(required = false) Integer loginFailCnt,
            @RequestParam(required = false) List<String> roles) {

        // 사용자 존재 확인
        User existingUser = userService.getUser(id).orElse(null);
        if (existingUser == null) {
            return ResponseEntity.notFound().build();
        }

        // 기본 정보 업데이트
        if (StringUtils.hasText(email)) {
            existingUser.setEmail(email);
        }
        if (accountDisabled != null) {
            existingUser.setAccountDisabled(accountDisabled);
        }
        if (accountLocked != null) {
            existingUser.setAccountLocked(accountLocked);
        }
        if (loginFailCnt != null) {
            existingUser.setLoginFailCnt(loginFailCnt);
        }

        // 사용자 정보 저장
        userService.update(existingUser);

        // 역할 업데이트
        if (roles != null && !roles.isEmpty()) {
            userService.updateRoles(id, roles);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("id", existingUser.getId());
        response.put("success", true);

        return ResponseEntity.ok(response);
    }

    /**
     * 사용자 삭제
     * DELETE /api/settings/users/remove
     */
    @DeleteMapping("/api/settings/users/remove")
    public ResponseEntity<Void> remove(@RequestParam List<String> ids) {
        userService.remove(ids);
        return ResponseEntity.noContent().build();
    }

    /**
     * 검색 조건 Specification 빌드
     */
    private Specification<User> buildSpecification(String searchField, String searchValue, String searchRole) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 검색 필드/값 조건
            if (StringUtils.hasText(searchField) && StringUtils.hasText(searchValue)) {
                switch (searchField) {
                    case "id" -> predicates.add(cb.like(root.get("id"), "%" + searchValue + "%"));
                    case "email" -> predicates.add(cb.like(root.get("email"), "%" + searchValue + "%"));
                }
            }

            // 역할 조건
            if (StringUtils.hasText(searchRole)) {
                Join<User, UserRole> userRoleJoin = root.join("userRoles", JoinType.INNER);
                Join<UserRole, Role> roleJoin = userRoleJoin.join("role", JoinType.INNER);
                predicates.add(cb.equal(roleJoin.get("id"), searchRole));
            }

            // 중복 제거
            query.distinct(true);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * 목록용 사용자 응답 변환 (간소화 - roles 제외)
     */
    private Map<String, Object> toSimpleUserResponse(User user) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("email", user.getEmail());
        response.put("nickname", user.getNickname());
        response.put("signUpType", user.getSignUpType() != null ? user.getSignUpType().name() : "");
        response.put("accountDisabled", user.getAccountDisabled());
        response.put("accountLocked", user.getAccountLocked());
        response.put("loginFailCnt", user.getLoginFailCnt());
        response.put("createdAt", user.getCreatedAt());
        response.put("createdBy", user.getCreatedBy());
        return response;
    }

    /**
     * 상세용 사용자 응답 변환 (roles 포함)
     */
    private Map<String, Object> toUserResponse(User user) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("email", user.getEmail());
        response.put("nickname", user.getNickname());
        response.put("signUpType", user.getSignUpType() != null ? user.getSignUpType().name() : "");
        response.put("accountDisabled", user.getAccountDisabled());
        response.put("accountLocked", user.getAccountLocked());
        response.put("loginFailCnt", user.getLoginFailCnt());
        response.put("createdAt", user.getCreatedAt());
        response.put("createdBy", user.getCreatedBy());

        // roles 정보 추가
        List<Map<String, Object>> roles = new ArrayList<>();
        if (user.getUserRoles() != null) {
            roles = user.getUserRoles().stream()
                    .map(ur -> {
                        Map<String, Object> roleMap = new HashMap<>();
                        roleMap.put("id", ur.getRole().getId());
                        return roleMap;
                    })
                    .collect(Collectors.toList());
        }
        response.put("roles", roles);

        return response;
    }

    /**
     * 상세용 사용자 응답 변환
     */
    private Map<String, Object> toUserDetailResponse(User user) {
        Map<String, Object> response = toUserResponse(user);
        response.put("updatedAt", user.getUpdatedAt());
        response.put("updatedBy", user.getUpdatedBy());
        return response;
    }
}
