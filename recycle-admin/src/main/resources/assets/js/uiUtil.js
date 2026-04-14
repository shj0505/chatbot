/**
 * UI 유틸리티
 * - 페이징 처리
 * - 정렬 처리
 * - 파일 업로드
 * - 테이블 체크박스 처리
 */
var uiUtil = {};

/**
 * 페이지 이동 (URL 파라미터 방식)
 */
uiUtil.goPage = function(page, size, sort) {
    const url = new URL(window.location.href);
    url.searchParams.set('page', page);
    if (size) url.searchParams.set('size', size);
    if (sort) url.searchParams.set('sort', sort);
    location.href = url.toString();
};

/**
 * 페이징 UI 생성 (Bootstrap 스타일)
 * @param {string} containerId - 페이징을 렌더링할 컨테이너 ID
 * @param {object} pageInfo - Spring Page 객체 정보
 * @param {function} moveHandler - 페이지 이동 핸들러
 */
uiUtil.renderPagination = function(containerId, pageInfo, moveHandler) {
    const $container = $('#' + containerId);
    if (!$container.length) return;

    const curPage = pageInfo.number || 0;
    const totalPages = pageInfo.totalPages || 0;
    const pageSize = 10; // 표시할 페이지 번호 개수

    if (totalPages === 0) {
        $container.empty();
        return;
    }

    let startPage = Math.floor(curPage / pageSize) * pageSize;
    let endPage = Math.min(startPage + pageSize - 1, totalPages - 1);

    let html = '<nav><ul class="pagination justify-content-center">';

    // 처음으로
    html += '<li class="page-item ' + (curPage === 0 ? 'disabled' : '') + '">';
    html += '<a class="page-link" href="#" data-page="0" aria-label="First">&laquo;</a></li>';

    // 이전
    html += '<li class="page-item ' + (curPage === 0 ? 'disabled' : '') + '">';
    html += '<a class="page-link" href="#" data-page="' + (curPage - 1) + '" aria-label="Previous">&lsaquo;</a></li>';

    // 페이지 번호들
    for (let i = startPage; i <= endPage; i++) {
        html += '<li class="page-item ' + (i === curPage ? 'active' : '') + '">';
        html += '<a class="page-link" href="#" data-page="' + i + '">' + (i + 1) + '</a></li>';
    }

    // 다음
    html += '<li class="page-item ' + (curPage >= totalPages - 1 ? 'disabled' : '') + '">';
    html += '<a class="page-link" href="#" data-page="' + (curPage + 1) + '" aria-label="Next">&rsaquo;</a></li>';

    // 마지막으로
    html += '<li class="page-item ' + (curPage >= totalPages - 1 ? 'disabled' : '') + '">';
    html += '<a class="page-link" href="#" data-page="' + (totalPages - 1) + '" aria-label="Last">&raquo;</a></li>';

    html += '</ul></nav>';

    $container.html(html);

    // 클릭 이벤트 바인딩
    $container.find('.page-link').on('click', function(e) {
        e.preventDefault();
        const $item = $(this).parent();
        if ($item.hasClass('disabled') || $item.hasClass('active')) return;

        const targetPage = parseInt($(this).data('page'));
        if (typeof moveHandler === 'function') {
            moveHandler(targetPage);
        } else {
            uiUtil.goPage(targetPage);
        }
    });
};

/**
 * 정렬 표시 및 이벤트 바인딩
 * @param {string} currentSort - 현재 정렬 조건 (예: "createdAt,DESC")
 * @param {function} sortHandler - 정렬 변경 핸들러
 */
uiUtil.initSorting = function(currentSort, sortHandler) {
    if (!currentSort) return;

    const sortParts = currentSort.split(',');
    const sortField = sortParts[0];
    const sortDir = sortParts[1] || 'DESC';

    $('.sortable').each(function() {
        const $this = $(this);
        const field = $this.data('sort-field');

        // 정렬 아이콘 제거
        $this.find('.sort-icon').remove();

        if (field === sortField) {
            // 현재 정렬 필드
            const icon = sortDir === 'DESC' ? 'bi-arrow-down' : 'bi-arrow-up';
            $this.append(' <i class="bi ' + icon + ' sort-icon"></i>');
            $this.addClass('text-primary');
        } else {
            $this.removeClass('text-primary');
        }

        // 클릭 이벤트
        $this.off('click').on('click', function() {
            let newSort;
            if (field === sortField) {
                // 같은 필드 클릭 시 방향 전환
                newSort = field + ',' + (sortDir === 'DESC' ? 'ASC' : 'DESC');
            } else {
                // 다른 필드 클릭 시 DESC로 시작
                newSort = field + ',DESC';
            }

            if (typeof sortHandler === 'function') {
                sortHandler(newSort);
            } else {
                uiUtil.goPage(0, null, newSort);
            }
        });

        $this.css('cursor', 'pointer');
    });
};

/**
 * 테이블 전체 선택 체크박스
 * @param {string} allCheckId - 전체 선택 체크박스 ID
 * @param {string} itemCheckName - 개별 체크박스 name
 */
uiUtil.initCheckAll = function(allCheckId, itemCheckName) {
    const $allCheck = $('#' + allCheckId);
    const $itemChecks = $('input[name="' + itemCheckName + '"]');

    // 전체 선택
    $allCheck.on('change', function() {
        $itemChecks.prop('checked', this.checked);
    });

    // 개별 선택 시 전체 선택 상태 업데이트
    $itemChecks.on('change', function() {
        const allChecked = $itemChecks.length === $itemChecks.filter(':checked').length;
        $allCheck.prop('checked', allChecked);
    });
};

/**
 * 선택된 체크박스 값 배열로 반환
 * @param {string} checkName - 체크박스 name
 * @returns {array}
 */
uiUtil.getCheckedValues = function(checkName) {
    const values = [];
    $('input[name="' + checkName + '"]:checked').each(function() {
        values.push($(this).val());
    });
    return values;
};

/**
 * 공용 ajax 파일 업로드 함수
 * @param {string} fileUploadType - FileUploadType name
 * @param {element} input - file input 객체
 */
uiUtil.uploadFile = function(fileUploadType, input) {
    if (!fileUploadType) {
        alert('fileUploadType 을 명시해야 uiUtil.uploadFile 메서드를 실행할 수 있습니다.');
        return;
    }

    const inputGroup = $(input).parent('.input-group');
    if (!inputGroup.length) {
        alert(input.name + ' 앨리먼트의 부모가 input-group 클래스를 가져야 uiUtil.uploadFile 메서드를 실행할 수 있습니다.');
        return;
    }

    let formData = new FormData();
    formData.append('file', input.files[0]);

    // fileUploadType 을 formData 에 append 한다.
    formData.append('reqVO', new Blob([JSON.stringify({
        fileUploadType: fileUploadType
    })], { type: "application/json" }));

    $.ajax({
        method: 'POST',
        url: '/api/file/create',
        data: formData,
        contentType: false,
        processData: false,
        enctype: 'multipart/form-data',
        beforeSend: function(xhr) {
            xhr.setRequestHeader(
                $("meta[name='_csrf_header']").attr("content"),
                $("meta[name='_csrf']").attr("content"));
        },
        success: function(res) {
            console.log(res);

            // 에러 메세지가 있었다면 초기화
            $(input).removeClass('is-invalid');
            inputGroup.find('.invalid-feedback').text('');

            // 기존 mappingId 가 있다면 초기화
            inputGroup.find('input[name=fileMappingId]').remove();

            // 신규 mappingId 추가
            inputGroup.append('<input type="hidden" name="fileMappingId" value="' + res.id + '"/>');

            // 업로드 파일 정보 보이기
            uiUtil.showFileInfo(input, res, $(input).attr('accept') === 'image/*');
        },
        statusCode: {
            // 실패 - validation fail
            422: function(res) {
                const resJson = res.responseJSON;
                $(input).parent().find('.invalid-feedback').text(resJson.message);
                $(input).addClass('is-invalid');
            }
        }
    });
};

/**
 * 업로드 파일정보 보여주기
 * @param {element} input - file input 앨리먼트
 * @param {object} uploadFile - 업로드 파일 정보
 * @param {boolean} showImg - 미리보기 이미지 노출 여부
 */
uiUtil.showFileInfo = function(input, uploadFile, showImg) {
    const inputGroup = $(input).parent('.input-group');
    if (!inputGroup.length) {
        alert(input.name + ' 앨리먼트의 부모가 input-group 클래스를 가져야 showFileInfo 메서드를 실행할 수 있습니다.');
        return;
    }

    inputGroup.find('.fileInfo').remove();

    inputGroup.append(
        '<div class="fileInfo row w-100 text-muted fw-normal" style="display: none">' +
        '<img src="' + (showImg ? uploadFile.referURL : '') + '" class="w-75 mt-3 mb-3"/>' +
        '<ul class="row" style="margin-left: 10px;">' +
        '<li class="name">파일명 - <a href="' + uploadFile.attachmentURL + '">' + uploadFile.name + '</a></li>' +
        '<li class="originName">원본 파일명 (' + uploadFile.originName + ')</li>' +
        '<li class="fileLength">' + Math.ceil(uploadFile.fileLength / 1024) + 'KB</li>' +
        '<li class="id">File ID (' + uploadFile.id + ')<span class="btn-sm btn-link fw-bold resetFile" style="cursor:pointer;">삭제</span></li>' +
        '</ul>' +
        '</div>'
    );

    const fileInfo = inputGroup.find('.fileInfo');
    if (!showImg) {
        fileInfo.find('img').remove();
    }

    // 파일 삭제 함수 정의
    inputGroup.find('.resetFile').on('click', function() {
        let fileInput = inputGroup.find('input[type=file]');
        fileInput.replaceWith(
            '<input type="file" ' +
            'id="' + fileInput.attr('id') + '" ' +
            'class="' + fileInput.attr('class') + '" ' +
            'accept="' + fileInput.attr('accept') + '" ' +
            'name="' + fileInput.attr('name') + '" ' +
            'onchange="' + fileInput.attr('onchange') + '">'
        );

        inputGroup.find('input[name=fileMappingId]').remove();
        const fileInfoToRemove = inputGroup.find('.fileInfo');
        fileInfoToRemove.fadeOut(function() {
            fileInfoToRemove.remove();
        });

        return false;
    });

    fileInfo.fadeIn();
};

/**
 * 모달 유틸리티
 */
uiUtil.modal = {
    /**
     * Bootstrap 모달 열기
     * @param {string} modalId - 모달 ID
     */
    show: function(modalId) {
        const modalEl = document.getElementById(modalId);
        if (modalEl) {
            const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
            modal.show();
        }
    },

    /**
     * Bootstrap 모달 닫기
     * @param {string} modalId - 모달 ID
     */
    hide: function(modalId) {
        const modalEl = document.getElementById(modalId);
        if (modalEl) {
            const modal = bootstrap.Modal.getInstance(modalEl);
            if (modal) {
                modal.hide();
            }
        }
    },

    /**
     * 모달 폼 초기화
     * @param {string} modalId - 모달 ID
     */
    reset: function(modalId) {
        const $modal = $('#' + modalId);
        $modal.find('form')[0]?.reset();
        $modal.find('.is-invalid').removeClass('is-invalid');
        $modal.find('.invalid-feedback').text('');
    }
};

/**
 * 테이블 행 클릭 시 상세 페이지 이동
 * @param {string} tableId - 테이블 ID
 * @param {string} baseUrl - 기본 URL
 */
uiUtil.initRowClick = function(tableId, baseUrl) {
    $('#' + tableId + ' tbody tr[data-id]').on('click', function(e) {
        // 체크박스나 버튼 클릭은 제외
        if ($(e.target).is('input, button, a, i')) return;

        const id = $(this).data('id');
        if (id) {
            location.href = baseUrl + '/' + id;
        }
    }).css('cursor', 'pointer');
};

/**
 * 검색 폼 초기화
 * @param {string} formId - 폼 ID
 */
uiUtil.resetSearchForm = function(formId) {
    const $form = $('#' + formId);
    $form[0].reset();
    $form.find('select').val('');
    // 페이지 새로고침
    const url = new URL(window.location.href);
    url.search = '';
    location.href = url.toString();
};

/**
 * 엑셀 다운로드
 * @param {string} url - 엑셀 다운로드 URL
 * @param {object} params - 파라미터
 */
uiUtil.downloadExcel = function(url, params) {
    const form = document.createElement('form');
    form.method = 'GET';
    form.action = url;

    if (params) {
        Object.keys(params).forEach(function(key) {
            if (params[key] !== null && params[key] !== undefined && params[key] !== '') {
                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = key;
                input.value = params[key];
                form.appendChild(input);
            }
        });
    }

    document.body.appendChild(form);
    form.submit();
    document.body.removeChild(form);
};

/**
 * UI 단의 sort를 JPA pageable이 인식할 수 있는 정렬값으로 변경
 * createdAt: DESC => createdAt,DESC
 * @param {string} sort
 * @returns {string}
 */
uiUtil.convertToPageableSortValue = function(sort) {
    if (!sort) return '';
    // "UNSORTED" 또는 유효하지 않은 정렬값 처리
    if (sort === 'UNSORTED' || sort.indexOf(':') === -1 && sort.indexOf(',') === -1) {
        return '';
    }
    sort = sort.replace(',', ':');
    const parsedSort = sort.split(':');
    const field = parsedSort[0] ? parsedSort[0].trim() : '';
    const direction = parsedSort[1] ? parsedSort[1].trim() : 'DESC';
    // 필드명이 없거나 undefined인 경우 빈 문자열 반환
    if (!field || field === 'undefined' || field === 'UNSORTED') {
        return '';
    }
    return field + ',' + direction;
};

/**
 * 목록 정렬 표기 및 갱신 기능 적용 - .order-able CSS class 기반으로 동작
 * @param {number} pageSize - 페이지 사이즈
 * @param {string} sort - 현재 정렬 조건 (예: "createdAt: DESC")
 */
uiUtil.applyListSortNotation = function(pageSize, sort) {
    if (!sort || sort === 'UNSORTED') return;

    let curSortField = sort.split(':')[0].trim();
    let curSortDir = sort.split(':')[1] ? sort.split(':')[1].trim() : 'DESC';

    // UNSORTED이거나 유효하지 않은 필드인 경우 무시
    if (!curSortField || curSortField === 'UNSORTED' || curSortField === 'undefined') return;

    $('.order-able').each(function(i, el) {
        const $el = $(el);
        const sortField = $el.data('sort-field');

        // 정렬 아이콘 제거
        $el.parent().find('.sort-icon').remove();

        // 현재 sort 조건과 동일한 칼럼일 경우
        if (sortField === curSortField) {
            const icon = curSortDir === 'DESC' ? 'bi-arrow-down-circle-fill' : 'bi-arrow-up-circle-fill';
            $el.parent().append('<i class="bi ' + icon + ' ms-1 sort-icon"></i>');
            $el.css('color', 'black');

            $el.off('click').on('click', function() {
                uiUtil.goPageable(0, pageSize, curSortField, curSortDir === 'DESC' ? 'ASC' : 'DESC');
                return false;
            });
        } else {
            $el.off('click').on('click', function() {
                uiUtil.goPageable(0, pageSize, sortField, 'DESC');
                return false;
            });
        }

        $el.css('cursor', 'pointer');
    });
};

/**
 * 페이지 이동 (Pageable 파라미터 방식)
 * @param {number} page - 페이지 번호
 * @param {number} size - 페이지 사이즈
 * @param {string} orderBy - 정렬 필드
 * @param {string} orderDir - 정렬 방향
 */
uiUtil.goPageable = function(page, size, orderBy, orderDir) {
    const url = new URL(window.location.href);
    url.searchParams.set('page', page);
    if (size) url.searchParams.set('pageSize', size);
    if (orderBy) url.searchParams.set('orderBy', orderBy);
    if (orderDir) url.searchParams.set('orderDir', orderDir);
    location.href = url.toString();
};

/**
 * 파일 참조 URL 생성
 * @param {string} referType - 참조 타입 ('inline' | 'attachment')
 * @param {object} uploadFile - 업로드 파일 정보 객체
 * @returns {string} 파일 참조 URL
 */
uiUtil.getFileReferURL = function(referType, uploadFile) {
    if (!uploadFile) return '';
    const storageType = uploadFile.type ? uploadFile.type.fileStorageType : 'LOCAL';
    switch (referType) {
        case 'inline':
            if (storageType === 'S3') {
                return (typeof S3URL !== 'undefined' ? S3URL : '') + uploadFile.path + '/' + uploadFile.name;
            } else if (storageType === 'LOCAL') {
                return '/content-disposition/inline' + uploadFile.path + '/' + uploadFile.name;
            }
            break;
        case 'attachment':
            return '/content-disposition/attachment/' + uploadFile.id;
    }
    return '';
};

/**
 * 정렬 변경 UI 구성 함수 (jQuery UI sortable 기반)
 */
uiUtil.sortable = (function() {
    let orderNoRange = [];
    let idRange = [];
    let updateData = [];
    let updateFunc;

    function _init(parentSelector, handleSelector, conditionCheckFunc, initSortFunc, _updateFunc) {
        $(parentSelector).sortable({
            axis: 'y',
            handle: handleSelector,
            opacity: 0.5,
            start: function(e, ui) {
                if (!conditionCheckFunc()) {
                    if (confirm('Sorting 을 하려면 우선 정렬번호 순으로 정렬되어야 합니다. 정렬 조건을 변경하시겠습니까?')) {
                        initSortFunc();
                    }
                }
                ui.placeholder.height(ui.item.height());
                ui.placeholder.css({ 'background': '#eee', 'visibility': 'visible' });
            },
            update: function(event, ui) {
                _order(parentSelector);
            }
        });
        updateFunc = _updateFunc;
    }

    function _order(parentSelector) {
        orderNoRange = [];
        idRange = [];
        updateData = [];
        let children = $(parentSelector).children();
        children.each(function(idx, elem) {
            orderNoRange.push($(elem).data('order-no'));
            idRange.push($(elem).data('id'));
        });
        $(idRange).each(function(idx, id) {
            updateData.push({ 'id': id, 'orderNo': Math.max(...orderNoRange) - idx });
        });
    }

    function _update() {
        if (!updateData || updateData.length === 0) {
            alert('저장할 변경내역이 없습니다.');
            return;
        }
        updateFunc(updateData);
    }

    return {
        init: _init,
        update: _update
    };
})();

/**
 * HTML escape 처리된 문자열을 unescape 처리 후 반환
 * @param {string} escapedText - HTML escape 처리된 텍스트
 * @returns {string} unescape 처리된 텍스트
 */
uiUtil.unescapeHtml = function(escapedText) {
    let str = escapedText || '';
    str = str.replace(/&lt;/g, "<");
    str = str.replace(/&gt;/g, ">");
    str = str.replace(/&nbsp;/g, " ");
    str = str.replace(/&quot;/g, "\"");
    str = str.replace(/&apos;/g, "\'");
    str = str.replace(/&#39;/g, "\'");
    str = str.replace(/&rsquo;/g, "'");
    str = str.replace(/&amp;/g, "&");
    return str;
};

/**
 * 줄바꿈 문자를 <br/> 태그로 변환
 * @param {string} contents - 변환할 문자열
 * @returns {string} 변환된 문자열
 */
uiUtil.lineSeparatorToBr = function(contents) {
    return contents ? contents.replaceAll('\r\n', '<br/>') : '';
};

/**
 * Audit 정보 표시 (생성자, 생성일, 수정자, 수정일)
 * @param {string} auditItem - 감사 대상 항목명
 * @param {string} createdBy - 생성자
 * @param {string} createdAt - 생성일
 * @param {string} updatedBy - 수정자
 * @param {string} updatedAt - 수정일
 */
function showAudit(auditItem, createdBy, createdAt, updatedBy, updatedAt) {
    const audit = $('.audit-area');
    audit.find('.audit-target').text(uiUtil.unescapeHtml(auditItem || ''));
    audit.find('.createdBy').text(uiUtil.unescapeHtml(createdBy || ''));
    audit.find('.createdAt').text(createdAt || '');
    audit.find('.updatedBy').text(uiUtil.unescapeHtml(updatedBy || ''));
    audit.find('.updatedAt').text(updatedAt || '');
    audit.removeAttr('style');
    audit.fadeOut(0);
    audit.fadeIn(800);
}

/**
 * 페이징 처리 (URL 파라미터 방식 - 서버 렌더링 페이지용)
 * @param {number} page - 페이지 번호
 * @param {number} size - 페이지 크기
 * @param {string} sort - 정렬 조건
 */
function goPageable(page, size, sort) {
    const url = new URL(window.location.href);
    url.searchParams.set('page', page);
    url.searchParams.set('size', size);
    url.searchParams.set('sort', uiUtil.convertToPageableSortValue(sort));
    location.href = url.toString();
}
