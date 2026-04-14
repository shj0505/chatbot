package app.recycle.domain.privilege;

import app.recycle.core.enums.AppType;
import app.recycle.core.enums.SaveType;
import app.recycle.core.exception.AlreadyExistItemException;
import app.recycle.core.exception.ErrorCode;
import app.recycle.core.util.CommonUtil;
import app.recycle.domain.privilege.dto.PrivilegeRequest;
import app.recycle.domain.privilege.dto.PrivilegeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrivilegeService {

    private final PrivilegeRepository privilegeRepository;

    public List<PrivilegeResponse> findByAppType(AppType appType) {
        return privilegeRepository.findByAppTypeOrderByOrderNoAsc(appType)
                .stream()
                .map(PrivilegeResponse::from)
                .toList();
    }

    public List<PrivilegeResponse> getPrivilegesByAppType(AppType appType) {
        return findByAppType(appType);
    }

    public PrivilegeResponse findById(String id) {
        return privilegeRepository.findById(id)
                .map(PrivilegeResponse::from)
                .orElseThrow(() -> new IllegalArgumentException(ErrorCode.PRIVILEGE_NOT_FOUND.getMessage()));
    }

    @Transactional
    public void save(PrivilegeRequest request, SaveType saveType) {
        if (saveType == SaveType.CREATE) {
            if (privilegeRepository.existsById(request.getId())) {
                throw new AlreadyExistItemException(ErrorCode.PRIVILEGE_ALREADY_EXISTS);
            }
            Integer maxOrderNo = privilegeRepository.findMaxOrderNoByAppType(request.getAppType());
            Privilege privilege = new Privilege(
                    request.getId(),
                    request.getDescription(),
                    request.getAppType(),
                    maxOrderNo + 1
            );
            privilegeRepository.save(privilege);
        } else {
            Privilege privilege = privilegeRepository.findById(request.getId())
                    .orElseThrow(() -> new IllegalArgumentException(ErrorCode.PRIVILEGE_NOT_FOUND.getMessage()));
            privilege.setDescription(request.getDescription());
            privilege.setOrderNo(request.getOrderNo());
        }
    }

    @Transactional
    public void delete(String id) {
        privilegeRepository.softDeleteById(id, CommonUtil.getLoginUsername());
    }

    @Transactional
    public void updateOrder(List<String> ids) {
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            Privilege privilege = privilegeRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException(ErrorCode.PRIVILEGE_NOT_FOUND.getMessage()));
            privilege.setOrderNo(i + 1);
        }
    }
}
