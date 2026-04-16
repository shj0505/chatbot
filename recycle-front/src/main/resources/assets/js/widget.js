/**
 * 챗봇 플로팅 위젯 & 창 제어
 * - 모든 페이지 우측 하단에 챗봇 진입 버튼을 노출합니다.
 * - 버튼 클릭 시 페이지 이동 대신 플로팅 창을 토글합니다.
 * - 채팅 페이지(/chat)에서는 자동으로 숨깁니다.
 */
(function () {
  'use strict';

  function initWidget() {
    var pathname = window.location.pathname;
    var widget = document.getElementById('chatWidget');
    var chatWindow = document.getElementById('chatWindow');
    var chatBtn = document.getElementById('chatWidgetBtn');
    var iframe = document.getElementById('chatIframe');

    if (!widget || !chatBtn) return;

    // 채팅 페이지에서는 위젯 숨김
    if (pathname === '/chat') {
      widget.style.display = 'none';
      if (chatWindow) chatWindow.style.display = 'none';
      return;
    }

    widget.style.display = 'block';

    // 슬라이드업 애니메이션 (진입 시)
    setTimeout(function () {
      widget.classList.add('widget-visible');
    }, 500);

    // 버튼 클릭 시 토글
    chatBtn.addEventListener('click', function (e) {
      e.preventDefault();
      if (!chatWindow || !iframe) return;

      var isVisible = chatWindow.style.display === 'flex';
      
      if (isVisible) {
        // 숨기기
        chatWindow.style.display = 'none';
        chatBtn.innerHTML = '💬';
        chatBtn.style.background = '#1DB97A';
      } else {
        // 보이기
        chatWindow.style.display = 'flex';
        chatBtn.innerHTML = '✕';
        chatBtn.style.background = '#666';
        
        // iframe src 설정 (처음 열 때만 로드)
        if (!iframe.src || iframe.src === 'about:blank' || iframe.src.indexOf('/chat') === -1) {
            iframe.src = '/chat';
        }
      }
    });

    // 자식 iframe으로부터의 메시지 수신 (위젯 닫기 등)
    window.addEventListener('message', function (e) {
      if (e.data && e.data.type === 'closeChatWidget') {
        if (chatWindow) chatWindow.style.display = 'none';
        if (chatBtn) {
          chatBtn.innerHTML = '💬';
          chatBtn.style.background = '#1DB97A';
        }
      }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initWidget);
  } else {
    initWidget();
  }
})();
