package app.recycle.domain.operationlog;

import app.recycle.core.enums.AppType;
import app.recycle.core.util.ExcelUtil;
import app.recycle.domain.uicode.UICodeService;
import app.recycle.support.web.SearchRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Controller
@RequestMapping("/analysis/operationlog")
@RequiredArgsConstructor
public class OperationLogWebController {

    private final OperationLogService operationLogService;
    private final UICodeService uiCodeService;
    private final ExcelUtil excelUtil;

    @GetMapping
    public String list(@ModelAttribute("paramDto") SearchRequest paramDto, Model model) {
        // Build Specification for filtering
        Specification<OperationLog> spec = Specification.where(null);

        // Filter by AppType
        if (StringUtils.hasText(paramDto.getSearchAppType())) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("appType"), AppType.valueOf(paramDto.getSearchAppType())));
        }

        // Filter by OperationType
        if (StringUtils.hasText(paramDto.getSearchOperationType())) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("operationLogType"), OperationLogType.valueOf(paramDto.getSearchOperationType())));
        }

        // Filter by search field and value
        if (StringUtils.hasText(paramDto.getSearchField()) && StringUtils.hasText(paramDto.getSearchValue())) {
            String searchField = paramDto.getSearchField();
            String searchValue = "%" + paramDto.getSearchValue() + "%";

            switch (searchField) {
                case "id":
                    spec = spec.and((root, query, cb) ->
                            cb.like(root.get("id"), searchValue));
                    break;
                case "operatorId":
                    spec = spec.and((root, query, cb) ->
                            cb.like(root.get("createdBy"), searchValue));
                    break;
                case "targetId":
                    spec = spec.and((root, query, cb) ->
                            cb.like(root.get("targetId"), searchValue));
                    break;
            }
        }

        // Build Pageable
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (StringUtils.hasText(paramDto.getSort())) {
            String[] sortParts = paramDto.getSort().split(",");
            if (sortParts.length == 2) {
                String sortField = sortParts[0].trim();
                // "undefined", "UNSORTED", 빈 값 등 유효하지 않은 정렬 필드 무시
                if (StringUtils.hasText(sortField) && !sortField.equals("undefined") && !sortField.equals("UNSORTED")) {
                    Sort.Direction direction = "DESC".equalsIgnoreCase(sortParts[1])
                            ? Sort.Direction.DESC : Sort.Direction.ASC;
                    sort = Sort.by(direction, sortField);
                }
            }
        }

        Pageable pageable = PageRequest.of(paramDto.getPage(), paramDto.getSize(), sort);
        Page<OperationLog> listOutput = operationLogService.getLogs(spec, pageable);

        model.addAttribute("listOutput", listOutput);
        model.addAttribute("pageRows", uiCodeService.getChildCodes("code.pageable.rows"));

        return "operationLog/operationLogList";
    }

    @GetMapping("/excel")
    public void excel(HttpServletResponse response, @ModelAttribute("paramDto") SearchRequest paramDto) {
        // Build Specification for filtering (same as list method)
        Specification<OperationLog> spec = Specification.where(null);

        if (StringUtils.hasText(paramDto.getSearchAppType())) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("appType"), AppType.valueOf(paramDto.getSearchAppType())));
        }

        if (StringUtils.hasText(paramDto.getSearchOperationType())) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("operationLogType"), OperationLogType.valueOf(paramDto.getSearchOperationType())));
        }

        if (StringUtils.hasText(paramDto.getSearchField()) && StringUtils.hasText(paramDto.getSearchValue())) {
            String searchField = paramDto.getSearchField();
            String searchValue = "%" + paramDto.getSearchValue() + "%";

            switch (searchField) {
                case "id":
                    spec = spec.and((root, query, cb) -> cb.like(root.get("id"), searchValue));
                    break;
                case "operatorId":
                    spec = spec.and((root, query, cb) -> cb.like(root.get("createdBy"), searchValue));
                    break;
                case "targetId":
                    spec = spec.and((root, query, cb) -> cb.like(root.get("targetId"), searchValue));
                    break;
            }
        }

        // Get all matching records for excel (no pagination limit)
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE, sort);
        Page<OperationLog> listOutput = operationLogService.getLogs(spec, pageable);

        // Create Excel workbook
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("운영로그 목록");

        // Header row
        Row headerRow = sheet.createRow(0);
        excelUtil.createCells(headerRow, "로그 ID", "App Type", "Operation Type", "IP", "수행일", "수행자", "피수행자", "수행 내용");

        // Data rows
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        int rowNum = 1;
        for (OperationLog item : listOutput.getContent()) {
            Row row = sheet.createRow(rowNum++);
            excelUtil.createCells(
                    row,
                    item.getId(),
                    item.getAppType() != null ? item.getAppType().name() : "",
                    item.getOperationLogType() != null ? item.getOperationLogType().name() : "",
                    item.getIp(),
                    Optional.ofNullable(item.getCreatedAt())
                            .map(dt -> dt.format(formatter))
                            .orElse(""),
                    item.getCreatedBy(),
                    item.getTargetId(),
                    item.getTaskDesc()
            );
        }

        excelUtil.generateWithoutPassword(response, wb, "operation-logs");
    }
}
