/**
 * 공통 유틸리티
 * - rc 네임스페이스
 * - logger
 * - formControl.init 자동 호출
 */
var rc = {
    isReturn: false
};

rc.logger = {};
rc.form = {};
rc.util = {};

/**
 * Logger - 로그 레벨에 따른 콘솔 출력
 */
rc.logger.debug = function(message, el) {
    console.log('[DEBUG] ' + message, el || '');
};

rc.logger.info = function(message, el) {
    console.info('[INFO] ' + message, el || '');
};

rc.logger.warn = function(message, el) {
    console.warn('[WARN] ' + message, el || '');
};

rc.logger.error = function(message, el) {
    console.error('[ERROR] ' + message, el || '');
};

/**
 * Form 에러 초기화
 */
rc.form.errorInit = function(formSelector) {
    const $form = $(formSelector);
    if ($form.length > 0) {
        $form.find('.is-invalid').removeClass('is-invalid');
        $form.find('.invalid-feedback').text('');
    }
};

/**
 * Form 에러 표시
 */
rc.form.showErrors = function(errors) {
    if (!errors) return;

    let fieldErrors = Array.isArray(errors) ? errors : (errors.fieldErrors || [errors]);

    fieldErrors.forEach(function(error) {
        const fieldName = error.field;
        const message = error.defaultMessage || error.message;
        const $field = $('[name="' + fieldName + '"]');

        if ($field.length > 0) {
            $field.addClass('is-invalid');
            let $feedback = $field.siblings('.invalid-feedback');
            if ($feedback.length === 0) {
                $feedback = $field.parent().find('.invalid-feedback');
            }
            if ($feedback.length === 0) {
                $feedback = $('<div class="invalid-feedback"></div>').insertAfter($field);
            }
            $feedback.text(message).show();
        }
    });

    // 첫 번째 에러 필드로 포커스
    const $firstInvalid = $('.is-invalid').first();
    if ($firstInvalid.length > 0) {
        $firstInvalid.focus();
    }
};

/**
 * 유틸리티 함수들
 */
rc.util.isEmpty = function(value) {
    return value === null || value === undefined || value === '';
};

rc.util.isNotEmpty = function(value) {
    return !rc.util.isEmpty(value);
};

rc.util.nvl = function(value, defaultValue) {
    return rc.util.isEmpty(value) ? defaultValue : value;
};

/**
 * 확인 다이얼로그
 */
rc.util.confirm = function(message, callback) {
    if (confirm(message)) {
        if (typeof callback === 'function') {
            callback();
        }
        return true;
    }
    return false;
};

/**
 * 날짜 포맷팅 (ISO String -> YYYY-MM-DD HH:mm:ss)
 */
rc.util.formatDateTime = function(isoStr) {
    if (!isoStr) return '';
    return isoStr.replace(/T/, ' ').substring(0, 19);
};

/**
 * 날짜 포맷팅 (ISO String -> YYYY-MM-DD)
 */
rc.util.formatDate = function(isoStr) {
    if (!isoStr) return '';
    return isoStr.substring(0, 10);
};

/**
 * 숫자 천단위 콤마
 */
rc.util.numberFormat = function(num) {
    if (num === null || num === undefined) return '';
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
};

/**
 * URL 파라미터 가져오기
 */
rc.util.getUrlParam = function(name) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(name);
};

/**
 * URL 파라미터 설정
 */
rc.util.setUrlParam = function(name, value) {
    const url = new URL(window.location.href);
    url.searchParams.set(name, value);
    return url.toString();
};

/**
 * 페이지 로드 시 formControl.init 자동 호출
 */
window.addEventListener('pageshow', function(event) {
    // Back Forward Cache로 브라우저가 로딩될 경우
    if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
        rc.isReturn = true;
    }

    // formControl.init 자동 호출
    if (typeof formControl === 'object' && typeof formControl.init === 'function') {
        setTimeout(function() {
            formControl.init();
        }, 100);
    }
});

/**
 * Document Ready 시 공통 처리
 */
$(function() {
    // input number 타입 maxlength 처리
    $('body').on('input', 'input[type="number"]', function() {
        const $el = $(this);
        const maxLength = $el.attr('maxlength');
        if (maxLength && $el.val().length > maxLength) {
            $el.val($el.val().slice(0, maxLength));
        }
    });

    // Enter 키로 폼 제출 방지 (검색 폼 제외)
    $('form:not(.search-form)').on('keypress', function(e) {
        if (e.which === 13 && e.target.tagName !== 'TEXTAREA') {
            e.preventDefault();
            return false;
        }
    });
});
