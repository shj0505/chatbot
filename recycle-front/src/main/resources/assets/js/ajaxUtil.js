/**
 * AJAX 유틸리티
 * - CSRF 토큰 자동 처리
 * - 로딩바 표시/숨김
 * - 422 Validation 에러 처리
 */
var ajaxUtil = {
    _csrfHeader: $('meta[name="_csrf_header"]').attr('content'),
    _csrfToken: $('meta[name="_csrf"]').attr('content'),
    loadingStatus: false,

    /**
     * 로딩바가 있는 비동기식 방식 처리 (기본)
     */
    call: function(url, jsonObj, successCallback, errorCallback) {
        ajaxUtil._showLoading();
        ajaxUtil._ajax(url, jsonObj, successCallback, errorCallback, 'POST', true);
    },

    /**
     * 로딩바가 없는 비동기식 방식 처리
     */
    callNoLoading: function(url, jsonObj, successCallback, errorCallback) {
        ajaxUtil._ajax(url, jsonObj, successCallback, errorCallback, 'POST', true);
    },

    /**
     * GET 요청
     */
    get: function(url, params, successCallback, errorCallback) {
        ajaxUtil._showLoading();
        ajaxUtil._ajaxGet(url, params, successCallback, errorCallback);
    },

    /**
     * GET 요청 (로딩바 없음)
     */
    getNoLoading: function(url, params, successCallback, errorCallback) {
        ajaxUtil._ajaxGet(url, params, successCallback, errorCallback);
    },

    /**
     * PUT 요청
     */
    put: function(url, jsonObj, successCallback, errorCallback) {
        ajaxUtil._showLoading();
        ajaxUtil._ajax(url, jsonObj, successCallback, errorCallback, 'PUT', true);
    },

    /**
     * DELETE 요청
     */
    delete: function(url, jsonObj, successCallback, errorCallback) {
        ajaxUtil._showLoading();
        ajaxUtil._ajax(url, jsonObj, successCallback, errorCallback, 'DELETE', true);
    },

    /**
     * GET AJAX 공통 처리
     */
    _ajaxGet: function(url, params, successCallback, errorCallback) {
        $.ajax({
            beforeSend: function(xhr) {
                if (ajaxUtil._csrfHeader) {
                    xhr.setRequestHeader(ajaxUtil._csrfHeader, ajaxUtil._csrfToken);
                }
            },
            url: url,
            type: 'GET',
            dataType: 'json',
            data: params,
            success: function(rstData, status) {
                ajaxUtil._hideLoading();
                if (typeof successCallback === 'function') {
                    successCallback(rstData, status);
                }
            },
            error: function(xhr) {
                ajaxUtil._hideLoading();
                ajaxUtil._handleError(xhr, errorCallback);
            }
        });
    },

    /**
     * POST/PUT/DELETE AJAX 공통 처리
     */
    _ajax: function(url, jsonObj, successCallback, errorCallback, method, async) {
        $.ajax({
            beforeSend: function(xhr) {
                if (ajaxUtil._csrfHeader) {
                    xhr.setRequestHeader(ajaxUtil._csrfHeader, ajaxUtil._csrfToken);
                }
            },
            url: url,
            type: method || 'POST',
            dataType: 'json',
            data: JSON.stringify(jsonObj),
            contentType: 'application/json; charset=UTF-8',
            async: async !== false,
            success: function(rstData, status) {
                ajaxUtil._hideLoading();
                if (typeof successCallback === 'function') {
                    successCallback(rstData, status);
                }
            },
            error: function(xhr) {
                ajaxUtil._hideLoading();
                ajaxUtil._handleError(xhr, errorCallback);
            }
        });
    },

    /**
     * 에러 처리
     */
    _handleError: function(xhr, errorCallback) {
        if (xhr.status === 422) {
            // Validation 에러 처리
            ajaxUtil._handleValidationError(xhr.responseJSON);
        } else if (xhr.status === 401 || xhr.status === 403) {
            alert('권한이 없습니다. 다시 로그인해주세요.');
            location.href = '/login';
        } else if (xhr.status === 404) {
            alert('요청한 리소스를 찾을 수 없습니다.');
        } else if (xhr.status === 500) {
            alert('서버 오류가 발생했습니다.');
        }

        if (typeof errorCallback === 'function') {
            errorCallback(xhr.status, xhr);
        }
    },

    /**
     * 422 Validation 에러 처리
     */
    _handleValidationError: function(errors) {
        // 기존 에러 표시 초기화
        $('.is-invalid').removeClass('is-invalid');
        $('.invalid-feedback').text('');

        if (!errors) return;

        // fieldErrors 배열 처리
        let fieldErrors = errors.fieldErrors || errors;
        if (!Array.isArray(fieldErrors)) {
            fieldErrors = [fieldErrors];
        }

        let firstInvalidField = null;
        fieldErrors.forEach(function(error) {
            const fieldName = error.field;
            const message = error.defaultMessage || error.message;
            const $field = $('[name="' + fieldName + '"]');

            if ($field.length > 0) {
                $field.addClass('is-invalid');

                // 에러 메시지 표시
                let $feedback = $field.siblings('.invalid-feedback');
                if ($feedback.length === 0) {
                    $feedback = $field.parent().find('.invalid-feedback');
                }
                if ($feedback.length === 0) {
                    $feedback = $('<div class="invalid-feedback"></div>').insertAfter($field);
                }
                $feedback.text(message);

                if (!firstInvalidField) {
                    firstInvalidField = $field;
                }
            }
        });

        // 첫 번째 에러 필드로 포커스
        if (firstInvalidField) {
            firstInvalidField.focus();
        } else if (fieldErrors.length > 0) {
            // 필드를 찾지 못한 경우 alert
            let msg = '입력값을 확인해주세요.\n';
            fieldErrors.forEach(function(e) {
                msg += '- ' + (e.defaultMessage || e.message) + '\n';
            });
            alert(msg);
        }
    },

    /**
     * 로딩바 표시
     */
    _showLoading: function() {
        ajaxUtil.loadingStatus = true;
        const $loading = $('#loadingBar');
        if ($loading.length > 0) {
            $loading.show();
        }
    },

    /**
     * 로딩바 숨김
     */
    _hideLoading: function() {
        if (ajaxUtil.loadingStatus) {
            ajaxUtil.loadingStatus = false;
            const $loading = $('#loadingBar');
            if ($loading.length > 0) {
                $loading.hide();
            }
        }
    },

    /**
     * Form 데이터를 JSON 객체로 변환
     */
    formToJson: function(formSelector) {
        const formData = {};
        $(formSelector).serializeArray().forEach(function(item) {
            if (formData[item.name]) {
                // 같은 이름의 필드가 여러 개인 경우 (체크박스 등)
                if (!Array.isArray(formData[item.name])) {
                    formData[item.name] = [formData[item.name]];
                }
                formData[item.name].push(item.value);
            } else {
                formData[item.name] = item.value;
            }
        });
        return formData;
    },

    /**
     * 파일 업로드 (multipart/form-data)
     */
    uploadFile: function(url, formData, successCallback, errorCallback) {
        ajaxUtil._showLoading();
        $.ajax({
            beforeSend: function(xhr) {
                if (ajaxUtil._csrfHeader) {
                    xhr.setRequestHeader(ajaxUtil._csrfHeader, ajaxUtil._csrfToken);
                }
            },
            url: url,
            type: 'POST',
            data: formData,
            contentType: false,
            processData: false,
            enctype: 'multipart/form-data',
            success: function(rstData, status) {
                ajaxUtil._hideLoading();
                if (typeof successCallback === 'function') {
                    successCallback(rstData, status);
                }
            },
            error: function(xhr) {
                ajaxUtil._hideLoading();
                ajaxUtil._handleError(xhr, errorCallback);
            }
        });
    }
};
