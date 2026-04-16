package app.recycle.support.config;

import app.recycle.core.enums.AppType;
import app.recycle.domain.uri.URI;
import app.recycle.domain.uri.URIRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class FrontDataInitializer implements ApplicationRunner {

    private final URIRepository uriRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        initUriFront();
        initChatUri();
        log.info("Front data initialization completed.");
    }

    private void initUriFront() {
        if (uriRepository.findById("uri.front").isPresent()) {
            log.info("FRONT URIs already exist, skipping...");
            return;
        }

        final String FRONT = "uri.front";
        int order = 0;

        // 최상위
        saveURI(AppType.FRONT, FRONT, null, order++, "프론트", "/", true, "홈");

        // 로그인
        saveURI(AppType.FRONT, FRONT + ".login", FRONT, order++, "로그인", "/login", false, "로그인");

        // 회원가입
        saveURI(AppType.FRONT, FRONT + ".user.register", FRONT, order++, "회원가입", "/user/register", false, "회원가입");

        // 정보수정
        saveURI(AppType.FRONT, FRONT + ".user.info", FRONT, order++, "정보수정", "/user/info", false, "정보수정");

        log.info("Created FRONT URI menu structure");
    }

    private void initChatUri() {
        if (uriRepository.findById("uri.front.chat").isPresent()) {
            return;
        }
        // 플로팅 위젯 경유 진입 — 내비게이션에 노출하지 않음 (showOnNavi: false)
        saveURI(AppType.FRONT, "uri.front.chat", "uri.front", 10, "AI 상담", "/chat", false, "AI 상담");
        log.info("Created uri.front.chat");
    }

    private void saveURI(AppType appType, String id, String parentId, int orderNo,
                         String text, String uri, boolean showOnNavi, String ogTitle) {
        URI entity = new URI(id, appType, parentId, orderNo, text, uri, showOnNavi,
                ogTitle, null, null, null, null, null);
        uriRepository.save(entity);
    }
}
